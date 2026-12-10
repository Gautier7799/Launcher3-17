# Launcher3

This repository is a mirror of AOSP (Android Open Source Project) Launcher3, making it easier to
view the sources of each release on GitHub.

## Official Source

The official AOSP Launcher3 source is maintained at:
https://android.googlesource.com/platform/packages/apps/Launcher3

## Standalone baseline build (Android 17)

The `build/standalone-gradle-fix` branch builds a conventional, installable Home application
without Quickstep, from a plain clone. No AOSP checkout or Soong output is required.

Supported product: **`aospWithoutQuickstepDebug` on Android 17 (API 37)**.

### Requirements

- JDK 21
- Android SDK platform `android-37.0` and matching build-tools
- Initialized submodules:

  ```shell
  git submodule update --init --recursive
  ```

### Build

```shell
./gradlew --non-interactive :assembleAospWithoutQuickstepDebug
```

The APK is written to:

```text
build/outputs/apk/aospWithoutQuickstep/debug/*.apk
```

The file name is derived from the checkout directory name (for example
`Launcher3-aosp-withoutQuickstep-debug.apk` in CI).

### Settings and dock

The launcher settings activity uses a Material 3 dynamic-color theme and a Material toolbar. The
top of the list has an **Appearance** category with live controls:

- **Themed icons** writes the existing `icon_theme_id` preference through `ThemePreference`, so
  the workspace updates without restarting the launcher.
- **Dock background** writes `pref_ios_dock`; the hotseat draws a liquid-glass pill behind the
  icons. The glass uses a blurred PixelCopy of the launcher behind the dock, a wallpaper-derived
  tint, a specular rim and a soft elevation shadow. It is on by default and is skipped on vertical
  (landscape) hotseats.
- **Dock icon size** writes `pref_ios_dock_icon_scale` (100-125%) and scales only the dock icons.
- **Dock background opacity** writes `pref_ios_dock_opacity` (10-100%) and controls how much of
  the wallpaper shows through the glass.

The dock shows four 68dp icons, like the reference iPhone layout. Long-press an empty area of the
home screen and choose **Home settings** to reach this screen; there is no settings icon on the
home screen. The home-screen app drawer button was removed; swipe up or use the workspace
long-press **All apps** entry instead.

### App Library

Swipe left past the last workspace page (or use the workspace long-press **App Library** entry)
to open a Compose App Library. It lists installed apps in iOS-style category cards, with a search
field and a close button. Category cards show up to four icons; larger categories collapse the
extra apps into a 2x2 cluster. The screen is a separate translucent-free activity with its own
dark glass background so the home screen controls do not show through.

The hotseat has no search bar in this standalone product: `config_show_search_bar` is `false`, so
the hotseat does not reserve the QSB height and the icons sit at the bottom of the screen. On a
fresh database, when the AOSP default layout cannot resolve its package names, the default layout
parser fills an empty hotseat (and an entirely empty workspace) with the installed launcher apps.

An **About** category shows the build version.

### Emulator smoke test

`.github/workflows/baseline-apk.yml` builds the APK and runs an API 37 emulator smoke test. The
test installs the APK, sets it as the Home activity, launches it, opens the launcher settings, and
opens the widget picker. It also verifies that the Appearance and About preference categories
render (including **Dock background**, **Dock icon size** and **Dock background opacity**), writes `pref_ios_dock`
through the app's data directory, and checks that the launcher restarts and stays resumed with the
dock enabled. It also starts the App Library, checks that the title, search field and a category
render, and captures `app-library.png`. It fails when logcat contains a
`com.android.launcher3` fatal exception. The preinstalled launcher is disabled first because its
taskbar sampling listener aborts SurfaceFlinger on the headless runner.

The API 37 `google_apis` image cannot serve `adb shell screencap`: the goldfish mapper aborts with
`Assertion failed: !rcEnc->featureInfo()->hasReadColorBufferDma`. The workflow captures the
settings and dock screenshots through the emulator console with
`adb emu screenrecord screenshot` (capped at 30 seconds so a stuck console cannot hang the job).

The widget picker is guarded by a signature permission, so the shell cannot start it directly.
The debug build adds `WidgetPickerLauncherActivity` under `src/debug`; it starts the same
`ACTION_PICK` intent from inside the launcher process for the smoke test.

### Widget taps and deep links

Android widgets do not have an iOS-style `widgetURL`. The app that provides a widget attaches a
`PendingIntent` to each clickable view with `RemoteViews.setOnClickPendingIntent()`. That intent
can open a deep link (`ACTION_VIEW` with a `Uri`), an explicit activity, or a broadcast. Launcher3
hosts the widget and forwards touch events; the provider's `PendingIntent` decides what opens.

### Scope

- `minSdk` and `targetSdk` are both **37**. The source uses Android 17 APIs and is not expected to
  run on earlier releases.
- Quickstep (Recents) is out of scope. It requires platform signing, privileged installation in
  `system_ext/priv-app`, SystemUI integration, and AOSP prebuilts. See
  [GRADLE_BUILD_ROADMAP.md](GRADLE_BUILD_ROADMAP.md).
- AppFunctions metadata is not generated for this product. The AndroidX AppFunctions runtime is on
  the classpath, but the AppFunction services are removed from the merged manifest.
- Platform flag classes that are not on a normal app's boot classpath are packaged as standalone
  `Flags` classes with every flag disabled.
- SystemUI plugin, stats-log and bubble shims remain compile-only adapters. They are documented in
  [GRADLE_BUILD_ROADMAP.md](GRADLE_BUILD_ROADMAP.md).
