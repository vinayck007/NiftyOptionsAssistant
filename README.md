# NIFTY Options Assistant — Android starter

This is a **source project**, not a compiled APK. It is an offline/manual-input prototype.

## Features
- Enter NIFTY spot, VWAP, EMA 20, RSI and optional option premium.
- Rule-based bullish / bearish / no-trade bias.
- Displays a simple rule score, risk score, and illustrative premium stop/target.

## Important limitations
- No live market feed, option-chain/OI analysis, backtesting, alerts, or order placement.
- The risk score is a simple educational rule, not a validated probability or prediction.
- Example 20% stop / 30% target are illustrative only, not personalized trading advice.

## Build APK from your phone using GitHub Actions
1. Create a new GitHub repository and set its default branch to `main`.
2. Upload the **contents** of this ZIP into the repository (including the hidden `.github/workflows/android-apk.yml` file). Make sure `build.gradle`, `settings.gradle`, and the `app` folder are at the repository root.
3. Open the repository's **Actions** tab. Enable workflows if GitHub asks.
4. Select **Build Android APK** → **Run workflow**. A push to `main` also starts a build.
5. When the run finishes successfully, open it and download the artifact named `NIFTY-Options-Assistant-debug-apk`.
6. Extract the artifact ZIP on your Android phone and tap the APK to install. Android may ask you to allow installing apps from that browser/files app.

The cloud workflow uses Java 17, Gradle 8.9, and Android SDK 35. It builds a debug APK; it is not a Play Store release-signed APK.

## Kite integration
This version does not connect to Zerodha. For a real-time Kite Connect version, use a secure backend. Never put the Kite API secret or access token in the Android app.
