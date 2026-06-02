package com.falconjk.rxTimber.logdb.replay;

import com.falconjk.rxTimber.logdb.db.LogDbEntry;

public interface LogReplayListener {
    void onStateChanged(LogReplayState state);

    void onProgress(long currentEventTimeMs, long minEventTimeMs, long maxEventTimeMs, int index, int total);

    void onLogReplayed(LogDbEntry entry, int index);

    void onError(Throwable t);

    void onCompleted();
}
