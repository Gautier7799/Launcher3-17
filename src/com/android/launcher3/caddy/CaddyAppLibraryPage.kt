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
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.ColorDrawable
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.text.Editable
import android.text.TextWatcher
import android.view.GestureDetector
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.content.res.ColorStateList
import android.view.WindowManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.launcher3.AbstractFloatingView
import com.android.launcher3.allapps.AllAppsStore
import com.android.launcher3.BubbleTextView
import com.android.launcher3.Launcher
import com.android.launcher3.R
import com.android.launcher3.model.data.AppInfo
import com.android.launcher3.touch.ItemClickHandler
import org.json.JSONArray
import org.json.JSONObject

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
    private var previousSystemUiVisibility: Int? = null
    private var previousStatusBarColor: Int? = null
    private var previousNavigationBarColor: Int? = null
    private var previousStatusBarContrastEnforced: Boolean? = null
    private var previousNavigationBarContrastEnforced: Boolean? = null
    private var boundLauncher: Launcher? = null
    private val paletteAccent: Int get() = CaddyCardRenderer.resolveDynamicColor(context)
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
        val librarySurface = CaddyMaterialYou.surface(context)
        setBackgroundColor(librarySurface)
        root.setBackgroundColor(librarySurface)
        content.setBackgroundColor(librarySurface)
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            // Draw the library edge-to-edge, but keep interactive content clear of
            // status/navigation bars and display cutouts on every supported layout.
            val safeInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            content.setPadding(safeInsets.left, safeInsets.top, safeInsets.right, safeInsets.bottom)
            insets
        }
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

        panel.setBackgroundColor(librarySurface)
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

        val cardViews = mutableListOf<Pair<String, View>>()
        var activeQuery = ""
        content.addView(buildSearchHeader { query ->
            activeQuery = query.trim()
            cardViews.forEach { (searchableText, card) ->
                card.visibility = if (
                    activeQuery.isBlank() || searchableText.contains(activeQuery, ignoreCase = true)
                ) View.VISIBLE else View.GONE
            }
        })
        if (categories.isEmpty()) return

        val scroll = ScrollView(context)
        scroll.isFillViewport = true
        scroll.clipToPadding = false
        // Keep the final card fully reachable above the gesture-navigation area and
        // avoid clipping the first/last card shadows at the scroll viewport edges.
        scroll.setPadding(0, dp(6f), 0, dp(12f))
        val grid = GridLayout(context).apply {
            columnCount = 2
            useDefaultMargins = false
            setPadding(dp(16f), 0, dp(16f), 0)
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
            val searchableText = buildString {
                append(category.title)
                categoryApps.forEach { append(' ').append(it.title) }
            }
            val card = buildCategoryCard(category.title, categoryApps) {
                val matchingApps = if (activeQuery.isBlank()) categoryApps else {
                    categoryApps.filter { it.title.toString().contains(activeQuery, ignoreCase = true) }
                }
                boundLauncher?.let { launcher ->
                    CaddyCategoryPanel.show(
                        launcher,
                        category.title,
                        matchingApps.ifEmpty { categoryApps },
                    )
                }
            }
            cardViews.add(searchableText to card)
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

    private fun buildSearchHeader(onQueryChanged: (String) -> Unit): View {
        val header = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp(20f), dp(8f), dp(20f), dp(12f))
        }
        val search = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            background = roundedSurface(
                fill = CaddyMaterialYou.surfaceContainerHigh(context),
                stroke = CaddyMaterialYou.outlineVariant(context),
                radius = 24f,
            )
            setPadding(dp(14f), 0, dp(14f), 0)
            minimumHeight = dp(54f)
        }
        val magnifier = ImageView(context).apply {
            setImageResource(android.R.drawable.ic_menu_search)
            setColorFilter(CaddyMaterialYou.onSurfaceVariant(context))
            alpha = 0.82f
            contentDescription = null
        }
        search.addView(magnifier, LinearLayout.LayoutParams(dp(22f), dp(22f)))
        val label = EditText(context).apply {
            hint = "Search apps"
            gravity = Gravity.CENTER_VERTICAL
            setSingleLine(true)
            setTextColor(CaddyMaterialYou.onSurface(context))
            setHintTextColor(CaddyMaterialYou.onSurfaceVariant(context))
            textSize = 17f
            background = ColorDrawable(Color.TRANSPARENT)
            setPadding(dp(8f), 0, 0, 0)
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    onQueryChanged(s?.toString().orEmpty())
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        search.addView(label, LinearLayout.LayoutParams(0, dp(54f), 1f))
        val addCategory = TextView(context).apply {
            text = "+"
            setTextColor(CaddyMaterialYou.primary(context))
            textSize = 28f
            gravity = Gravity.CENTER
            contentDescription = "Add category"
            isClickable = true
            isFocusable = true
            setOnClickListener { showCategoryEditor(null, emptyList()) }
        }
        search.addView(addCategory, LinearLayout.LayoutParams(dp(44f), dp(54f)))
        header.addView(
            search,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(54f),
            ),
        )
        return header
    }

    private fun buildCategoryCard(
        title: String,
        apps: List<AppInfo>,
        onOpen: () -> Unit,
    ): View {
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
                Log.i(TAG, "Caddy category card clicked title=$title")
                onOpen()
            },
            cardLongClick = {
                showCategoryEditor(title, apps)
                true
            },
            iconBinder = { icon, _ ->
                // Preview icons are part of the category card: tapping any preview icon
                // must open the category grid, not launch the app directly. The full app
                // grid then provides normal launch and drag interactions.
                icon.setOnClickListener {
                    Log.i(TAG, "Caddy category icon clicked title=$title")
                    onOpen()
                }
                icon.setOnLongClickListener(CaddyCardIconLongClick.LISTENER)
            },
            columns = 2,
            maxIcons = 4,
            showTitle = true,
            titleAtBottom = true,
            surfaceColorOverride = CaddyMaterialYou.surfaceContainer(context),
            foregroundColorOverride = CaddyMaterialYou.onSurface(context),
        )
        return host
    }

    /**
     * Create or edit a persisted Caddy category. Unchecked apps are removed from that
     * category and return to automatic classification on the next bind.
     */
    private fun showCategoryEditor(categoryTitle: String?, selectedApps: List<AppInfo>) {
        val launcher = boundLauncher ?: return
        val allApps = launcher.appsView?.appsStore?.apps?.toList().orEmpty()
        if (allApps.isEmpty()) return

        val preferences = context.getSharedPreferences(
            CaddyHomeCardSource.CUSTOM_CATEGORIES_PREFS,
            Context.MODE_PRIVATE,
        )
        val stored = runCatching {
            JSONArray(preferences.getString(CaddyHomeCardSource.CUSTOM_CATEGORIES_KEY, "[]") ?: "[]")
        }.getOrElse { JSONArray() }
        val originalTitle = categoryTitle?.trim().orEmpty()
        var existingCategory = false
        for (i in 0 until stored.length()) {
            if (stored.optJSONObject(i)?.optString("title") == originalTitle && originalTitle.isNotEmpty()) {
                existingCategory = true
                break
            }
        }

        val accent = CaddyMaterialYou.primary(context)
        val surface = CaddyMaterialYou.surfaceContainerHigh(context)
        val fieldSurface = CaddyMaterialYou.surfaceContainer(context)
        val foreground = CaddyMaterialYou.onSurface(context)
        val muted = CaddyMaterialYou.onSurfaceVariant(context)
        val outline = CaddyMaterialYou.outlineVariant(context)
        val dialogContent = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp(20f), dp(18f), dp(20f), dp(12f))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(28f).toFloat()
                setColor(surface)
                setStroke(dp(1f), Color.argb(100, Color.red(accent), Color.green(accent), Color.blue(accent)))
            }
        }

        val heading = TextView(context).apply {
            text = if (existingCategory) "Edit category" else "Create category"
            setTextColor(foreground)
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(12f))
        }
        dialogContent.addView(heading)

        val name = EditText(context).apply {
            setSingleLine(true)
            hint = "Category name"
            setTextColor(foreground)
            setHintTextColor(muted)
            background = roundedSurface(
                fill = fieldSurface,
                stroke = outline,
                radius = 12f,
            )
            textSize = 16f
            setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
            setText(originalTitle)
        }
        dialogContent.addView(name, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(52f),
        ))

        val search = EditText(context).apply {
            setSingleLine(true)
            hint = "Search apps"
            setTextColor(foreground)
            setHintTextColor(muted)
            textSize = 15f
            background = roundedSurface(
                fill = fieldSurface,
                stroke = outline,
                radius = 12f,
            )
            setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
        }
        dialogContent.addView(search, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(48f),
        ).apply { topMargin = dp(12f) })

        val selectionCount = TextView(context).apply {
            setTextColor(accent)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(2f), dp(12f), 0, dp(8f))
        }
        dialogContent.addView(selectionCount)

        val list = LinearLayout(context).apply {
            orientation = VERTICAL
        }
        val scroll = ScrollView(context).apply {
            isFillViewport = false
            clipToPadding = false
            setPadding(0, 0, 0, dp(4f))
            addView(list, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ))
        }
        dialogContent.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(300f),
        ))

        val selectedKeys = linkedSetOf<String>()
        selectedApps.mapNotNullTo(selectedKeys) { CaddyHomeCardSource.appKeyOf(it) }
        val appRows = mutableListOf<Triple<String, String, View>>()

        fun updateSelectionCount() {
            selectionCount.text = "${selectedKeys.size} apps selected"
        }

        allApps.sortedBy { it.title.toString().lowercase() }.forEach { app ->
            val key = CaddyHomeCardSource.appKeyOf(app) ?: return@forEach
            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8f), dp(5f), dp(8f), dp(5f))
                isClickable = true
                isFocusable = true
                background = roundedSurface(
                    fill = Color.TRANSPARENT,
                    stroke = outline,
                    radius = 12f,
                )
            }
            val icon = ImageView(context).apply {
                setImageDrawable(app.newIcon(context))
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = null
            }
            row.addView(icon, LinearLayout.LayoutParams(dp(40f), dp(40f)))

            val label = TextView(context).apply {
                text = app.title
                setTextColor(foreground)
                textSize = 14f
                maxLines = 2
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12f), 0, dp(6f), 0)
            }
            row.addView(label, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

            val check = CheckBox(context).apply {
                buttonTintList = ColorStateList.valueOf(accent)
                isChecked = key in selectedKeys
                contentDescription = "Select ${app.title}"
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedKeys.add(key) else selectedKeys.remove(key)
                    updateSelectionCount()
                }
            }
            row.addView(check, LinearLayout.LayoutParams(dp(44f), dp(48f)))
            row.setOnClickListener { check.isChecked = !check.isChecked }
            list.addView(row, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(54f),
            ).apply { bottomMargin = dp(4f) })
            appRows.add(Triple(key, app.title.toString().lowercase(), row))
        }
        updateSelectionCount()

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()?.lowercase().orEmpty()
                appRows.forEach { (_, title, row) ->
                    row.visibility = if (query.isEmpty() || title.contains(query)) View.VISIBLE else View.GONE
                }
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        val dialog = AlertDialog.Builder(context)
            .setView(dialogContent)
            .setNegativeButton("Cancel", null)
            .setPositiveButton(if (existingCategory) "Save" else "Create", null)
            .apply {
                if (existingCategory) setNeutralButton("Delete", null)
            }
            .create()

        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(
                (resources.displayMetrics.widthPixels * 0.90f).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT,
            )
            dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            for (buttonId in intArrayOf(
                AlertDialog.BUTTON_POSITIVE,
                AlertDialog.BUTTON_NEGATIVE,
                AlertDialog.BUTTON_NEUTRAL,
            )) {
                dialog.getButton(buttonId)?.apply {
                    setTextColor(accent)
                    isAllCaps = false
                    textSize = 14f
                }
            }
        }
        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val title = name.text.toString().trim()
            if (title.isEmpty() || selectedKeys.isEmpty()) {
                Toast.makeText(context, "Enter a name and select at least one app", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val duplicate = (0 until stored.length()).any { index ->
                val storedTitle = stored.optJSONObject(index)?.optString("title").orEmpty()
                storedTitle.equals(title, ignoreCase = true) &&
                    !storedTitle.equals(originalTitle, ignoreCase = true)
            }
            if (duplicate) {
                name.error = "A category with this name already exists"
                return@setOnClickListener
            }

            val next = JSONArray()
            for (i in 0 until stored.length()) {
                val item = stored.optJSONObject(i) ?: continue
                if (!item.optString("title").equals(originalTitle, ignoreCase = true)) next.put(item)
            }
            val category = JSONObject().apply {
                put("title", title)
                put("apps", JSONArray().also { array -> selectedKeys.forEach { key -> array.put(key) } })
            }
            next.put(category)
            if (!preferences.edit().putString(CaddyHomeCardSource.CUSTOM_CATEGORIES_KEY, next.toString()).commit()) {
                Toast.makeText(context, "Could not save category", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            dialog.dismiss()
            bind(launcher)
        }

        if (existingCategory) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                val next = JSONArray()
                for (i in 0 until stored.length()) {
                    val item = stored.optJSONObject(i) ?: continue
                    if (!item.optString("title").equals(originalTitle, ignoreCase = true)) next.put(item)
                }
                preferences.edit().putString(CaddyHomeCardSource.CUSTOM_CATEGORIES_KEY, next.toString()).commit()
                dialog.dismiss()
                bind(launcher)
            }
        }
    }

    private fun blendColor(base: Int, accent: Int, amount: Float): Int = Color.rgb(
        (Color.red(base) * (1f - amount) + Color.red(accent) * amount).toInt(),
        (Color.green(base) * (1f - amount) + Color.green(accent) * amount).toInt(),
        (Color.blue(base) * (1f - amount) + Color.blue(accent) * amount).toInt(),
    )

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
            launcher.window?.let { window ->
                previousSystemUiVisibility?.let { window.decorView.systemUiVisibility = it }
                previousStatusBarColor?.let { window.statusBarColor = it }
                previousNavigationBarColor?.let { window.navigationBarColor = it }
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    previousStatusBarContrastEnforced?.let { window.isStatusBarContrastEnforced = it }
                    previousNavigationBarContrastEnforced?.let { window.isNavigationBarContrastEnforced = it }
                }
            }
        }
        previousHotseatVisibility = null
        previousSystemUiVisibility = null
        previousStatusBarColor = null
        previousNavigationBarColor = null
        previousStatusBarContrastEnforced = null
        previousNavigationBarContrastEnforced = null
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

            // Extend this floating library behind the system bars only while it is open.
            // Save and restore the launcher's exact window state so the home screen,
            // dock and other launcher surfaces are not affected.
            launcher.window?.let { window ->
                page.previousSystemUiVisibility = window.decorView.systemUiVisibility
                page.previousStatusBarColor = window.statusBarColor
                page.previousNavigationBarColor = window.navigationBarColor
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    page.previousStatusBarContrastEnforced = window.isStatusBarContrastEnforced
                    page.previousNavigationBarContrastEnforced = window.isNavigationBarContrastEnforced
                }
                window.decorView.systemUiVisibility = page.previousSystemUiVisibility!! or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                window.statusBarColor = Color.TRANSPARENT
                window.navigationBarColor = Color.TRANSPARENT
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    window.isStatusBarContrastEnforced = false
                    window.isNavigationBarContrastEnforced = false
                }
            }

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
            ViewCompat.requestApplyInsets(page.root)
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
