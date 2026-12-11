# Settings integration registry

This registry is the hand-off contract for all future Launcher3 capability work. Do not re-open the Lawnchair source repository just to rediscover where a setting belongs: update this file whenever a capability or setting is added.

## Source baseline

- Repository: https://github.com/Gautier7799/NothingOS5-Lawnchair-16.7
- Pinned source commit: `4769e751d759c63dde27cebdd2eecc76037bcef6`
- Imported source root: `ported/lawnchair-settings/src/app/lawnchair/`
- Target implementation entry point: `src/com/android/launcher3/settings/LawnchairSettingsActivity.kt`

## Current Launcher3 settings implementation (verified)

| Current page | Current behavior / binding | Status |
|---|---|---|
| General | Themed icons through `ThemePreference`; notification dots opens Android notification settings | Existing binding |
| Home screen | Auto-add shortcuts via `pref_add_icon_to_home` in launcher prefs | Existing binding |
| Dock | iOS Dock keys: `pref_ios_dock`, `pref_ios_dock_icon_scale`, `pref_ios_dock_icon_spacing`, `pref_ios_dock_opacity` | Existing implementation; do not change as part of unrelated settings work |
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

## Required rule for new features

For every new launcher feature, in the same change:
1. Add or update the preference definition and stable key.
2. Bind the UI control to the feature's real state/configuration.
3. Apply changes through the owning feature API (not a second, disconnected preference store).
4. Restore the setting on process restart and handle defaults/migration.
5. Add a row to this registry with the page, key, owner API, default, and test.
6. Add a behavior test proving that changing the setting changes the feature.

No inert controls, placeholder toggles, or duplicate sources of truth. If a feature does not exist yet, record the setting as pending and do not expose a fake working control.

## Import status

The first import batches are intentionally isolated under `ported/` and are not compiled by the Launcher3 Gradle source set. The pinned upstream preference subtree contains 141 files. Imported files are a partial source snapshot; the remaining source files and external dependencies still need to be brought over and reconciled before claiming a complete source transfer. Do not move these files into `src/` wholesale: many reference Lawnchair-only packages, resources, services, and preference contracts.
