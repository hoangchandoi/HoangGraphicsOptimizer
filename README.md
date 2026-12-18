# Hoang Graphics Optimizer 0.2 Alpha

A practical Android utility with an optional Shizuku bridge.

## What works in 0.2
- Reads the device's physical display resolution using Android's `wm size` command through Shizuku.
- Applies reversible global display-size presets (90%, 80%, 70%, 60%).
- Restores the default display size with `wm size reset`.
- The app asks before applying the most aggressive 60% preset.

## Requirements
- Android 6.0+ to install.
- Shizuku 12.2+ running and permission granted.
- On Android 11+, Shizuku can be started using Wireless debugging without a PC. Older Android versions generally need a PC for initial ADB setup unless rooted.

## Important limits
This changes the Android display size globally, not a game's internal renderer. It may reduce GPU pixel workload in games that render at the display resolution, but FPS gains are not guaranteed. Some games use a fixed internal resolution. It does not modify LOD, textures, shadows, trees, buildings, or game files. Use Restore if the UI becomes too small or blurry.

## Build
Push to `main` or run **Build Android APK** in GitHub Actions. Download the debug APK artifact from the workflow run.
