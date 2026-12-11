# TRADER YOUSSEF

Native Android XAUUSD trade, risk and margin calculator.

## Features
- Buy / Sell trade direction
- Account balance, entry, exit and stop-loss inputs
- Manual lot size with quick lot presets
- Configurable contract size (default 100 oz per 1.00 lot)
- Base leverage and temporary DMR 1:200 toggle
- Estimated gross P/L, required margin, free margin, stop risk and risk/reward
- Editable Margin Call and Stop Out thresholds
- Offline calculation; no account login or market-data connection

## Build
Open this repository in Android Studio (Giraffe or newer) and build the `app` debug variant. GitHub Actions also builds a debug APK on pushes to `main`.

## Important
The calculator uses a simplified margin estimate: entry price × lot size × contract size ÷ leverage. Actual broker margin can differ by symbol, account type, market session and temporary leverage rules. Results exclude spread, commission and swap. Confirm all contract and margin settings in Alpari MT4.
