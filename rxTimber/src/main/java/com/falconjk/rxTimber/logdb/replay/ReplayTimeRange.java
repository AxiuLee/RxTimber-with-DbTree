package com.falconjk.rxTimber.logdb.replay;

import androidx.room.ColumnInfo;

/**
 * Room projection for session replay bounds.
 */
public class ReplayTimeRange {
    @ColumnInfo(name = "minEventTimeMs")
    public long minEventTimeMs;

    @ColumnInfo(name = "maxEventTimeMs")
    public long maxEventTimeMs;

    @ColumnInfo(name = "count")
    public int count;

    public long durationMs() {
        return Math.max(0, maxEventTimeMs - minEventTimeMs);
    }
}
