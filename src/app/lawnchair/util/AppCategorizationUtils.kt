/*
 * Copyright 2026, Lawnchair
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package app.lawnchair.util

import android.content.Context
import android.graphics.Color
import com.android.launcher3.model.data.AppInfo
import com.android.launcher3.model.data.ItemInfoWithIcon
import java.util.Locale

/**
 * The subset of Lawnchair's app classifier used by the App Library.
 *
 * Flowerpot rules are optional in Launcher3-17, so this keeps the system/Google/other buckets
 * and leaves the remaining apps in "Other" instead of dropping them.
 */
fun categorizeAppsWithSystemAndGoogle(
    apps: List<AppInfo>,
    context: Context,
): Map<String, List<AppInfo>> {
    val systemApps = mutableListOf<AppInfo>()
    val googleApps = mutableListOf<AppInfo>()
    val otherApps = mutableListOf<AppInfo>()
    val seenKeys = mutableSetOf<String>()

    apps.forEach { app ->
        val packageName = app.targetPackage ?: return@forEach
        val key = "${app.componentName?.flattenToString()}#${app.user.hashCode()}"
        if (!seenKeys.add(key)) return@forEach

        when {
            packageName.startsWith("com.google.") -> googleApps.add(app)
            (app.runtimeStatusFlags and ItemInfoWithIcon.FLAG_SYSTEM_YES) != 0 ->
                systemApps.add(app)
            else -> otherApps.add(app)
        }
    }

    val result = linkedMapOf<String, List<AppInfo>>()
    fun add(name: String, list: List<AppInfo>) {
        if (list.isNotEmpty()) {
            result[name] = list.sortedBy { it.title.toString().lowercase(Locale.ROOT) }
        }
    }
    add("System Apps", systemApps)
    add("Google Apps", googleApps)
    add("Other", otherApps)
    return result
}

/** Neutral folder tint used when the system accent cannot be resolved. */
fun resolveFolderPreviewColor(context: Context): Int = Color.GRAY
