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

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Draws a translucent, rounded "liquid glass" surface over a blurred backdrop.
 *
 * <p>The backdrop is a blurred screenshot of the launcher behind the dock, so the glass picks up
 * the wallpaper colours instead of using a flat semi-transparent fill.</p>
 */
public class LiquidGlassDockDrawable extends Drawable {

    private final Paint mBackdropPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint mTintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mPath = new Path();
    private final RectF mRect = new RectF();
    private final Outline mOutline = new Outline();
    private float mCornerRadius;
    private final float mStrokeWidth;
    private final float mDensity;
    private boolean mDark;

    private Bitmap mBackdrop;
    private int mAlpha = 255;

    public LiquidGlassDockDrawable(float density, float strokeWidth, boolean dark) {
        mDensity = density;
        mCornerRadius = DockCapsuleGeometry.cornerRadiusPx(
                DockCapsuleGeometry.preferredHeightPx(density), density);
        mStrokeWidth = strokeWidth;
        mDark = dark;
        mStrokePaint.setStyle(Paint.Style.STROKE);
    }

    @Override
    public void onBoundsChange(Rect bounds) {
        mCornerRadius = DockCapsuleGeometry.cornerRadiusPx(bounds.height(), mDensity);
    }

    /** Sets the pre-blurred backdrop that is painted under the glass. */
    public void setBackdrop(Bitmap backdrop) {
        mBackdrop = backdrop;
        mDark = isDark(backdrop);
        invalidateSelf();
    }

    private static boolean isDark(Bitmap bitmap) {
        if (bitmap == null) {
            return false;
        }
        long luminance = 0;
        int samples = 0;
        int stepX = Math.max(1, bitmap.getWidth() / 8);
        int stepY = Math.max(1, bitmap.getHeight() / 8);
        for (int x = 0; x < bitmap.getWidth(); x += stepX) {
            for (int y = 0; y < bitmap.getHeight(); y += stepY) {
                int color = bitmap.getPixel(x, y);
                luminance += (299L * Color.red(color) + 587L * Color.green(color)
                        + 114L * Color.blue(color)) / 1000L;
                samples++;
            }
        }
        return samples > 0 && luminance / samples < 128;
    }

    public boolean hasBackdrop() {
        return mBackdrop != null;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        mRect.set(bounds);
        mPath.reset();
        mPath.addRoundRect(mRect, mCornerRadius, mCornerRadius, Path.Direction.CW);

        int save = canvas.save();
        canvas.clipPath(mPath);
        if (mBackdrop != null) {
            mBackdropPaint.setAlpha(mAlpha);
            canvas.drawBitmap(mBackdrop, null, mRect, mBackdropPaint);
        } else {
            mBackdropPaint.setShader(new LinearGradient(mRect.left, mRect.top,
                    mRect.left, mRect.bottom,
                    scaled(mDark ? 0xCC1C1C1E : 0xCCF2F2F7),
                    scaled(mDark ? 0x991C1C1E : 0x99F2F2F7),
                    Shader.TileMode.CLAMP));
            canvas.drawRect(mRect, mBackdropPaint);
            mBackdropPaint.setShader(null);
        }

        // 14% tint, matching Lawnchair's ultra-thin glass surface. The backdrop supplies the hue.
        int tintAlpha = Math.round(255f * DockCapsuleGeometry.GLASS_TINT_PERCENT / 100f);
        mTintPaint.setColor(Color.argb(tintAlpha, 255, 255, 255));
        mTintPaint.setAlpha((tintAlpha * mAlpha) / 255);
        canvas.drawRect(mRect, mTintPaint);

        mHighlightPaint.setShader(new LinearGradient(mRect.left, mRect.top,
                mRect.left, mRect.bottom,
                new int[] {
                        scaled(0x99FFFFFF), scaled(0x26FFFFFF), scaled(0x00FFFFFF)
                },
                new float[] {0f, 0.35f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(mRect, mHighlightPaint);
        canvas.restoreToCount(save);

        mStrokePaint.setStrokeWidth(mStrokeWidth);
        mStrokePaint.setShader(new LinearGradient(mRect.left, mRect.top,
                mRect.left, mRect.bottom,
                new int[] {scaled(0xCCFFFFFF), scaled(0x33FFFFFF), scaled(0x0DFFFFFF)},
                new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawPath(mPath, mStrokePaint);
        mStrokePaint.setShader(null);
    }

    private int scaled(int color) {
        int alpha = (Color.alpha(color) * mAlpha) / 255;
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    @Override
    public void setAlpha(int alpha) {
        if (mAlpha != alpha) {
            mAlpha = alpha;
            invalidateSelf();
        }
    }

    @Override
    public int getAlpha() {
        return mAlpha;
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        // The glass colours are fixed; the launcher does not tint this drawable.
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public void getOutline(Outline outline) {
        Rect bounds = getBounds();
        if (!bounds.isEmpty()) {
            mRect.set(bounds);
            mOutline.setRoundRect(bounds, mCornerRadius);
            mOutline.setAlpha(mAlpha / 255f);
            outline.set(mOutline);
        }
    }
}
