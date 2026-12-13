package com.android.launcher3.caddy

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.util.TypedValue

/** Material You palette roles shared by every surface in the Caddy App Library. */
object CaddyMaterialYou {
    private fun isNight(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    private fun systemColor(context: Context, vararg names: String): Int? {
        for (name in names) {
            val id = context.resources.getIdentifier(name, "color", "android")
            if (id == 0) continue
            val color = runCatching { context.resources.getColor(id, context.theme) }.getOrNull()
            if (color != null) return color
        }
        return null
    }

    private fun themedColor(context: Context, attribute: Int): Int? {
        val value = TypedValue()
        if (!context.theme.resolveAttribute(attribute, value, true)) return null
        if (value.resourceId != 0) {
            runCatching { context.resources.getColor(value.resourceId, context.theme) }
                .getOrNull()?.let { return it }
        }
        if (value.type in TypedValue.TYPE_FIRST_COLOR_INT..TypedValue.TYPE_LAST_COLOR_INT) {
            return value.data
        }
        return null
    }

    fun accent(context: Context): Int =
        systemColor(context, "system_accent1_600", "system_accent2_600")
            ?: themedColor(context, android.R.attr.colorAccent)
            ?: Color.GRAY

    fun primary(context: Context): Int = accent(context)

    fun surface(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral1_900" else "system_neutral1_10")
            ?: if (isNight(context)) Color.rgb(18, 20, 24) else Color.rgb(250, 249, 255)

    fun surfaceContainer(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral1_800" else "system_neutral1_100")
            ?: if (isNight(context)) Color.rgb(39, 42, 48) else Color.rgb(241, 240, 247)

    fun surfaceContainerHigh(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral1_700" else "system_neutral1_200")
            ?: if (isNight(context)) Color.rgb(48, 51, 58) else Color.rgb(233, 231, 240)

    fun onSurface(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral1_50" else "system_neutral1_900")
            ?: if (isNight(context)) Color.WHITE else Color.rgb(28, 27, 32)

    fun onSurfaceVariant(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral2_200" else "system_neutral2_700")
            ?: if (isNight(context)) Color.rgb(202, 198, 208) else Color.rgb(73, 69, 79)

    fun outlineVariant(context: Context): Int =
        systemColor(context, if (isNight(context)) "system_neutral2_700" else "system_neutral2_200")
            ?: if (isNight(context)) Color.rgb(73, 69, 79) else Color.rgb(196, 192, 203)
}
