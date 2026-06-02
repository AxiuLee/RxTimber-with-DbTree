package com.falconjk.rxTimber.logdb.replay;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.falconjk.rxTimber.logdb.db.LogDatabase;
import com.falconjk.rxTimber.logdb.db.LogDbEntry;
import com.falconjk.rxTimber.logdb.db.LogDbEntryDao;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class LogReplayer {
    private static final String TAG = "LogReplayer";

    private final Context appContext;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private final AtomicBoolean paused = new AtomicBoolean(false);
    private final AtomicBoolean stopped = new AtomicBoolean(false);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private LogReplayListener listener;

    public LogReplayer(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public void play(ReplayConfig config, LogReplayListener listener) {
        stop();
        this.listener = listener;
        stopped.set(false);
        paused.set(false);

        notifyState(LogReplayState.LOADING);

        Disposable disposable = LogDatabase.getInstance(appContext)
                .logEntryDao()
                .getReplayTimeRange(config.sessionId)
                .subscribeOn(Schedulers.io())
                .flatMapObservable(range -> {
                    if (range.count <= 0) {
                        return Observable.error(new IllegalStateException("Session 無日誌"));
                    }
                    long minMs = resolveMinTime(config.sessionId, range);
                    long maxMs = resolveMaxTime(config.sessionId, range, minMs);
                    return buildReplayObservable(config, minMs, maxMs, range.count);
                })
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        entry -> {
                            if (config.emitToLogcat) {
                                ReplayLogcatEmitter.emit(entry);
                            }
                        },
                        error -> {
                            Log.e(TAG, "Replay error", error);
                            notifyState(LogReplayState.IDLE);
                            if (this.listener != null) {
                                this.listener.onError(error);
                            }
                        },
                        () -> {
                            notifyState(LogReplayState.FINISHED);
                            if (this.listener != null) {
                                this.listener.onCompleted();
                            }
                        }
                );
        disposables.add(disposable);
    }

    private long resolveMinTime(String sessionId, ReplayTimeRange range) {
        if (range.minEventTimeMs > 0) {
            return range.minEventTimeMs;
        }
        List<LogDbEntry> first = loadPage(sessionId, 1, 0);
        return first.isEmpty() ? 0L : LogEntryTimeUtil.effectiveEventTimeMs(first.get(0));
    }

    private long resolveMaxTime(String sessionId, ReplayTimeRange range, long minMs) {
        if (range.maxEventTimeMs > 0) {
            return range.maxEventTimeMs;
        }
        List<LogDbEntry> last = loadPage(sessionId, 1, Math.max(0, range.count - 1));
        return last.isEmpty() ? minMs : LogEntryTimeUtil.effectiveEventTimeMs(last.get(0));
    }

    private Observable<LogDbEntry> buildReplayObservable(
            ReplayConfig config, long minMs, long maxMs, int total) {
        AtomicLong previousEventMs = new AtomicLong(
                config.startEventTimeMs > 0 ? config.startEventTimeMs - 1 : -1L);
        AtomicInteger index = new AtomicInteger(0);

        return Observable.defer(() -> Observable.fromIterable(loadAllFrom(config))
                .concatMap(entry -> {
                    if (stopped.get()) {
                        return Observable.empty();
                    }
                    long eventMs = LogEntryTimeUtil.effectiveEventTimeMs(entry);
                    long delayMs = 0L;
                    long prev = previousEventMs.get();
                    if (prev >= 0 && eventMs > prev) {
                        delayMs = (long) ((eventMs - prev) / config.speed);
                    }
                    previousEventMs.set(eventMs);

                    long finalDelay = delayMs;
                    return Observable.just(entry)
                            .delay(finalDelay, TimeUnit.MILLISECONDS, Schedulers.io())
                            .doOnSubscribe(d -> waitWhilePaused())
                            .observeOn(AndroidSchedulers.mainThread())
                            .doOnNext(e -> {
                                if (stopped.get()) {
                                    return;
                                }
                                int i = index.getAndIncrement();
                                notifyState(LogReplayState.PLAYING);
                                if (listener != null) {
                                    listener.onProgress(eventMs, minMs, maxMs, i, total);
                                    listener.onLogReplayed(e, i);
                                }
                            });
                }));
    }

    private List<LogDbEntry> loadAllFrom(ReplayConfig config) {
        LogDbEntryDao dao = LogDatabase.getInstance(appContext).logEntryDao();
        java.util.ArrayList<LogDbEntry> all = new java.util.ArrayList<>();
        int offset = 0;
        while (!stopped.get()) {
            List<LogDbEntry> batch = dao.getLogsForReplayPage(
                    config.sessionId, config.pageSize, offset).blockingGet();
            if (batch.isEmpty()) {
                break;
            }
            for (LogDbEntry entry : batch) {
                long eventMs = LogEntryTimeUtil.effectiveEventTimeMs(entry);
                if (eventMs >= config.startEventTimeMs) {
                    all.add(entry);
                }
            }
            offset += batch.size();
            if (batch.size() < config.pageSize) {
                break;
            }
        }
        return all;
    }

    private List<LogDbEntry> loadPage(String sessionId, int limit, int offset) {
        return LogDatabase.getInstance(appContext)
                .logEntryDao()
                .getLogsForReplayPage(sessionId, limit, offset)
                .blockingGet();
    }

    private void waitWhilePaused() {
        while (paused.get() && !stopped.get()) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void pause() {
        paused.set(true);
        notifyState(LogReplayState.PAUSED);
    }

    public void resume() {
        paused.set(false);
        notifyState(LogReplayState.PLAYING);
    }

    public void stop() {
        stopped.set(true);
        paused.set(false);
        disposables.clear();
        notifyState(LogReplayState.IDLE);
    }

    private void notifyState(LogReplayState state) {
        if (listener == null) {
            return;
        }
        mainHandler.post(() -> listener.onStateChanged(state));
    }
}
