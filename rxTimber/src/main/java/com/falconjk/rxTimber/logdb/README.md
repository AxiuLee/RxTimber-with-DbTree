# Logdb 模組

這個目錄包含了 rxTimber 日誌系統的核心類別與入口點。它提供了將日誌自動儲存到資料庫、動態管理不同的日誌樹（Tree）以及安裝應用程式捷徑的功能。

## 檔案描述

*   [`ShortcutInstaller.java`](ShortcutInstaller.java): 繼承自 `ContentProvider`，用於在應用程式啟動時自動於支援的 Android 系統上安裝 App 的動態捷徑（Shortcut），可快速開啟日誌列表 `SessionListActivity`。
*   [`Timber.java`](Timber.java): rxTimber 的主入口類別，提供各式簡便的日誌記錄靜態方法（`v`, `d`, `i`, `w`, `e`, `wtf`），並包含 `DbTree` 與 `DebugTree` 等實作，是開發者最常互動的類別。
*   [`_DbTree.java`](_DbTree.java): 實作將日誌緩衝並儲存至 SQLite 資料庫（透過 Room）的自訂 `Tree`，支援自動根據 Session 分類、緩衝大小監控、寫入控制與自動清理舊日誌等機制。
*   [`_DebugTree.java`](_DebugTree.java): 開發環境專用的日誌樹，能自動從呼叫端推斷 Tag，並將過長的日誌訊息自動分割分段輸出，確保日誌能完整顯示在 Android Logcat 中。

## 子目錄

*   [`activity/`](activity/): 包含日誌檢視的 UI 介面。
*   [`core/`](core/): 包含 rxTimber 日誌系統的核心處理邏輯、介面與工具類別。
*   [`db/`](db/): 包含基於 Room 的資料庫實體、DAO 介面與日誌匯出工具。
