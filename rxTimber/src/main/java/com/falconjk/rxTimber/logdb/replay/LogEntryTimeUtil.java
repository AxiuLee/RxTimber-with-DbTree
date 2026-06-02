package com.falconjk.rxTimber.logdb.replay;

import com.falconjk.rxTimber.logdb.db.LogDbEntry;

public final class LogEntryTimeUtil {

    private LogEntryTimeUtil() {
    }

    public static long effectiveEventTimeMs(LogDbEntry entry) {
        if (entry.getEventTimeMs() > 0) {
            return entry.getEventTimeMs();
        }
        return (entry.getTimestampSeconds() * 1000L)
                + (entry.getTimestampNanos() / 1_000_000L);
    }
}
