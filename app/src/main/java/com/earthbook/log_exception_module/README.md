# Log Exception Module

這個目錄包含了應用程式的主要核心與日誌管理相關的檔案與設定。

## 檔案描述

*   [`App.java`](App.java): 繼承自 `Application` 的類別，負責在應用程式啟動時初始化 Timber 日誌樹（包含 `DebugTree` 與 `DbTree`），並處理低記憶體時的資源清理。
*   [`EbDebugTree.java`](EbDebugTree.java): 自訂的 Timber `DebugTree`，會在所有的 log tag 前面加上 `myEb` 前綴。
*   [`MainActivity.java`](MainActivity.java): 應用程式的測試主畫面，展示了如何使用 Timber 寫入日誌，以及如何訂閱 `LogcatSession` 將 Android 的 Logcat 即時顯示在畫面中的 `TextView` 上。
*   [`ToastTree.java`](ToastTree.java): 自訂的 Timber `Tree`，當有日誌產生時，會將日誌訊息透過 Android `Toast` 顯示在畫面上，並且會取消前一個還在顯示的 Toast。

## 子目錄

*   [`logcat/`](logcat/): 包含解析與攔截 Android Logcat 輸出的相關類別，透過 RxJava 將日誌轉換為資料流。
