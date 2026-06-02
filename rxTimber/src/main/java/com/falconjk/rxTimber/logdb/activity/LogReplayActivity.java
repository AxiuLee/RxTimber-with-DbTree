package com.falconjk.rxTimber.logdb.activity;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.falconjk.rxTimber.R;
import com.falconjk.rxTimber.logdb.db.LogDatabase;
import com.falconjk.rxTimber.logdb.db.LogDbEntry;
import com.falconjk.rxTimber.logdb.replay.LogReplayListener;
import com.falconjk.rxTimber.logdb.replay.LogReplayState;
import com.falconjk.rxTimber.logdb.replay.LogReplayer;
import com.falconjk.rxTimber.logdb.replay.ReplayConfig;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class LogReplayActivity extends AppCompatActivity {
    public static final String EXTRA_SESSION_ID = "extra_session_id";

    private final CompositeDisposable disposables = new CompositeDisposable();
    private LogReplayer replayer;
    private LogReplayAdapter adapter;

    private String sessionId;
    private long minEventTimeMs;
    private long maxEventTimeMs;
    private int totalCount;
    private float currentSpeed = 1f;
    private boolean userSeeking;

    private TextView tvSessionTitle;
    private TextView tvProgress;
    private SeekBar seekTimeline;
    private CheckBox cbEmitLogcat;
    private RecyclerView rvLogs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_replay);

        sessionId = getIntent().getStringExtra(EXTRA_SESSION_ID);
        if (sessionId == null || sessionId.isEmpty()) {
            Toast.makeText(this, R.string.replay_missing_session, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        replayer = new LogReplayer(this);
        adapter = new LogReplayAdapter();

        tvSessionTitle = findViewById(R.id.tv_session_title);
        tvProgress = findViewById(R.id.tv_progress);
        seekTimeline = findViewById(R.id.seek_timeline);
        cbEmitLogcat = findViewById(R.id.cb_emit_logcat);
        rvLogs = findViewById(R.id.rv_logs);

        tvSessionTitle.setText(sessionId);
        rvLogs.setLayoutManager(new LinearLayoutManager(this));
        rvLogs.setAdapter(adapter);

        seekTimeline.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && maxEventTimeMs > minEventTimeMs) {
                    long at = minEventTimeMs + (long) ((maxEventTimeMs - minEventTimeMs) * (progress / 100f));
                    tvProgress.setText(formatProgress(at, totalCount, 0));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                userSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                userSeeking = false;
            }
        });

        findViewById(R.id.btn_play).setOnClickListener(v -> startReplay(currentSpeed));
        findViewById(R.id.btn_pause).setOnClickListener(v -> replayer.pause());
        findViewById(R.id.btn_speed_2x).setOnClickListener(v -> startReplay(2f));
        findViewById(R.id.btn_speed_8x).setOnClickListener(v -> startReplay(8f));

        loadSessionBounds();
    }

    private void loadSessionBounds() {
        disposables.add(LogDatabase.getInstance(this)
                .logEntryDao()
                .getReplayTimeRange(sessionId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        range -> {
                            totalCount = range.count;
                            minEventTimeMs = range.minEventTimeMs;
                            maxEventTimeMs = range.maxEventTimeMs;
                            if (totalCount == 0) {
                                Toast.makeText(this, R.string.replay_empty_session, Toast.LENGTH_SHORT).show();
                                return;
                            }
                            tvProgress.setText(getString(R.string.replay_ready, totalCount));
                        },
                        throwable -> Toast.makeText(
                                this,
                                getString(R.string.replay_load_failed, throwable.getMessage()),
                                Toast.LENGTH_SHORT).show()
                ));
    }

    private void startReplay(float speed) {
        currentSpeed = speed;
        replayer.stop();
        adapter.clear();

        long startMs = minEventTimeMs;
        if (maxEventTimeMs > minEventTimeMs) {
            startMs = minEventTimeMs + (long) ((maxEventTimeMs - minEventTimeMs)
                    * (seekTimeline.getProgress() / 100f));
        }

        ReplayConfig config = new ReplayConfig(
                sessionId,
                startMs,
                speed,
                500,
                cbEmitLogcat.isChecked()
        );

        replayer.play(config, new LogReplayListener() {
            @Override
            public void onStateChanged(LogReplayState state) {
                if (state == LogReplayState.PLAYING) {
                    tvProgress.setText(getString(R.string.replay_playing, speed));
                } else if (state == LogReplayState.PAUSED) {
                    tvProgress.setText(R.string.replay_paused);
                } else if (state == LogReplayState.FINISHED) {
                    tvProgress.setText(R.string.replay_finished);
                }
            }

            @Override
            public void onProgress(long currentEventTimeMs, long minMs, long maxMs, int index, int total) {
                if (!userSeeking && maxMs > minMs) {
                    int progress = (int) (((currentEventTimeMs - minMs) * 100f) / (maxMs - minMs));
                    seekTimeline.setProgress(Math.min(100, Math.max(0, progress)));
                }
                tvProgress.setText(formatProgress(currentEventTimeMs, total, index + 1));
            }

            @Override
            public void onLogReplayed(LogDbEntry entry, int index) {
                adapter.append(entry);
                rvLogs.scrollToPosition(adapter.getItemCount() - 1);
            }

            @Override
            public void onError(Throwable t) {
                Toast.makeText(LogReplayActivity.this,
                        getString(R.string.replay_error, t.getMessage()),
                        Toast.LENGTH_LONG).show();
            }

            @Override
            public void onCompleted() {
                Toast.makeText(LogReplayActivity.this, R.string.replay_finished, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String formatProgress(long eventMs, int total, int current) {
        java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat(
                "HH:mm:ss.SSS", java.util.Locale.getDefault());
        String time = fmt.format(new java.util.Date(eventMs));
        if (current > 0) {
            return time + "  (" + current + "/" + total + ")";
        }
        return time + "  (" + total + " entries)";
    }

    @Override
    protected void onDestroy() {
        disposables.clear();
        replayer.stop();
        super.onDestroy();
    }
}
