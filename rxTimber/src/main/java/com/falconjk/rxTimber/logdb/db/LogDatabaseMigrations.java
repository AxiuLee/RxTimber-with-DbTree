package com.falconjk.rxTimber.logdb.db;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

public final class LogDatabaseMigrations {

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE log_entries ADD COLUMN event_time_ms INTEGER NOT NULL DEFAULT 0");
            db.execSQL(
                    "UPDATE log_entries SET event_time_ms = "
                            + "(timestamp_seconds * 1000) + (timestamp_nanos / 1000000)"
            );
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS log_sessions ("
                            + "session_id TEXT NOT NULL PRIMARY KEY,"
                            + "started_at_ms INTEGER NOT NULL,"
                            + "ended_at_ms INTEGER,"
                            + "app_package TEXT,"
                            + "log_count INTEGER NOT NULL DEFAULT 0)"
            );
            db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_log_entries_session_event "
                            + "ON log_entries(session_id, event_time_ms)"
            );
        }
    };

    private LogDatabaseMigrations() {
    }
}
