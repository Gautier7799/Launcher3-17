# Settings integration registry

This registry is the hand-off contract for all future Launcher3 capability work. Update it in the same change whenever a capability or setting is added.

## Source baseline

- Repository: https://github.com/Gautier7799/NothingOS5-Lawnchair-16.7
- Pinned source commit: `4769e751d759c63dde27cebdd2eecc76037bcef6`
- Imported source root: `ported/lawnchair-settings/src/app/lawnchair/`
- Target implementation entry point: `src/com/android/launcher3/settings/LawnchairSettingsActivity.kt`

## Current Launcher3 settings implementation

| Current page | Current behavior / binding | Status |
|---|---|---|
| General | Themed icons through `ThemePreference`; notification dots opens Android notification settings | Existing binding |
| Home screen | Auto-add shortcuts via `pref_add_icon_to_home`; workspace labels via `pref_workspace_items_label_hidden`; two-line All Apps names via `pref_enable_two_line_toggle`; grid through `LauncherPrefs.GRID_NAME` | Implemented; labels/two-line reload the launcher |
| Appearance | Icon shape through `ThemeManager.PREF_ICON_SHAPE` and `ShapesProvider.iconShapes` | Implemented; reloads the launcher |
| App drawer | Labels through `pref_all_apps_labels_visible`; background opacity/color through `pref_all_apps_background_alpha` and `pref_all_apps_background_color` | Implemented; `ActivityAllAppsContainerView` and `BaseAllAppsAdapter` read the keys |
| Folders | Background opacity/color through `pref_folder_background_alpha` and `pref_folder_background_color` | Implemented; `Folder.applyBackgroundStyle()` reads the keys |
| Gestures | Home-screen double tap through `pref_double_tap_action` (`none`, `app_library`, `all_apps`, `settings`) | Implemented; `Launcher` dispatches through `GestureDetector` |
| Backup & restore | JSON export/import of selected launcher preferences and Smart Actions through `SettingsBackupCodec`; reset action restores the settings exposed on these pages | Implemented; versioned typed codec with JVM round-trip tests |
| Dock | iOS Dock keys: `pref_ios_dock`, `pref_ios_dock_icon_scale`, `pref_ios_dock_icon_spacing`, `pref_ios_dock_opacity` | Existing implementation; protected from unrelated edits |
| About | Launcher version and repository link | Existing basic page |

## Settings keys added in this integration

| Key | Default | Owner API | Test |
|---|---|---|---|
| `pref_all_apps_background_alpha` | `100` | `ActivityAllAppsContainerView.getBackgroundColor()` | `SettingsBackupCodecTest.plainScalarBackupRemainsCompatible`; build verification |
| `pref_all_apps_background_color` | `0` (system) | `ActivityAllAppsContainerView.getBackgroundColor()` | Build verification |
| `pref_all_apps_labels_visible` | `true` | `BaseAllAppsAdapter.getIconOnCreateSetup()` | Build verification |
| `pref_folder_background_alpha` | `100` | `Folder.applyBackgroundStyle()` | Build verification |
| `pref_folder_background_color` | `0` (system) | `Folder.applyBackgroundStyle()` | Build verification |
| `pref_double_tap_action` | `"none"` | `Launcher.handleDoubleTapAction()` | Build verification |
| `icon_shape_model` | `""` (system) | `ThemeManager.PREF_ICON_SHAPE` | Build verification |

## Backup/restore tests

`tests/unit/src/com/android/launcher3/settings/SettingsBackupCodecTest.kt` covers typed scalar round trips, missing sections, legacy plain-scalar backups, and unsupported version rejection.

## Lawnchair source destinations to integrate

| Lawnchair source destination | Target capability area | Integration rule |
|---|---|---|
| GeneralPreferences | General / appearance | Bind to existing theme, icon, notification and launcher settings only where APIs exist |
| HomeScreenPreferences | Workspace | Use Launcher3 device profile, workspace model and existing preference APIs |
| DockPreferences | Hotseat / dock | Preserve current dock behavior and keys; change only when specifically requested |
| AppDrawerPreferences | All Apps | Bind to All Apps model and drawer configuration |
| FolderPreferences | Folder model and UI | Bind to current folder options and model |
| GesturePreferences | Gesture handling | Bind only to gestures actually implemented in Launcher3 |
| SearchPreferences | Search / QSB | Bind to current search providers and QSB implementation |
| QuickstepPreferences | Quickstep / recents | Keep Quickstep-specific settings conditional on the withQuickstep build |
| BackupAndRestorePreference | Backup / restore | Integrate only with a verified Launcher3 backup/export implementation |
| About and acknowledgements | About / licenses | Use local version/build metadata and included license notices; do not import Lawnchair update services blindly |

## Dependency audit

The target already declares Compose UI, Foundation, Material 3, Material icons, Activity Compose, Navigation Compose, Lifecycle ViewModel Compose, and Graphics Shapes. These are the preferred UI building blocks for the target settings surface.

The imported Lawnchair source is not a self-contained feature module. Verified dependencies and integration blockers include:

- `preferences2/IdpPreference.kt` imports DataStore Preferences and calls into `LawnchairApp`; the target must not gain a second preference store. Adapt its behavior to Launcher3's existing preference/device-profile APIs instead of adding DataStore by default.
- `preferences2/ReloadHelper.kt` imports `com.android.quickstep` and Lawnchair launcher/theme services. It is not suitable for the supported standalone `aospWithoutQuickstepDebug` product and must not be wired into that product.
- `ui/preferences/about/AboutViewModel.kt` imports Retrofit and both Lawnchair preference managers. The update-checking/about service must not be copied into the target merely to show local version and license information.
- `ui/preferences/about/NightlyBuildsRepository.kt` uses APK download/install and FileProvider flows plus Lawnchair utility APIs. Do not integrate this updater without a separate security, manifest, provider-path, and product-scope review.
- The wider Lawnchair tree also references Opto preference modules, Accompanist adaptive/drawable/permissions, Kotlin serialization, OkHttp, Coil, reorderable, Room, Lawnchair resources/services, and preference migrations. These must be mapped per selected feature; never copy the Lawnchair Gradle catalog wholesale.
- The target's standalone product excludes Quickstep. Any source importing `com.android.quickstep` is conditional or out of scope unless a supported Quickstep product is explicitly being built.

Prefer adapting selected controls to Launcher3's existing preference/storage APIs. Every imported file remains outside Gradle source sets until its imports, resources, manifest needs, and runtime owner have been resolved.

## Required rule for every new feature

1. Add or update a stable preference definition/key.
2. Bind the UI control to the feature's real state/configuration.
3. Apply changes through the owning feature API, not a second disconnected preference store.
4. Restore the setting after process restart and handle defaults/migration.
5. Add a row here with page, key, owner API, default, and test.
6. Add a behavior test proving that changing the setting changes the feature.

No inert controls, placeholder toggles, or duplicate sources of truth. If a feature does not exist yet, record it as pending and do not expose a fake working control.

## Import status

- Pinned Lawnchair settings source scope audited: 140 Kotlin/Java/XML files under `lawnchair/src/app/lawnchair/preferences*` and `lawnchair/src/app/lawnchair/ui/preferences/`.
- Imported into the isolated `ported/` snapshot: **140 of 140 files**. The import was checked against the recursive source and target Git trees; no files from this selected source scope remain missing.
- Source files are preserved from the pinned commit; they have not been moved into Gradle source sets or adapted for runtime.
- All imported files remain outside Gradle source sets intentionally. This is a complete source snapshot for the selected code scope, not a runnable settings implementation.
- The full Lawnchair resource tree, manifest changes, external services, dependency graph, and preference-storage migration are separate integration work. Do not move the imported tree into `src/` wholesale.
