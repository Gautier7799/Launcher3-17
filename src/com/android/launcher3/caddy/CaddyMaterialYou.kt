package com.android.launcher3.caddy

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color

/** Material You palette bridge for Caddy on the AOSP Launcher3 host. */
object CaddyMaterialYou {
    fun isNight(context: Context): Boolean =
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

    /** Sheet surface: a neutral container warmed by a trace of the wallpaper accent. */
    fun surface(context: Context): Int = blend(
        surfaceContainer(context),
        systemColor(context, if (isNight(context)) "system_accent1_900" else "system_accent1_100")
            ?: accent(context),
        0.04f,
    )

    /** Card surface: slightly raised above the sheet. */
    fun cardSurface(context: Context): Int = if (isNight(context)) {
        systemColor(context, "system_neutral1_700") ?: Color.rgb(66, 71, 75)
    } else {
        Color.WHITE
    }

    fun accent(context: Context): Int = if (isNight(context)) {
        systemColor(context, "system_accent1_200")
            ?: systemColor(context, "system_accent2_200")
            ?: CaddyCardRenderer.resolveDynamicColor(context)
    } else {
        CaddyCardRenderer.resolveDynamicColor(context)
    }

    fun onSurface(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral1_50" else "system_neutral1_900")
            ?: if (isNight(context)) Color.WHITE else Color.BLACK

    fun outlineVariant(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral2_600" else "system_neutral2_300")
            ?: Color.GRAY

    private fun blend(base: Int, overlay: Int, amount: Float): Int = Color.rgb(
        Math.round(Color.red(base) * (1f - amount) + Color.red(overlay) * amount),
        Math.round(Color.green(base) * (1f - amount) + Color.green(overlay) * amount),
        Math.round(Color.blue(base) * (1f - amount) + Color.blue(overlay) * amount),
    )
}
