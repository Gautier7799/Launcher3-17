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
| Home screen | Auto-add shortcuts via `pref_add_icon_to_home` in launcher prefs | Existing binding |
| Dock | iOS Dock keys: `pref_ios_dock`, `pref_ios_dock_icon_scale`, `pref_ios_dock_icon_spacing`, `pref_ios_dock_opacity` | Existing implementation; protected from unrelated edits |
| About | Launcher version and repository link | Existing basic page |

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

## Dependency audit (repository comparison)

The target Launcher3 build already declares Compose UI, Foundation, Material 3, Material icons, Activity Compose, Navigation Compose, Lifecycle ViewModel Compose, and Graphics Shapes. These cover much of the UI foundation needed for a native Compose settings surface.

The pinned Lawnchair build additionally declares libraries and plugins not yet proven present in the target, including:
- DataStore Preferences and the Opto preference stack (core/domain/Compose).
- Accompanist adaptive, drawable-painter, and permissions.
- Kotlin serialization plugin/runtime and Retrofit/OkHttp.
- Coil Compose, reorderable, Room, and several feature-specific libraries.
- Lawnchair-specific resources, services, manifest entries, and preference storage/migration code.

Do not add these dependencies wholesale. First map each imported file's actual imports and transitive owners; only add a dependency when a selected target feature requires it. Prefer adapting settings to Launcher3's existing preference/storage APIs to avoid a parallel source of truth. The target uses a distinct Gradle version catalog and Android source-set layout, so Lawnchair catalog aliases cannot be copied verbatim.

## Required rule for every new feature

1. Add or update a stable preference definition/key.
2. Bind the UI control to the feature's real state/configuration.
3. Apply changes through the owning feature API, not a second disconnected preference store.
4. Restore the setting after process restart and handle defaults/migration.
5. Add a row here with page, key, owner API, default, and test.
6. Add a behavior test proving that changing the setting changes the feature.

No inert controls, placeholder toggles, or duplicate sources of truth. If a feature does not exist yet, record it as pending and do not expose a fake working control.

## Import status

- Pinned Lawnchair preference/storage source scope: 141 files.
- Imported into the isolated `ported/` snapshot: 46 files (36 in the original batches, plus 10 in the latest two import commits).
- Remaining in this scope: 95 files.
- All imported files remain outside Gradle source sets intentionally. This is a source snapshot, not yet a runnable settings implementation.
- Before integration, reconcile remaining source files, resources, manifest declarations, external services, preference contracts, and target API differences. Do not move the imported tree into `src/` wholesale.
