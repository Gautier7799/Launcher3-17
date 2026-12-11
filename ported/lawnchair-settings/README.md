# Lawnchair settings source transfer

This directory is an isolated, verbatim source-import area for the settings port.

- Source repository: https://github.com/Gautier7799/NothingOS5-Lawnchair-16.7
- Source ref: 4769e751d759c63dde27cebdd2eecc76037bcef6
- Target branch: feature/lawnchair-settings-transfer
- Import root: ported/lawnchair-settings/src/app/lawnchair/

## Important integration boundary

These files are intentionally stored outside Launcher3's Gradle source sets. This preserves the upstream implementation without making the current Launcher3 build compile incomplete Lawnchair packages.

The imported source is not yet a runnable settings implementation. Before moving any file into `src/`, resolve and port its referenced Lawnchair services, theme/util packages, resources, manifest declarations, serialization/navigation/adaptive dependencies, and preference storage contracts. Then adapt preference keys and operations to Launcher3's existing model where equivalent behavior exists.

## Planned integration sequence

1. Inventory and port preference storage contracts (SharedPreferences/DataStore, migrations, lifecycle).
2. Port Compose preference primitives and layout components with Launcher3 theme/resources.
3. Port navigation and dashboard, then each destination screen.
4. Bind each setting to an existing Launcher3 capability; explicitly mark unsupported features as unavailable rather than presenting inert controls.
5. When a new launcher capability is implemented, add its preference binding in the same change and update the capability-to-setting map.
6. Build and run targeted UI/behavior checks after each integration slice.

## Imported in this first source batch

Core activity, navigation, view model/interactor, dashboard, General/Home/Dock/App Drawer/Folder/Gesture/Search/Quickstep destinations, preference manager foundations, and selected switch/slider/scaffold controls.

This is a partial source import, not a claim that all 141 files in the upstream preference subtree have been transferred.
