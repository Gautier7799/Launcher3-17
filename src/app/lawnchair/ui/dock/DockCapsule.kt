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
package app.lawnchair.ui.dock

import android.graphics.Color
import android.graphics.drawable.InsetDrawable
import com.android.launcher3.Hotseat
import com.android.launcher3.LauncherPrefs
import kotlin.math.roundToInt

/**
 * Draws the iOS-style dock capsule behind a [Hotseat]'s icon row.
 *
 * This is the Lawnchair capsule moved onto Launcher3-17's Hotseat: the icon row is the
 * [Hotseat.getShortcutsAndWidgets] container, and the capsule is the Hotseat background so the
 * 12dp icon padding and the 2dp capsule margin stay independent.
 */
class DockCapsule private constructor(private val host: Hotseat) {

    private val context = host.context
    private val density = context.resources.displayMetrics.density
    private val updateBounds = Runnable { updateBounds() }

    private fun dp(value: Int) = (value * density).roundToInt()

    /** Re-reads settings and redraws the capsule; call after a preference change. */
    fun update() = updateBounds()

    private fun updateBounds() {
        val width = host.width
        val height = host.height
        if (width <= 0 || height <= 0) return

        val prefs = LauncherPrefs.get(context)
        android.util.Log.d("DockCapsule", "bounds w=$width h=$height enabled=${prefs.get(LauncherPrefs.IOS_DOCK)} opacity=${prefs.get(LauncherPrefs.IOS_DOCK_OPACITY)}")
        if (!prefs.get(LauncherPrefs.IOS_DOCK)) {
            host.background = null
            return
        }

        val opacity = prefs.get(LauncherPrefs.IOS_DOCK_OPACITY).coerceIn(0, 100)
        val alpha = ((opacity * 255) / 100).coerceIn(0, 255)
        val panelHeight = DockCapsuleGeometry.panelHeightPx(height, density)
        val sideMargin = DockCapsuleGeometry.sideMarginPx(density)
        val bottomMargin = DockCapsuleGeometry.bottomMarginPx(density)
        val top = (height - panelHeight - bottomMargin).coerceAtLeast(0)
        val bottom = (height - top - panelHeight).coerceAtLeast(0)
        val cornerRadius = DockCapsuleGeometry.preferredCornerRadiusPx(
            panelHeight,
            density,
            null,
        )

        // Ultra-thin Liquid Glass: the wallpaper remains visible through the 14% tint.
        val panel = LiquidGlassDrawable(
            fillColor = Color.argb(alpha, 255, 255, 255),
            cornerRadiusPx = cornerRadius,
            borderWidthPx = dp(DockCapsuleGeometry.GLASS_BORDER_WIDTH_DP).coerceAtLeast(1)
                .toFloat(),
        )
        host.background = InsetDrawable(
            panel,
            sideMargin,
            top,
            sideMargin,
            bottom,
        )
        android.util.Log.d("DockCapsule", "panel h=$panelHeight top=$top bottom=$bottom padBottom=${host.paddingBottom} bg=$host.background bounds=${host.background?.bounds}")
        // The icon row must stay transparent so the capsule behind it is visible.
        host.shortcutsAndWidgets?.background = null
        host.isClickable = false
        host.isFocusable = false
        host.invalidate()
    }

    private fun attach() {
        host.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> updateBounds.run() }
        host.post(updateBounds)
    }

    companion object {
        /** Applies the standard iPhone dock capsule and returns its controller. */
        @JvmStatic
        fun apply(host: Hotseat): DockCapsule {
            val capsule = DockCapsule(host)
            capsule.attach()
            return capsule
        }
    }
}
