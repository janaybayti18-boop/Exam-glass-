# ExamGlass v1.3

Native Android countdown widget. Tap the widget or open ExamGlass to select an exam date and start time (IST), then save to update all widgets. Original default: 23 February 2027 at 10 AM IST. The date is saved on the device. Final 24 hours show a live countdown. No ads or Internet permission.

## Adaptive Glass
- The widget automatically chooses a tinted light or dark glass surface, readable countdown text, and a matching progress bar from your home-screen wallpaper colors.
- Android 8.1 (API 27) and newer: uses Android's wallpaper color summary, not the wallpaper photo. Android 12+ can use system accent colors when the wallpaper palette is unavailable. Android 8.0 or unsupported launchers/wallpapers use a neutral glass fallback.
- Updates when the wallpaper-color listener is active, and also during regular widget refreshes or when you open ExamGlass. Launcher and battery restrictions can delay background updates (normally scheduled every 30 minutes).
- No wallpaper, storage or internet permissions. Translucent styling is simulated glass, not actual wallpaper blur or refraction.

## Download
Use [Releases](https://github.com/janaybayti18-boop/Exam-glass-/releases) for a published APK, or download the ExamGlass-APK artifact from a successful [GitHub Actions build](https://github.com/janaybayti18-boop/Exam-glass-/actions). Extract the artifact and install the debug APK. Debug signatures can differ between builds, requiring uninstalling the older version first. Exact alarm access is recommended. ColorOS timing behavior and wallpaper changes should be tested on the device.
