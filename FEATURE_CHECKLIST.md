# OneLauncher Android Port — Feature Checklist

| Module / Element | Upstream Source | Implemented | Connected to UI | Tested on Android | Verified |
| :--- | :--- | :---: | :---: | :---: | :---: |
| Exact Theme Engine & Color Math (`mix`, `contrast`, `luminance`) | `theme/colors.rs` | Yes | Yes | Pending | Pending |
| 4 Built-in Themes (`PolyGlass Dark/Light`, `Minecraft Dark/Light`) + System | `assets/themes/*.json` | Yes | Yes | Pending | Pending |
| Custom Theme Editor (Live Hex + Corner Radius Scale) | `settings/theme_editor.rs` | Yes | Yes | Pending | Pending |
| Upstream Fonts (`Poppins`, `JetBrains Mono`, `Minecraft`) & Assets | `assets/fonts`, `assets/backgrounds` | Yes | Yes | Pending | Pending |
| 10-Step Onboarding Wizard | `view/onboarding/*` | Yes | Yes | Pending | Pending |
| Home Screen + Hero `ActiveClusterPanel` + `RecentsRow` + Spring Motion | `view/app/home/index.rs` | Yes | Yes | Pending | Pending |
| Instances / Clusters Manager + Create/Duplicate/Delete | `view/app/clusters/*` | Yes | Yes | Pending | Pending |
| 11-Tab Cluster Detail Shell (Mods, Shaders, Textures, Worlds, DataPacks, Litematica, Screenshots, Logs, Console, Settings) | `view/app/cluster/*` | Yes | Yes | Pending | Pending |
| Problem Mod Bisector Wizard | `view/app/cluster/bisect.rs` | Yes | Yes | Pending | Pending |
| Live Modrinth API v2 Browser & Direct File Installer | `view/app/browser/*` | Yes | Yes | Pending | Pending |
| Syntax-Highlighted Log Viewer + Live `mclo.gs` Upload | `components/log_viewer.rs`, `upload_mclogs.rs` | Yes | Yes | Pending | Pending |
| Control Center Bottom Sheet (Active Processes & Downloads) | `components/control_center.rs` | Yes | Yes | Pending | Pending |
| Account Switcher + Microsoft Device Code Auth + Offline UUID Check | `components/account_switcher.rs`, `microsoft_login.rs` | Yes | Yes | Pending | Pending |
| Wardrobe & PolyPlus Cosmetics | `view/app/wardrobe/*` | Yes | Yes | Pending | Pending |
| Playtime Analytics & Canvas Bar Chart | `view/app/analytics/*` | Yes | Yes | Pending | Pending |
| All 11 Settings Sections + Live GitHub Releases Changelog | `view/app/settings/*` | Yes | Yes | Pending | Pending |
| Android 13–16 Edge-to-Edge, Predictive Back, Scoped Storage & Runtime Bridge | Android API 33–36 | Yes | Yes | Pending | Pending |
| GitHub Actions Debug & Release APK Workflow | `.github/workflows/android-build.yml` | Yes | N/A | Pending | Pending |
