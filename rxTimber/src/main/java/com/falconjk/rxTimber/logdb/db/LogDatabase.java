package com.falconjk.rxTimber.logdb.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.falconjk.rxTimber.logdb.Timber;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import io.reactivex.rxjava3.core.Single;

@Database(entities = {LogDbEntry.class, LogSessionEntity.class}, version = 2, exportSchema = false)
public abstract class LogDatabase extends RoomDatabase {
    private static final String DATABASE_NAME = "log_database";
    private static volatile LogDatabase INSTANCE;

    public abstract LogDbEntryDao logEntryDao();

    public abstract LogSessionDao logSessionDao();

    public static void init(Context context) {
        getInstance(context);
    }

    public static LogDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (LogDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    LogDatabase.class,
                                    DATABASE_NAME)
                            .addMigrations(LogDatabaseMigrations.MIGRATION_1_2)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * 導出整個資料庫到外部存儲
     *
     * @param context 應用上下文
     * @return 包含導出路徑的Single
     */
    public Single<String> exportDatabase(Context context) {
        return Single.create(emitter -> {
            try {
                File currentDB = context.getDatabasePath(DATABASE_NAME);
                if (!currentDB.exists()) {
                    emitter.onError(new IOException("資料庫文件不存在"));
                    return;
                }

                File exportDir = new File(context.getExternalFilesDir(null), "db");
                if (!exportDir.exists() && !exportDir.mkdirs()) {
                    emitter.onError(new IOException("無法創建導出目錄"));
                    return;
                }

                SimpleDateFormat dateFormat = new SimpleDateFormat(
                        "yyyy-MM-dd_HH-mm-ss-SSS", Locale.getDefault());
                String timestamp = dateFormat.format(new Date());
                String backupDBPath = "LogDb_" + timestamp + ".db";
                File backupDB = new File(exportDir, backupDBPath);

                try (FileChannel src = new FileInputStream(currentDB).getChannel();
                     FileChannel dst = new FileOutputStream(backupDB).getChannel()) {
                    dst.transferFrom(src, 0, src.size());
                }

                Timber.d("資料庫導出成功: %s", backupDB.getAbsolutePath());
                emitter.onSuccess(backupDB.getAbsolutePath());
            } catch (Exception e) {
                Timber.e(e, "資料庫導出失敗");
                emitter.onError(e);
            }
        });
    }
}
