/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.launcher3.applibrary

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppInfo(
    val label: String,
    val packageName: String,
    val category: AppCategory,
    val icon: ImageBitmap,
)

enum class AppCategory(val title: String) {
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity"),
    ENTERTAINMENT("Entertainment"),
    PHOTO_VIDEO("Photo & Video"),
    GAMES("Games"),
    READING("Reading & Info"),
    TRAVEL("Travel"),
    UTILITIES("Utilities"),
}

object AppRepository {
    private const val ICON_PX = 160

    suspend fun load(context: Context): List<AppInfo> = withContext(Dispatchers.Default) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            .asSequence()
            .filter { it.activityInfo.packageName != context.packageName }
            .map { ri ->
                val pkg = ri.activityInfo.packageName
                AppInfo(
                    label = ri.loadLabel(pm).toString(),
                    packageName = pkg,
                    category = categoryOf(ri.activityInfo.applicationInfo.category, pkg),
                    icon = ri.loadIcon(pm).toBitmap(ICON_PX, ICON_PX).asImageBitmap(),
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun categoryOf(category: Int, pkg: String): AppCategory = when (category) {
        ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
        ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
        ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_AUDIO -> AppCategory.ENTERTAINMENT
        ApplicationInfo.CATEGORY_IMAGE -> AppCategory.PHOTO_VIDEO
        ApplicationInfo.CATEGORY_NEWS -> AppCategory.READING
        ApplicationInfo.CATEGORY_MAPS -> AppCategory.TRAVEL
        else -> guessFromPackage(pkg)
    }

    /** Many system apps do not declare a category, so fall back to a package-name heuristic. */
    private fun guessFromPackage(pkg: String): AppCategory {
        val p = pkg.lowercase()
        return when {
            "camera" in p || "photos" in p || "gallery" in p -> AppCategory.PHOTO_VIDEO
            "message" in p || "mms" in p || "dialer" in p || "contacts" in p ||
                "whatsapp" in p -> AppCategory.SOCIAL
            "youtube" in p || "music" in p || "video" in p -> AppCategory.ENTERTAINMENT
            "calendar" in p || "docs" in p || "drive" in p -> AppCategory.PRODUCTIVITY
            "maps" in p || "travel" in p -> AppCategory.TRAVEL
            else -> AppCategory.UTILITIES
        }
    }
}
