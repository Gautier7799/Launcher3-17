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
package com.android.launcher3.graphics;

import android.graphics.Rect;

/**
 * Geometry for the iOS-style dock capsule, ported from Lawnchair's
 * {@code app.lawnchair.ui.dock.DockCapsuleGeometry}.
 *
 * <p>The capsule is a rounded rectangle with straight sides: the corner radius is a fixed dp
 * value clamped below 45% of the panel height, so it never grows into a pill on a short
 * container. The icon row keeps its own 12dp inner padding; the 2dp side margin belongs to the
 * capsule only.</p>
 */
public final class DockCapsuleGeometry {

    /** Side margin from the screen edge to the panel, in dp. */
    public static final int SIDE_MARGIN_DP = 2;

    /** Preferred panel height, in dp. */
    public static final int HEIGHT_DP = 90;

    /** Extra height added to the dock bar so the panel is taller than the icon row, in dp. */
    public static final int EXTRA_HEIGHT_DP = 44;

    /** Padding between the panel edge and the icon row, in dp. */
    public static final int INNER_PADDING_DP = 12;

    /** Corner radius in dp (iOS-style continuous corners, not a full pill). */
    public static final int CORNER_RADIUS_DP = 32;

    /** Gap between the dock panel and the bottom navigation bar, in dp. */
    public static final int BOTTOM_MARGIN_DP = 12;

    /** Width of the specular edge highlight, in dp. */
    public static final int GLASS_BORDER_WIDTH_DP = 1;

    /** Opacity of the ultra-thin glass tint, as a percentage. */
    public static final int GLASS_TINT_PERCENT = 14;

    /** Upper bound on the corner radius as a fraction of the height. */
    private static final float MAX_CORNER_RADIUS_RATIO = 0.45f;

    private DockCapsuleGeometry() {
    }

    public static int preferredHeightPx(float density) {
        return Math.round(HEIGHT_DP * density);
    }

    /** Returns the panel height, capped to the available container height. */
    public static int panelHeightPx(int containerHeightPx, float density) {
        return Math.min(containerHeightPx, preferredHeightPx(density));
    }

    public static float cornerRadiusPx(int panelHeightPx, float density) {
        return Math.min(CORNER_RADIUS_DP * density, panelHeightPx * MAX_CORNER_RADIUS_RATIO);
    }

    /**
     * Returns the dock panel radius. A user radius overrides the iOS default; a null or negative
     * value keeps the approved 32dp look. The result is always clamped below 45% of the height.
     */
    public static float preferredCornerRadiusPx(
            int panelHeightPx, float density, Float userRadiusDp) {
        float radiusDp = userRadiusDp != null && userRadiusDp >= 0f
                ? userRadiusDp
                : CORNER_RADIUS_DP;
        return Math.min(radiusDp * density, panelHeightPx * MAX_CORNER_RADIUS_RATIO);
    }

    public static int sideMarginPx(float density) {
        return Math.round(SIDE_MARGIN_DP * density);
    }

    public static int innerPaddingPx(float density) {
        return Math.round(INNER_PADDING_DP * density);
    }

    /** Total horizontal inset applied to the icon container on each side. */
    public static int containerPaddingPx(float density) {
        return sideMarginPx(density) + innerPaddingPx(density);
    }

    public static int bottomMarginPx(float density) {
        return Math.round(BOTTOM_MARGIN_DP * density);
    }

    /** Vertical inset that centers a 90dp panel inside the available hotseat height. */
    public static Rect panelVerticalInsets(int containerHeightPx, float density) {
        int panelHeight = panelHeightPx(containerHeightPx, density);
        int bottom = bottomMarginPx(density);
        int top = Math.max(0, containerHeightPx - panelHeight - bottom);
        return new Rect(0, top, 0, bottom);
    }
}
