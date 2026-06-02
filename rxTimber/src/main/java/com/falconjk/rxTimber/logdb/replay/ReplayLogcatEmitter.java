package com.falconjk.rxTimber.logdb.replay;

import android.util.Log;

import com.falconjk.rxTimber.logdb.db.LogDbEntry;

public final class ReplayLogcatEmitter {

    private static final String TAG_PREFIX = "LogReplay";

    private ReplayLogcatEmitter() {
    }

    public static void emit(LogDbEntry entry) {
        String tag = TAG_PREFIX + "/" + (entry.getTag() != null && !entry.getTag().isEmpty()
                ? entry.getTag() : "default");
        String message = "[REPLAY] " + entry.getMessage();
        switch (entry.getLogLevel()) {
            case "VERBOSE":
                Log.v(tag, message);
                break;
            case "DEBUG":
                Log.d(tag, message);
                break;
            case "INFO":
                Log.i(tag, message);
                break;
            case "WARN":
                Log.w(tag, message);
                break;
            case "ERROR":
            case "ASSERT":
                Log.e(tag, message);
                break;
            default:
                Log.d(tag, message);
                break;
        }
    }
}
