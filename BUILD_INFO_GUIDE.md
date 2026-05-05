# Android 專案注入 Git SHA 與 Build Time 機制說明

在目前的 Android 專案中，我們透過 Gradle 的 `buildConfigField` 機制，在編譯時期自動擷取 Git 的 Commit SHA 與當前的編譯時間（Build Time），並將這些資訊注入到 Java 程式碼中供 Runtime 使用。以下是這個機制的運作原理與相關檔案說明。

## 1. 定義擷取資訊的邏輯 ([`app/version-info.gradle.kts`](app/version-info.gradle.kts))

這個檔案負責執行外部的指令與取得系統時間：

*   **`getGitSha()`**: 透過執行 `git status --porcelain` 檢查是否有未提交的變更，再透過 `git rev-parse --short HEAD` 取得目前的 Git Commit 的簡短 SHA 值。如果有未提交的變更，會在 SHA 值後面加上 `-dirty` 作為標記。
*   **`getBuildTime()`**: 取得當下的系統時間，並格式化成 `yyyy-MM-dd HH:mm:ss` 的字串。
*   最後，透過 `extra` 將這兩個 Kotlin 函數暴露出去，讓其他 Gradle 腳本可以使用。

```kotlin
// 摘錄自 version-info.gradle.kts
extra["getGitSha"] = ::getGitSha
extra["getBuildTime"] = ::getBuildTime
```

## 2. 將資訊注入到 BuildConfig ([`app/build.gradle.kts`](app/build.gradle.kts))

在 App 的主要 [`build.gradle.kts`](app/build.gradle.kts) 中，會引入上述的腳本，並將取得的資訊定義為 `BuildConfig` 的欄位：

*   透過 `apply(from = "version-info.gradle.kts")` 匯入腳本。
*   透過 `by extra` 取得 `getGitSha` 與 `getBuildTime` 函數的參考。
*   在 `android { defaultConfig { ... } }` 區塊中，使用 `buildConfigField` 將這些字串常數寫入到自動生成的 `BuildConfig.java` 檔案中。

```kotlin
// 摘錄自 build.gradle.kts
apply(from = "version-info.gradle.kts")

val getGitSha: () -> String by extra
val getBuildTime: () -> String by extra

android {
    defaultConfig {
        // ...
        buildConfigField("String", "GIT_SHA", "\"${getGitSha()}\"")
        buildConfigField("String", "BUILD_TIME", "\"${getBuildTime()}\"")
    }
    
    buildFeatures {
        buildConfig = true // 必須開啟 buildConfig 功能
    }
}
```

## 3. 在 Java 程式碼中使用 ([`MainActivity.java`](app/src/main/java/com/earthbook/log_exception_module/MainActivity.java))

在編譯過程中，Android Gradle Plugin 會根據上述設定自動產生一個 `BuildConfig.java` 類別，裡面包含了 `GIT_SHA` 和 `BUILD_TIME` 兩個靜態字串常數。

在 Java 程式碼中，我們就可以直接透過 `BuildConfig` 類別來存取這些編譯時期的資訊，並將其顯示在畫面上：

```java
// 摘錄自 MainActivity.java
textView.append("GIT_SHA: " + BuildConfig.GIT_SHA);
textView.append("BUILD_TIME: " + BuildConfig.BUILD_TIME);
```

## 總結流程

1.  **編譯前**：`version-info.gradle.kts` 執行 Git 指令並取得當前時間。
2.  **編譯中**：`build.gradle.kts` 呼叫腳本取得字串，產生 `BuildConfig.java`。
3.  **執行時**：Java 程式碼讀取 `BuildConfig.java` 中的靜態常數，將 Git SHA 與編譯時間顯示在畫面上。
