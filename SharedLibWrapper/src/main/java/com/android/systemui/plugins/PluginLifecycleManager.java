package com.android.systemui.plugins;

import android.content.ComponentName;

public interface PluginLifecycleManager<T extends Plugin> {
    ComponentName getComponentName();

    String getPackage();

    T getPlugin();

    default boolean isLoaded() {
        return getPlugin() != null;
    }

    default void loadPlugin() {}

    default void unloadPlugin() {}
}
