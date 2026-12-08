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

### Scope

- `minSdk` and `targetSdk` are both **37**. The source uses Android 17 APIs and is not expected to
  run on earlier releases.
- Quickstep (Recents) is out of scope. It requires platform signing, privileged installation in
  `system_ext/priv-app`, SystemUI integration, and AOSP prebuilts. See
  [GRADLE_BUILD_ROADMAP.md](GRADLE_BUILD_ROADMAP.md).
- AppFunctions metadata is not generated for this product. The AndroidX AppFunctions runtime is on
  the classpath, but the AppFunction services are removed from the merged manifest.
- SystemUI plugin, stats-log and bubble shims remain compile-only adapters. They are documented in
  [GRADLE_BUILD_ROADMAP.md](GRADLE_BUILD_ROADMAP.md).
