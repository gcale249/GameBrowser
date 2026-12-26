# GameBrowser

Android gaming-focused web browser built with Kotlin and Android WebView.

## Features
- Russian gaming-inspired interface and quick links to Minecraft, Roblox, YouTube Gaming and Twitch
- Address/search field and browser navigation controls
- Basic ad/tracker request blocking using a built-in host list (not a complete ad blocker)
- Android Picture-in-Picture floating browser window on supported devices (open a website, tap **ОКНО**, then switch apps)
- Browser game mode keeps the screen awake while GameBrowser is open

## Limitations
- Picture-in-Picture is a floating mini-window, not a persistent background service. Android may stop the app if it is force-stopped or memory is needed.
- Game mode affects GameBrowser only; it cannot boost or control Minecraft, Roblox, or other separate apps.
- Some ads may still appear because ad delivery can use the same domains as site content.
- The app opens game websites; it does not run native Minecraft or Roblox gameplay inside the browser.

## Build APK
The GitHub Actions workflow builds a debug APK on every push. Open **Actions**, select **Android APK**, and download the `GameBrowser-debug-apk` artifact from a successful run.
