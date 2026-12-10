/*
 * Copyright (C) 2026 Lawnchair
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

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Direct Java port of Lawnchair's app.lawnchair.ui.dock.LiquidGlassDrawable.
 * Keeps the source dock's thin tinted glass, vertical sheen and specular edge.
 */
public final class LiquidGlassDrawable extends Drawable {

    private final int mFillColor;
    private final float mCornerRadius;
    private final float mBorderWidth;
    private final Paint mFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mSheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mRect = new RectF();

    public LiquidGlassDrawable(int fillColor, float cornerRadiusPx, float borderWidthPx) {
        mFillColor = fillColor;
        mCornerRadius = cornerRadiusPx;
        mBorderWidth = borderWidthPx;
        mBorderPaint.setStyle(Paint.Style.STROKE);
        mBorderPaint.setStrokeWidth(borderWidthPx);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        mRect.set(bounds);
        float top = bounds.top;
        float bottom = Math.max(bounds.bottom, top + 1f);
        float left = bounds.left;
        float right = Math.max(bounds.right, left + 1f);
        int baseAlpha = Color.alpha(mFillColor);

        mFillPaint.setShader(new LinearGradient(0f, top, 0f, bottom,
                withScaledAlpha(mFillColor, baseAlpha, 1f),
                withScaledAlpha(mFillColor, baseAlpha, 0.55f), Shader.TileMode.CLAMP));
        mSheenPaint.setShader(new LinearGradient(0f, top, 0f, bottom,
                Color.argb(56, 255, 255, 255),
                Color.argb(14, 255, 255, 255), Shader.TileMode.CLAMP));
        mBorderPaint.setShader(new LinearGradient(left, top, right, bottom,
                new int[] {
                        Color.argb(166, 255, 255, 255),
                        Color.argb(38, 255, 255, 255),
                        Color.argb(102, 255, 255, 255)
                },
                new float[] {0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(Canvas canvas) {
        if (mRect.isEmpty()) return;
        float radius = Math.min(mCornerRadius, mRect.height() / 2f);
        canvas.drawRoundRect(mRect, radius, radius, mFillPaint);
        canvas.drawRoundRect(mRect, radius, radius, mSheenPaint);
        float inset = mBorderWidth / 2f;
        mRect.inset(inset, inset);
        canvas.drawRoundRect(mRect, radius, radius, mBorderPaint);
        mRect.inset(-inset, -inset);
    }

    @Override
    public void setAlpha(int alpha) {
        mFillPaint.setAlpha(alpha);
        mSheenPaint.setAlpha(alpha);
        mBorderPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        mFillPaint.setColorFilter(colorFilter);
        mSheenPaint.setColorFilter(colorFilter);
        mBorderPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    private static int withScaledAlpha(int color, int baseAlpha, float scale) {
        return Color.argb(Math.max(0, Math.min(255, Math.round(baseAlpha * scale))),
                Color.red(color), Color.green(color), Color.blue(color));
    }
}
