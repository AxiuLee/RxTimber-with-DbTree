# Logdb Database 模組

這個目錄包含了用於將日誌持久化儲存到本機 SQLite 的相關資料庫設定，基於 Android Jetpack Room 開發，並提供匯出工具。

## 檔案描述

*   [`LogDatabase.java`](LogDatabase.java): 定義基於 Room 的 SQLite 資料庫設定與實例，包含日誌資料表的宣告，並提供將整個資料庫檔案（`.db`）備份至外部儲存空間的功能。
*   [`LogDbEntry.java`](LogDbEntry.java): 對應資料庫中 `log_entries` 資料表的實體（Entity）類別，包含單筆日誌的各種詳細屬性（如 Session ID、優先級、行程 ID、時間戳記、應用程式資訊、完整訊息等）。
*   [`LogDbEntryDao.java`](LogDbEntryDao.java): Room 資料庫的資料存取物件 (DAO) 介面，提供各種結合 RxJava 回傳型別（Flowable, Single, Completable）的查詢、插入與刪除日誌的操作方法。
*   [`LogExporter.java`](LogExporter.java): 處理將特定 Session 的大量日誌內容分批讀出，並利用 Gson 將其轉換與匯出為 `.logcat` JSON 格式檔案的工具類別。
