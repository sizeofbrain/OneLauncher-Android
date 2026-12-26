# OneLauncher Android

Native Kotlin + Jetpack Compose port of [Polyfrost/OneLauncher](https://github.com/Polyfrost/OneLauncher) targeting **Android 13, 14, 15, and 16** (`minSdk = 33`, `compileSdk = 36`, `targetSdk = 36`).

## Highlights
- Exact color engine, contrast math, spring motion (`omega = 19`, `damping = 1.0`), and all 4 built-in themes (`PolyGlass Dark`, `PolyGlass Light`, `Minecraft Dark`, `Minecraft Light`) plus live Custom Theme Editor.
- Bundled upstream `Poppins`, `JetBrains Mono`, and `Minecraft` fonts and brand assets.
- Full 10-step Onboarding, Home, Instances, 11-tab Cluster Shell, Mod Bisector, Live Modrinth API v2 Browser & Downloader, Wardrobe, Analytics, Control Center, Microsoft Device Code + Offline Accounts, `mclo.gs` Log Uploader, and all 11 Settings sections.
- Android 13–16 Scoped Storage, edge-to-edge UI, predictive back gesture, GPU renderer selection (`GL4ES`, `MobileGlues`, `Zink`, `ANGLE`), and embedded JRE / external launcher bridge.

## Building via GitHub Actions
Push to `main` or trigger **Build OneLauncher Android APK** in GitHub Actions to compile both Debug and Release APKs automatically.
