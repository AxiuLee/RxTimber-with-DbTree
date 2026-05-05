# Logdb Core 模組

這個目錄包含了 rxTimber 日誌系統的基礎核心元件、介面與資料處理邏輯。它使用 RxJava 將日誌非同步地派發給註冊的日誌樹（Tree）。

## 檔案描述

*   [`Forest.java`](Forest.java): 負責管理所有已「植入（plant）」的日誌樹（`Tree`）並作為所有日誌呼叫的中央派發中心。
*   [`LaunchSession.java`](LaunchSession.java): 產生並管理基於應用程式啟動時間的唯一 Session ID 字串。
*   [`LogEntry.java`](LogEntry.java): 封裝單筆日誌所需完整資訊的資料類別，包含優先級、Tag 資訊、訊息內容、例外狀況及呼叫堆疊。
*   [`LoggerInterface.java`](LoggerInterface.java): 定義了所有支援的日誌操作級別（Verbose 到 Assert 及自訂 Priority）的基礎介面。
*   [`StackInfo.java`](StackInfo.java): 存放日誌呼叫來源的 Tag 與行數連結資訊的簡單資料類別。
*   [`TaggedTree.java`](TaggedTree.java): 負責處理帶有單次性指定 Tag（透過 `Timber.tag()` 設定）的日誌記錄，實作 `LoggerInterface`，並轉交給核心處理器。
*   [`TimberProcessor.java`](TimberProcessor.java): 處理日誌訊息的核心引擎，透過 RxJava (`PublishProcessor`) 非同步地將 `LogEntry` 派發給所有已註冊的 `Tree`，並處理並行分配與錯誤恢復。
*   [`TimberUtil.java`](TimberUtil.java): Timber 的共用工具類別，負責解析呼叫堆疊（StackTrace）以自動產生 Tag 及 IDE 超連結資訊，並支援例外狀況字串轉換。
*   [`Tree.java`](Tree.java): 處理日誌呼叫的抽象基礎類別，所有的自訂日誌處理邏輯（如存入資料庫、印出 Logcat 等）都必須繼承並實作此類別。
