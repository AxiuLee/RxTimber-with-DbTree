# Logcat 解析模組

這個目錄包含了用於擷取與解析 Android Logcat 輸出的相關類別，並使用 RxJava 3 提供即時的日誌資料流。

## 檔案描述

*   [`Log.java`](Log.java): 日誌的資料模型類別，實作了 `Parcelable`。負責儲存日誌的各項屬性（如時間、UID、PID、TID、優先級、Tag 與訊息），並包含解析 Logcat 字串的邏輯。
*   [`LogcatSession.java`](LogcatSession.java): Logcat 會話管理器，負責在背景啟動 `logcat` 指令（支援過濾器與特定 buffer），並將擷取到的日誌封裝成 RxJava 3 的 `Flowable` 資料流，同時支援日誌的寫檔功能。
*   [`LogcatStreamReader.java`](LogcatStreamReader.java): 負責讀取 `logcat` process 的 `InputStream`，並將字串串流逐筆轉換為 `Log` 物件的讀取器。
