package com.falconjk.rxTimber.logdb.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

@Dao
public interface LogSessionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    Completable insertSession(LogSessionEntity session);

    @Query("UPDATE log_sessions SET log_count = log_count + :delta WHERE session_id = :sessionId")
    Completable incrementLogCount(String sessionId, int delta);

    @Query("UPDATE log_sessions SET ended_at_ms = :endedAt WHERE session_id = :sessionId")
    Completable touchEndedAt(String sessionId, long endedAt);

    @Query("SELECT * FROM log_sessions ORDER BY started_at_ms DESC")
    Flowable<List<LogSessionEntity>> getAllSessionsMeta();

    @Query("SELECT * FROM log_sessions WHERE session_id = :sessionId LIMIT 1")
    Single<LogSessionEntity> getSession(String sessionId);

    @Query("DELETE FROM log_sessions WHERE session_id = :sessionId")
    Completable deleteSession(String sessionId);

    @Query("DELETE FROM log_sessions")
    @Transaction
    Completable deleteAllSessions();
}