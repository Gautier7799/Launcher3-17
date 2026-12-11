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

package com.android.launcher3.caddy

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.view.GestureDetector
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.android.launcher3.AbstractFloatingView
import com.android.launcher3.allapps.AllAppsStore
import com.android.launcher3.BubbleTextView
import com.android.launcher3.Launcher
import com.android.launcher3.R
import com.android.launcher3.model.data.AppInfo
import com.android.launcher3.touch.ItemClickHandler

/**
 * Full-screen iOS-inspired App Library.
 *
 * Uses the launcher's original app icon views and the same Caddy categories,
 * presented as a two-column grid of translucent glass-style category cards.
 */
class CaddyAppLibraryPage @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AbstractFloatingView(context, attrs, defStyleAttr) {

    private val content = LinearLayout(context)
    private val root = FrameLayout(context)
    private val panel = FrameLayout(context)
    private val scrim = View(context)
    private var panelWidth = 0
    private var previousHotseatVisibility: Int? = null
    private var boundLauncher: Launcher? = null
    private val appsUpdatedListener = AllAppsStore.OnUpdateListener {
        boundLauncher?.let { if (mIsOpen) bind(it) }
    }
    private val scrimGestureDetector by lazy {
        GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                (context as? Launcher)?.let { close(it) }
                return true
            }
        })
    }

    init {
        content.orientation = VERTICAL
        setBackgroundColor(Color.rgb(16, 22, 26))
        elevation = dp(40f).toFloat()
        isClickable = true
        isFocusable = true
        addView(root, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        scrim.setBackgroundColor(Color.argb(120, 0, 0, 0))
        scrim.setOnTouchListener { _, event ->
            scrimGestureDetector.onTouchEvent(event)
            true
        }
        root.addView(scrim, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))

        panel.setBackgroundColor(Color.rgb(16, 22, 26))
        panel.clipToOutline = true
        panel.elevation = dp(2f).toFloat()
        panel.isClickable = true
        panelWidth = resources.displayMetrics.widthPixels
        root.addView(panel, FrameLayout.LayoutParams(
            panelWidth,
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.END,
        ))
        panel.addView(content, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))
    }

    fun bind(launcher: Launcher) {
        if (boundLauncher !== launcher) {
            boundLauncher?.appsView?.appsStore?.removeUpdateListener(appsUpdatedListener)
            boundLauncher = launcher
            launcher.appsView?.appsStore?.addUpdateListener(appsUpdatedListener)
        }
        content.removeAllViews()
        val apps = launcher.appsView?.appsStore?.apps?.toList().orEmpty()
        val categories = CaddyHomeCardSource.build(context, apps)
        Log.i(TAG, "CaddyAppLibrary categories=${categories.size} apps=${apps.size}")

        content.addView(buildSearchHeader())
        if (categories.isEmpty()) return

        val scroll = ScrollView(context)
        scroll.isFillViewport = true
        scroll.clipToPadding = false
        val grid = GridLayout(context).apply {
            columnCount = 2
            useDefaultMargins = false
            setPadding(dp(16f), dp(8f), dp(16f), dp(28f))
        }
        scroll.addView(grid, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))
        content.addView(
            scroll,
            LayoutParams(LayoutParams.MATCH_PARENT, 0).apply { weight = 1f },
        )

        val resolveApp = appResolver(apps)
        categories.forEachIndexed { index, category ->
            val categoryApps = category.appKeys.mapNotNull(resolveApp)
            if (categoryApps.isEmpty()) return@forEachIndexed
            val card = buildCategoryCard(category.title, categoryApps)
            val params = GridLayout.LayoutParams(
                GridLayout.spec(index / 2),
                GridLayout.spec(index % 2, 1f),
            ).apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                setMargins(dp(5f), dp(5f), dp(5f), dp(10f))
            }
            grid.addView(card, params)
        }
    }

    /** Marks the page open. Split out so the companion can set the protected flag. */
    fun markOpen() {
        mIsOpen = true
    }

    private fun buildSearchHeader(): View {
        val header = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp(20f), dp(18f), dp(20f), dp(12f))
        }
        val search = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            background = roundedSurface(
                fill = Color.argb(48, 255, 255, 255),
                stroke = Color.argb(42, 255, 255, 255),
                radius = 20f,
            )
            setPadding(dp(14f), 0, dp(14f), 0)
            minimumHeight = dp(54f)
        }
        val magnifier = ImageView(context).apply {
            setImageResource(android.R.drawable.ic_menu_search)
            setColorFilter(Color.WHITE)
            alpha = 0.82f
            contentDescription = null
        }
        search.addView(magnifier, LinearLayout.LayoutParams(dp(22f), dp(22f)))
        val label = TextView(context).apply {
            text = context.getString(R.string.caddy_app_library_title)
            setTextColor(Color.WHITE)
            alpha = 0.88f
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            setPadding(dp(8f), 0, 0, 0)
        }
        search.addView(label)
        header.addView(
            search,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(54f),
            ),
        )
        return header
    }

    private fun buildCategoryCard(title: String, apps: List<AppInfo>): View {
        // Keep each preview in a measured card host. The Lawnchair renderer owns the
        // icon grid and scales the real BubbleTextView drawable to its measured cell.
        val host = FrameLayout(context).apply {
            minimumHeight = dp(184f)
            clipChildren = false
            clipToPadding = false
            contentDescription = title
        }
        CaddyCardRenderer.renderCategoryCard(
            host = host,
            title = title,
            apps = apps,
            cardClick = {
                boundLauncher?.let { CaddyCategoryPanel.show(it, title, apps) }
            },
            iconBinder = { icon, _ ->
                icon.setOnClickListener(ItemClickHandler.INSTANCE)
                icon.setOnLongClickListener(CaddyCardIconLongClick.LISTENER)
            },
            columns = 2,
            maxIcons = 4,
            showTitle = true,
            titleAtBottom = true,
            surfaceColorOverride = Color.rgb(54, 60, 64),
            foregroundColorOverride = Color.WHITE,
        )
        return host
    }

    private fun roundedSurface(fill: Int, stroke: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radius).toFloat()
            setColor(fill)
            setStroke(dp(1f), stroke)
        }

    private fun appResolver(apps: List<AppInfo>): (String) -> AppInfo? {
        val byKey = apps.associateBy { CaddyHomeCardSource.appKeyOf(it) }
        return { key -> byKey[key] }
    }

    override fun handleClose(animate: Boolean) {
        Log.i(TAG, "CaddyAppLibrary closing")
        boundLauncher?.appsView?.appsStore?.removeUpdateListener(appsUpdatedListener)
        boundLauncher?.let { launcher ->
            previousHotseatVisibility?.let { launcher.getHotseat().visibility = it }
        }
        previousHotseatVisibility = null
        boundLauncher = null
        val duration = if (animate) CLOSE_DURATION_MS else 0L
        panel.animate().cancel()
        scrim.animate().cancel()
        panel.animate().translationX(panelWidth.toFloat()).setDuration(duration)
            .withEndAction { (parent as? ViewGroup)?.removeView(this) }
            .start()
        scrim.animate().alpha(0f).setDuration(duration).start()
    }

    override fun onControllerInterceptTouchEvent(ev: MotionEvent): Boolean = false

    override fun isOfType(type: Int): Boolean = type and AbstractFloatingView.TYPE_APP_LIBRARY != 0

    private fun dp(value: Float): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val TAG = "CaddyAppLibrary"
        private const val FEATURED_APP_COUNT = 4
        private const val CLOSE_DURATION_MS = 150L
        private const val OPEN_DURATION_MS = 180L

        /** Shows the App Library, reusing the open page when one already exists. */
        @JvmStatic
        fun show(launcher: Launcher) {
            val existing = AbstractFloatingView.getOpenView<CaddyAppLibraryPage>(
                launcher,
                AbstractFloatingView.TYPE_APP_LIBRARY,
            )
            if (existing != null) {
                existing.bind(launcher)
                return
            }
            AbstractFloatingView.closeAllOpenViewsExcept(
                launcher,
                true,
                AbstractFloatingView.TYPE_APP_LIBRARY,
            )
            val page = CaddyAppLibraryPage(launcher)
            page.previousHotseatVisibility = launcher.getHotseat().visibility
            launcher.getHotseat().visibility = View.INVISIBLE
            page.bind(launcher)
            page.panel.translationX = 0f
            page.scrim.alpha = 1f
            page.markOpen()
            launcher.dragLayer.addView(
                page,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                ),
            )
            Log.i(TAG, "CaddyAppLibrary shown width=${page.panelWidth} "
                    + "attached=${page.isAttachedToWindow}")
        }

        /** Closes the App Library if it is open. */
        @JvmStatic
        fun close(launcher: Launcher) {
            AbstractFloatingView.closeOpenContainer(launcher, AbstractFloatingView.TYPE_APP_LIBRARY)
        }
    }
}
