# RUPOQUE Theme (live wallpaper for Android)

A black animated live wallpaper. A masked human figure with red eyes aims a pistol and fires at the neon name RUPOQUE. The shot hits one letter, which flashes white and glitches while the other letters shake and sparks fly.

Built for the Motorola Edge 50 Fusion (Android 14 / Hello UI), works on Android 7.0 and up.

## Build the APK (pick one way)

### A. Android Studio (easiest)
1. Install Android Studio (free): https://developer.android.com/studio
2. File > Open, choose this folder (RupoqueTheme). Wait for Gradle sync to finish.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Click "locate" in the popup. The file is `app/build/outputs/apk/debug/app-debug.apk`.

### B. GitHub (no installs)
1. Create a free GitHub repository and upload this whole folder (including the hidden `.github` folder).
2. Open the Actions tab, run "Build APK" (it also runs on every push).
3. When it finishes, download the `rupoque-theme-apk` artifact and unzip it to get `app-debug.apk`.

## Install on your phone
1. Copy `app-debug.apk` to the phone and open it. Allow "Install unknown apps" for your file manager or browser if asked.
2. Open the "RUPOQUE Theme" app.
3. Choose the name color, name style and shot speed.
4. Tap "Set as wallpaper", then "Set wallpaper" on the preview screen.

## What it does
- The name pulses and flickers softly while idle.
- The shooter fires every few seconds, on every screen unlock, and when you tap the home screen.
- Settings (color, style, speed) apply the next time the wallpaper is shown.
- It stops drawing when the screen is off or an app covers the wallpaper, to save battery.

## Limits
- The lock screen and Always-On Display cannot run custom animations on most phones. The wallpaper shows on the home screen, and on the lock screen on some versions.
- App icons and the system font are not part of a wallpaper app. Use an icon pack with a launcher such as Nova, plus Settings > Wallpaper & style on the phone.

## Files
- `RupoqueWallpaperService.kt`: all the drawing and animation
- `MainActivity.kt`: the settings screen
- `Prefs.kt`: saved settings

## Photo and names (version 2)
- Your photo is built in at `app/src/main/res/drawable-nodpi/couple.jpg`. To use another photo, replace that file with a new JPG named `couple.jpg` (same black background works best).
- The shooter now stands in the top-left black area. Each time he fires, "Rupoque + Jamee" pops up under the name for a couple of seconds, with the three parts in three different colors (your name color, gold, cyan).
- To change the text, edit `revealParts` near the top of `RupoqueWallpaperService.kt`.
