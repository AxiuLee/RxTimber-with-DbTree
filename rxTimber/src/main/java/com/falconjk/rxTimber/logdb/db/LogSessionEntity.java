package com.falconjk.rxTimber.logdb.db;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "log_sessions")
public class LogSessionEntity {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "session_id")
    public String sessionId;

    @ColumnInfo(name = "started_at_ms")
    public long startedAtMs;

    @ColumnInfo(name = "ended_at_ms")
    public Long endedAtMs;

    @ColumnInfo(name = "app_package")
    public String appPackage;

    @ColumnInfo(name = "log_count")
    public int logCount;

    public LogSessionEntity(@NonNull String sessionId, long startedAtMs, String appPackage) {
        this.sessionId = sessionId;
        this.startedAtMs = startedAtMs;
        this.appPackage = appPackage;
        this.logCount = 0;
    }
}