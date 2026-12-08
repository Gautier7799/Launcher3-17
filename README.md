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

### Emulator smoke test

`.github/workflows/baseline-apk.yml` builds the APK and runs an API 37 emulator smoke test. The
test installs the APK, sets it as the Home activity, launches it, opens the launcher settings, and
opens the widget picker. It fails when logcat contains a `com.android.launcher3` fatal exception.
The preinstalled launcher is disabled first because its taskbar sampling listener aborts
SurfaceFlinger on the headless runner.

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
