package com.android.launcher3.caddy

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color

/** Material You palette bridge for Caddy on the AOSP Launcher3 host. */
object CaddyMaterialYou {
    private fun isNight(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    private fun systemColor(context: Context, name: String): Int? {
        val id = context.resources.getIdentifier(name, "color", "android")
        if (id == 0) return null
        return runCatching { context.resources.getColor(id, context.theme) }.getOrNull()
    }

    fun surfaceContainer(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral1_800" else "system_neutral1_100")
            ?: if (isNight(context)) Color.rgb(55, 61, 65) else Color.rgb(238, 240, 243)

    fun accent(context: Context): Int = CaddyCardRenderer.resolveDynamicColor(context)

    fun onSurface(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral1_50" else "system_neutral1_900")
            ?: if (isNight(context)) Color.WHITE else Color.BLACK

    fun outlineVariant(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral2_600" else "system_neutral2_300")
            ?: Color.GRAY
}
