# TradeX Live V16 — Android private watchlist

Independent, personal-use Android project. No simulated prices, no order submission, no customer accounts and no API secret in the APK. A paid Kite Connect subscription and a daily access token for your own account are required. No Render dependency for fetching quotes on the phone. The token exchange must be performed separately on your PC or your secure backend. Use Kite for actual trading.

## Build the APK (GitHub Actions — no local Android Studio needed)

1. Extract this ZIP. Make a NEW private GitHub repository (not your Render backend repository), e.g. `tradex-android`. Initialize with a README so there is a main branch.
2. Upload the contents of this project directory to the repository root (not the ZIP itself). Preserve `app/src/main/...` and the hidden `.github/workflows/build-apk.yml` folder. If the GitHub web uploader omits the hidden folder, create a new file at `.github/workflows/build-apk.yml` and paste the supplied workflow content. Do not upload secrets. Commit to main.
3. In the repository, open Actions > Build Android APK > Run workflow > main > Run workflow. A push to main also triggers the workflow. If prompted, enable Actions for the repo.
4. After the workflow succeeds, open the run, download the `TradeX-Live-APK` artifact ZIP, extract it, transfer `app-debug.apk` to your Android phone, and install it. Android may ask for permission to install apps from your file manager. Only install your own build. This is a debug build, not a Play Store release.

Alternatively, open this project root in Android Studio, use JDK 17/Gradle 8.9 and Android SDK 35, sync, then Build > Generate App Bundles or APKs > Generate APKs. The debug APK is under `app/build/outputs/apk/debug/app-debug.apk`.

## Connect Kite

Use the daily access token you already generate for your paid app. If needed, on Windows double-click `GET_DAILY_TOKEN.bat` (Python installed), enter your API key and secret locally, sign in on official Kite in the browser, then paste only the fresh request_token or the redirected URL back into the PC program. Your existing registered redirect URL may return an error but still show the token in its address bar. If your working backend already exchanged the request_token, do not reuse it; use that access token or start a new login. The helper does not write credentials. Never send them through chat or GitHub.

Open the installed Android app and enter your own Zerodha client ID, paid key and daily access token. The app checks the account ID via the profile endpoint. Credentials are held only in process memory, not preferences; after the process closes, enter them again. If expired, generate a fresh daily token. This is a personal viewer, not a public data feed. The WebSocket and quote APIs do not require a static IP for viewing; real API order placement is not implemented.

## Watchlist and graphs

- Starts with NIFTY 50, NIFTY BANK, SENSEX, BANKEX and selected stocks. Quotes are fetched from Kite, then its WebSocket streams LTP updates. When the stream is unavailable, snapshots are attempted every five seconds (subject to response time); a connected stream is supplemented by a snapshot approximately every minute. No fake data fallback. Last traded prices can remain unchanged while markets are closed. Receipt timestamps are not trade timestamps. Gray prices may be stale; check the connection status.
- Tap + Instrument and enter an exact `EXCHANGE:TRADINGSYMBOL` copied from Kite. NFO/BFO CE/PE symbols must include the actual expiry and strike as listed by Kite. Long-press a row to remove it. Only symbols are saved on the device.
- Tap a row for historical candles (1m, 5m, 15m, daily). Tap Refresh chart for an updated historical chart. Candle charts are not assembled tick-by-tick. Missing/invalid symbols show no quote. No option chain picker yet.
- BUY/SELL opens official Kite, not a pre-filled order and not an in-app execution engine. SIP opens Coin. This is not an authorised multi-customer trading platform.

## Verification and limitations

Standalone Java tests verify the binary stream decoder for multiple packets, INR and currency scaling, heartbeat and truncated messages. The Android project is provided as source: this environment lacks Android SDK/Gradle and network access to download them; the APK has not been built or tested on a phone or against an actual Kite session here. GitHub Actions workflow must run successfully before an APK exists. Do not use this as the sole source of prices for trading decisions. No customer trading or public market data redistribution is enabled.

Official documentation: https://kite.trade/docs/connect/v3/ and https://kite.trade/docs/connect/v3/websocket/.
