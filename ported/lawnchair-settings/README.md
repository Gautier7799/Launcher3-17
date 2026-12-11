# Lawnchair settings source transfer

This directory contains a pinned, verbatim source snapshot of the selected Lawnchair settings code.

- Source repository: https://github.com/Gautier7799/NothingOS5-Lawnchair-16.7
- Source ref: `4769e751d759c63dde27cebdd2eecc76037bcef6`
- Target branch: `feature/lawnchair-settings-transfer`
- Import root: `ported/lawnchair-settings/src/app/lawnchair/`

## Import status

The selected source scope contains 140 Kotlin/Java/XML files under:

- `lawnchair/src/app/lawnchair/preferences/`
- `lawnchair/src/app/lawnchair/preferences2/`
- `lawnchair/src/app/lawnchair/ui/preferences/`

All 140 files are now present in the isolated target snapshot. The source/target recursive Git trees were compared at the pinned source commit and current target branch; no files in this selected scope are missing.

This completes the source snapshot only. It does **not** mean the settings have been merged into Launcher3 or that the imported sources compile in the target.

## Integration boundary

These files intentionally remain outside Launcher3's Gradle source sets. The upstream implementation depends on Lawnchair-specific preference managers, app/launcher services, resources, manifest declarations, and external libraries. Copying the tree into `src/` wholesale would create unresolved dependencies and may create a second preference store.

The target standalone product is `aospWithoutQuickstepDebug`. Quickstep-only sources must remain excluded from that product.

## Planned integration sequence

1. Map imported preference keys and storage contracts to Launcher3's existing `LauncherPrefs`, `InvariantDeviceProfile`, and feature-owned APIs. Do not introduce DataStore or another preference store unless a specific feature requires it and the migration is designed.
2. Inventory the exact resource, manifest, and external-library requirements for the selected settings screens.
3. Port reusable Compose preference primitives and layout components to the target's Material 3 theme and available dependencies.
4. Build the dashboard and integrate destinations incrementally.
5. Bind every visible setting to a real Launcher3 capability; unsupported features remain explicitly pending and are not shown as working toggles.
6. When a new launcher capability is implemented, add its preference binding in the same change and update `SETTINGS_INTEGRATION_REGISTRY.md`.
7. Build and run targeted UI/behavior checks after each integration slice.

See `SETTINGS_INTEGRATION_REGISTRY.md` for the page map, integration rules, and known blockers.
