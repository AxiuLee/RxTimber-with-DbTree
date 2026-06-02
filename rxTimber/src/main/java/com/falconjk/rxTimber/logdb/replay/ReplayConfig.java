package com.falconjk.rxTimber.logdb.replay;

public final class ReplayConfig {
    public final String sessionId;
    public final long startEventTimeMs;
    public final float speed;
    public final int pageSize;
    public final boolean emitToLogcat;

    public ReplayConfig(String sessionId) {
        this(sessionId, 0L, 1f, 500, false);
    }

    public ReplayConfig(String sessionId, long startEventTimeMs, float speed, int pageSize, boolean emitToLogcat) {
        this.sessionId = sessionId;
        this.startEventTimeMs = startEventTimeMs;
        this.speed = Math.max(0.25f, speed);
        this.pageSize = Math.max(50, pageSize);
        this.emitToLogcat = emitToLogcat;
    }
}
