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
import android.content.res.ColorStateList
import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.view.inputmethod.InputMethodManager
import android.view.GestureDetector
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.EditorInfo
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.android.launcher3.AbstractFloatingView
import com.android.launcher3.InsettableFrameLayout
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
    private var searchQuery = ""
    private var grid: GridLayout? = null
    private var appScroll: ScrollView? = null
    private var systemBarScrim: View? = null
    private var sectionTitle: TextView? = null
    private val searchField: EditText = EditText(context).apply {
        setSingleLine(true)
        isCursorVisible = false
        hint = context.getString(R.string.caddy_app_library_search_hint)
        setTextColor(libraryText)
        setHintTextColor(Color.argb(110, Color.red(libraryText), Color.green(libraryText), Color.blue(libraryText)))
        background = null
        setPadding(0, 0, 0, 0)
        imeOptions = EditorInfo.IME_ACTION_SEARCH
        setOnFocusChangeListener { _, hasFocus -> isCursorVisible = hasFocus }
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString().orEmpty()
                clearSearch.visibility = if (s.isNullOrBlank()) View.GONE else View.VISIBLE
                boundLauncher?.let { renderGrid(it) }
            }
        })
        setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                    ?.hideSoftInputFromWindow(windowToken, 0)
                true
            } else {
                false
            }
        }
    }
    private val clearSearch: TextView = TextView(context).apply {
        text = "\u00d7"
        setTextColor(Color.argb(160, Color.red(libraryText), Color.green(libraryText), Color.blue(libraryText)))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
        gravity = Gravity.CENTER
        contentDescription = context.getString(R.string.caddy_app_library_clear_search)
        isClickable = true
        isFocusable = true
        visibility = View.GONE
        setOnClickListener { searchField.setText("") }
    }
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
        setBackgroundColor(Color.TRANSPARENT)
        elevation = dp(40f).toFloat()
        isClickable = true
        isFocusable = true
        addView(root, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        scrim.setBackgroundColor(Color.TRANSPARENT)
        scrim.setOnTouchListener { _, event ->
            scrimGestureDetector.onTouchEvent(event)
            true
        }
        root.addView(scrim, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))

        panel.background = sheetBackground()
        panel.clipToOutline = true
        panel.elevation = dp(2f).toFloat()
        panel.isClickable = true
        panel.isFocusable = true
        panel.isFocusableInTouchMode = true
        panelWidth = resources.displayMetrics.widthPixels
        root.addView(panel, FrameLayout.LayoutParams(
            panelWidth,
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.BOTTOM,
        ).apply { topMargin = dp(24f) })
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
        content.addView(buildSearchHeader())
        sectionTitle = buildSectionTitle().also { content.addView(it) }

        val scroll = ScrollView(context)
        scroll.isFillViewport = true
        scroll.clipToPadding = false
        scroll.isVerticalScrollBarEnabled = false
        scroll.setPadding(0, 0, 0, dp(12f))
        appScroll = scroll
        val nextGrid = GridLayout(context).apply {
            columnCount = 2
            useDefaultMargins = false
            setPadding(dp(16f), 0, dp(16f), 0)
        }
        grid = nextGrid
        scroll.addView(nextGrid, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))
        content.addView(
            scroll,
            LayoutParams(LayoutParams.MATCH_PARENT, 0).apply { weight = 1f },
        )
        renderGrid(launcher)
        scroll.post { scroll.scrollTo(0, 0) }
        searchField.clearFocus()
        panel.requestFocus()
    }

    private fun renderGrid(launcher: Launcher) {
        val target = grid ?: return
        appScroll?.scrollTo(0, 0)
        target.removeAllViews()
        val apps = launcher.appsView?.appsStore?.apps?.toList().orEmpty()
        val filtered = if (searchQuery.isBlank()) {
            apps
        } else {
            apps.filter { it.title.toString().contains(searchQuery, ignoreCase = true) }
        }
        if (searchQuery.isNotBlank()) {
            target.columnCount = searchColumns()
            sectionTitle?.text = context.getString(R.string.caddy_app_library_results) +
                "  ·  " + filtered.size
            renderSearchResults(target, launcher, filtered)
            return
        }

        val columns = categoryColumns()
        target.columnCount = columns
        val categories = CaddyHomeCardSource.build(context, filtered)
        sectionTitle?.text = context.getString(R.string.caddy_app_library_categories) +
            "  ·  " + categories.size
        Log.i(TAG, "CaddyAppLibrary categories=${categories.size} apps=${filtered.size}")

        if (categories.isEmpty()) {
            val empty = TextView(context).apply {
                text = context.getString(R.string.caddy_app_library_empty)
                setTextColor(Color.argb(170, Color.red(libraryText), Color.green(libraryText), Color.blue(libraryText)))
                gravity = Gravity.CENTER
                setPadding(0, dp(48f), 0, 0)
            }
            target.addView(empty, GridLayout.LayoutParams(
                GridLayout.spec(0),
                GridLayout.spec(0, columns.toFloat()),
            ).apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
            })
            return
        }

        val resolveApp = appResolver(filtered)
        categories.forEachIndexed { index, category ->
            val categoryApps = category.appKeys.mapNotNull(resolveApp)
            if (categoryApps.isEmpty()) return@forEachIndexed
            val card = buildCategoryCard(category.title, categoryApps)
            val params = GridLayout.LayoutParams(
                GridLayout.spec(index / columns),
                GridLayout.spec(index % columns, 1f),
            ).apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                setMargins(dp(5f), dp(5f), dp(5f), dp(10f))
            }
            target.addView(card, params)
        }
    }

    /** Marks the page open. Split out so the companion can set the protected flag. */
    fun markOpen() {
        mIsOpen = true
    }

    private fun buildSearchHeader(): View {
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), 0, dp(20f), 0)
        }
        val handleRow = FrameLayout(context)
        val handle = View(context).apply {
            background = roundedSurface(
                Color.argb(170, Color.red(libraryText), Color.green(libraryText), Color.blue(libraryText)),
                Color.TRANSPARENT,
                2f,
            )
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        handleRow.addView(handle, FrameLayout.LayoutParams(
            dp(40f),
            dp(4f),
            Gravity.CENTER,
        ).apply { topMargin = dp(10f) })
        header.addView(handleRow, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(24f),
        ))

        val title = TextView(context).apply {
            text = context.getString(R.string.caddy_app_library_title)
            setTextColor(libraryText)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setPadding(0, dp(2f), 0, 0)
        }
        header.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))

        val search = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedSurface(
                fill = libraryCard,
                stroke = Color.TRANSPARENT,
                radius = 28f,
            )
            setPadding(dp(16f), 0, dp(10f), 0)
            minimumHeight = dp(56f)
        }
        val magnifier = ImageView(context).apply {
            setImageResource(android.R.drawable.ic_menu_search)
            setColorFilter(libraryText)
            contentDescription = null
        }
        search.addView(magnifier, LinearLayout.LayoutParams(dp(24f), dp(24f)))
        searchField.setText(searchQuery)
        searchField.setSelection(searchField.text.length)
        (searchField.parent as? ViewGroup)?.removeView(searchField)
        search.addView(searchField, LinearLayout.LayoutParams(0, dp(56f), 1f).apply {
            marginStart = dp(10f)
        })
        (clearSearch.parent as? ViewGroup)?.removeView(clearSearch)
        clearSearch.visibility = if (searchQuery.isBlank()) View.GONE else View.VISIBLE
        search.addView(clearSearch, LinearLayout.LayoutParams(dp(36f), dp(56f)))
        val addCategory = TextView(context).apply {
            text = "+"
            setTextColor(CaddyMaterialYou.accent(context))
            textSize = 28f
            gravity = Gravity.CENTER
            contentDescription = "Add category"
            isClickable = true
            isFocusable = true
            setOnClickListener { showCategoryEditor(null, emptyList()) }
        }
        search.addView(addCategory, LinearLayout.LayoutParams(dp(44f), dp(56f)))
        header.addView(search, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(56f),
        ).apply { topMargin = dp(8f) })
        return header
    }

    private fun categoryColumns(): Int =
        if (resources.configuration.screenWidthDp >= 600) 3 else 2

    private fun searchColumns(): Int =
        if (resources.configuration.screenWidthDp >= 600) 6 else SEARCH_COLUMNS

    private fun renderSearchResults(target: GridLayout, launcher: Launcher, apps: List<AppInfo>) {
        if (apps.isEmpty()) {
            val empty = TextView(context).apply {
                text = context.getString(R.string.caddy_app_library_empty)
                setTextColor(Color.argb(170, Color.red(libraryText), Color.green(libraryText), Color.blue(libraryText)))
                gravity = Gravity.CENTER
                setPadding(0, dp(48f), 0, 0)
            }
            target.addView(empty, GridLayout.LayoutParams(
                GridLayout.spec(0),
                GridLayout.spec(0, searchColumns().toFloat()),
            ).apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
            })
            return
        }
        apps.forEachIndexed { index, app ->
            val cell = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                isClickable = true
                isFocusable = true
                contentDescription = app.title
                setPadding(dp(4f), dp(10f), dp(4f), dp(12f))
            }
            val icon = ImageView(context).apply {
                setImageDrawable(safeIcon(app))
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                contentDescription = null
            }
            cell.addView(icon, LinearLayout.LayoutParams(dp(54f), dp(54f)))
            val label = TextView(context).apply {
                text = app.title
                setTextColor(libraryText)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                gravity = Gravity.CENTER
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(0, dp(6f), 0, 0)
            }
            cell.addView(label, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ))
            cell.setOnClickListener {
                app.intent?.let { intent -> launcher.startActivitySafely(cell, intent, app) }
            }
            val searchCols = searchColumns()
            target.addView(cell, GridLayout.LayoutParams(
                GridLayout.spec(index / searchCols),
                GridLayout.spec(index % searchCols, 1f),
            ).apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
            })
        }
    }

    private fun buildSectionTitle(): TextView = TextView(context).apply {
        text = context.getString(R.string.caddy_app_library_categories)
        setTextColor(Color.argb(190, Color.red(libraryText), Color.green(libraryText), Color.blue(libraryText)))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        gravity = Gravity.START
        setPadding(dp(22f), dp(18f), dp(22f), dp(8f))
    }

    private fun safeIcon(app: AppInfo): android.graphics.drawable.Drawable? =
        runCatching { app.newIcon(context) }
            .getOrElse { context.getDrawable(android.R.drawable.sym_def_app_icon) }

    private fun sheetBackground(): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        val radius = dp(30f).toFloat()
        cornerRadii = floatArrayOf(radius, radius, radius, radius, 0f, 0f, 0f, 0f)
        setColor(librarySurface)
    }

    private fun buildCategoryCard(title: String, apps: List<AppInfo>): View {
        // Keep each preview in a measured card host. The Lawnchair renderer owns the
        // icon grid and scales the real BubbleTextView drawable to its measured cell.
        val host = FrameLayout(context).apply {
            clipChildren = false
            clipToPadding = false
            contentDescription = title
        }
        val previewColumns = if (apps.size == 1) 1 else 2
        val previewRows = (minOf(apps.size, 4) + previewColumns - 1) / previewColumns
        CaddyCardRenderer.renderCategoryCard(
            host = host,
            title = title,
            apps = apps,
            cardClick = {
                Log.i(TAG, "Caddy category card clicked title=$title")
                boundLauncher?.let { CaddyCategoryPanel.show(it, title, apps) }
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
                    boundLauncher?.let { launcher ->
                        CaddyCategoryPanel.show(launcher, title, apps)
                    }
                }
                icon.setOnLongClickListener(CaddyCardIconLongClick.LISTENER)
            },
            columns = previewColumns,
            maxIcons = 4,
            showTitle = true,
            titleAtBottom = false,
            surfaceColorOverride = libraryCard,
            foregroundColorOverride = libraryText,
            outlineColorOverride = libraryOutline,
            iconCircleColor = null,
            titleTextSizeSp = 17f,
            cornerRadiusDp = 24f,
            gridHeightDp = previewRows * 70f + 4f,
            iconSizeDp = 60f,
            cellSizeDp = 70f,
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
            if (stored.optJSONObject(i)?.optString("title") == originalTitle &&
                originalTitle.isNotEmpty()
            ) {
                existingCategory = true
                break
            }
        }

        val selectedKeys = linkedSetOf<String>()
        selectedApps.mapNotNullTo(selectedKeys) { CaddyHomeCardSource.appKeyOf(it) }

        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24f), dp(24f), dp(24f), dp(18f))
            background = roundedSurface(
                CaddyMaterialYou.surface(context),
                Color.TRANSPARENT,
                30f,
            )
        }

        val title = TextView(context).apply {
            text = context.getString(
                if (existingCategory) R.string.caddy_category_edit_title
                else R.string.caddy_category_create_title,
            )
            setTextColor(CaddyMaterialYou.onSurface(context))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        root.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))

        val subtitle = TextView(context).apply {
            text = context.getString(R.string.caddy_category_subtitle)
            setTextColor(CaddyMaterialYou.onSurface(context))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(6f), 0, 0)
        }
        root.addView(subtitle, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))

        fun fieldBackground(): GradientDrawable = roundedSurface(
            fill = Color.TRANSPARENT,
            stroke = CaddyMaterialYou.outlineVariant(context),
            radius = 18f,
        )
        val name = EditText(context).apply {
            setSingleLine(true)
            hint = context.getString(R.string.caddy_category_name_hint)
            setText(originalTitle)
            setSelection(text.length)
            setTextColor(CaddyMaterialYou.onSurface(context))
            setHintTextColor(Color.argb(
                120,
                Color.red(CaddyMaterialYou.onSurface(context)),
                Color.green(CaddyMaterialYou.onSurface(context)),
                Color.blue(CaddyMaterialYou.onSurface(context)),
            ))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            background = fieldBackground()
            setPadding(dp(16f), 0, dp(16f), 0)
            minHeight = dp(54f)
        }
        root.addView(name, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(54f),
        ).apply { topMargin = dp(18f) })

        val search = EditText(context).apply {
            setSingleLine(true)
            hint = context.getString(R.string.caddy_category_search_hint)
            setTextColor(CaddyMaterialYou.onSurface(context))
            setHintTextColor(Color.argb(
                120,
                Color.red(CaddyMaterialYou.onSurface(context)),
                Color.green(CaddyMaterialYou.onSurface(context)),
                Color.blue(CaddyMaterialYou.onSurface(context)),
            ))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            background = fieldBackground()
            setPadding(dp(16f), 0, dp(16f), 0)
            minHeight = dp(54f)
        }
        root.addView(search, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(54f),
        ).apply { topMargin = dp(10f) })

        val count = TextView(context).apply {
            setTextColor(CaddyMaterialYou.onSurface(context))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(16f), 0, dp(4f))
        }
        root.addView(count, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))

        val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(context).apply {
            clipToPadding = false
            addView(list)
        }
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(300f),
        ))

        val actions = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            setPadding(0, dp(12f), 0, 0)
        }
        root.addView(actions, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))

        val cancel = TextView(context).apply {
            text = context.getString(R.string.caddy_category_cancel)
            setTextColor(CaddyMaterialYou.onSurface(context))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(16f), 0, dp(16f), 0)
            minHeight = dp(48f)
            isClickable = true
            isFocusable = true
            setOnClickListener { dialog.dismiss() }
        }
        actions.addView(cancel, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            dp(48f),
        ))

        val save = TextView(context).apply {
            text = context.getString(
                if (existingCategory) R.string.caddy_category_save
                else R.string.caddy_category_create,
            )
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(22f), 0, dp(22f), 0)
            minHeight = dp(48f)
            background = roundedSurface(CaddyMaterialYou.accent(context), Color.TRANSPARENT, 24f)
            isClickable = true
            isFocusable = true
        }
        actions.addView(save, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            dp(48f),
        ).apply { marginStart = dp(6f) })

        fun updateCount() {
            count.text = context.getString(
                R.string.caddy_category_selected_count,
                selectedKeys.size,
            )
        }

        fun renderApps() {
            list.removeAllViews()
            val query = search.text?.toString()?.trim().orEmpty()
            val filtered = allApps
                .filter { query.isEmpty() || it.title.toString().contains(query, true) }
                .sortedWith(
                    compareByDescending<AppInfo> { CaddyHomeCardSource.appKeyOf(it) in selectedKeys }
                        .thenBy { it.title.toString().lowercase() },
                )
            filtered.forEach { app ->
                val key = CaddyHomeCardSource.appKeyOf(app) ?: return@forEach
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    minimumHeight = dp(58f)
                    isClickable = true
                    isFocusable = true
                }
                val icon = ImageView(context).apply {
                    setImageDrawable(safeIcon(app))
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    contentDescription = null
                }
                row.addView(icon, LinearLayout.LayoutParams(dp(42f), dp(42f)))
                val label = TextView(context).apply {
                    text = app.title
                    setTextColor(CaddyMaterialYou.onSurface(context))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    setPadding(dp(14f), 0, dp(8f), 0)
                }
                row.addView(label, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                val check = CheckBox(context).apply {
                    isChecked = key in selectedKeys
                    buttonTintList = ColorStateList.valueOf(CaddyMaterialYou.accent(context))
                    setOnCheckedChangeListener { _, checked ->
                        if (checked) selectedKeys.add(key) else selectedKeys.remove(key)
                        updateCount()
                    }
                }
                row.addView(check, LinearLayout.LayoutParams(dp(48f), dp(48f)))
                row.setOnClickListener { check.isChecked = !check.isChecked }
                list.addView(row, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ))
            }
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = renderApps()
        })

        save.setOnClickListener {
            val newTitle = name.text.toString().trim()
            if (newTitle.isEmpty() || selectedKeys.isEmpty()) {
                Toast.makeText(
                    context,
                    context.getString(R.string.caddy_category_validation),
                    Toast.LENGTH_SHORT,
                ).show()
                return@setOnClickListener
            }
            val next = JSONArray()
            for (i in 0 until stored.length()) {
                val item = stored.optJSONObject(i) ?: continue
                if (item.optString("title") != originalTitle && item.optString("title") != newTitle) {
                    next.put(item)
                }
            }
            val category = JSONObject().apply {
                put("title", newTitle)
                put("apps", JSONArray().also { array ->
                    selectedKeys.forEach { key -> array.put(key) }
                })
            }
            next.put(category)
            if (!preferences.edit()
                    .putString(CaddyHomeCardSource.CUSTOM_CATEGORIES_KEY, next.toString())
                    .commit()
            ) {
                Toast.makeText(
                    context,
                    context.getString(R.string.caddy_category_save_failed),
                    Toast.LENGTH_SHORT,
                ).show()
                return@setOnClickListener
            }
            dialog.dismiss()
            bind(launcher)
        }

        if (existingCategory) {
            val delete = TextView(context).apply {
                text = context.getString(R.string.caddy_category_delete)
                setTextColor(Color.rgb(170, 48, 48))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setTypeface(typeface, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(dp(12f), 0, dp(12f), 0)
                minHeight = dp(48f)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val next = JSONArray()
                    for (i in 0 until stored.length()) {
                        val item = stored.optJSONObject(i) ?: continue
                        if (item.optString("title") != originalTitle) next.put(item)
                    }
                    preferences.edit()
                        .putString(CaddyHomeCardSource.CUSTOM_CATEGORIES_KEY, next.toString())
                        .commit()
                    dialog.dismiss()
                    bind(launcher)
                }
            }
            actions.addView(delete, 0, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(48f),
            ).apply { marginEnd = dp(8f) })
        }

        updateCount()
        renderApps()
        dialog.setContentView(root)
        dialog.setCanceledOnTouchOutside(true)
        dialog.show()
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                (resources.displayMetrics.widthPixels * 0.9f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            setGravity(Gravity.CENTER)
        }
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
        systemBarScrim?.let { (it.parent as? ViewGroup)?.removeView(it) }
        systemBarScrim = null
        val duration = if (animate) CLOSE_DURATION_MS else 0L
        panel.animate().cancel()
        scrim.animate().cancel()
        panel.animate().translationY(panel.height.toFloat()).alpha(0f).setDuration(duration)
            .withEndAction { (parent as? ViewGroup)?.removeView(this) }
            .start()
        scrim.animate().alpha(0f).setDuration(duration).start()
    }

    override fun onControllerInterceptTouchEvent(ev: MotionEvent): Boolean = false

    override fun isOfType(type: Int): Boolean = type and AbstractFloatingView.TYPE_APP_LIBRARY != 0

    private val librarySurface: Int
        get() = CaddyMaterialYou.surface(context)

    private val libraryCard: Int
        get() = CaddyMaterialYou.cardSurface(context)

    private val libraryText: Int
        get() = CaddyMaterialYou.onSurface(context)

    private val libraryOutline: Int
        get() = CaddyMaterialYou.outlineVariant(context)

    private fun dp(value: Float): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val TAG = "CaddyAppLibrary"
        private const val SEARCH_COLUMNS = 4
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
            page.bind(launcher)
            page.previousHotseatVisibility = launcher.getHotseat().visibility
            launcher.getHotseat().visibility = View.INVISIBLE
            page.panel.translationY = page.dp(96f).toFloat()
            page.panel.alpha = 0f
            page.scrim.alpha = 0f
            page.markOpen()
            val root = launcher.getRootView() as? ViewGroup
            if (root != null) {
                val navBarId = launcher.resources.getIdentifier(
                    "navigation_bar_height",
                    "dimen",
                    "android",
                )
                val navBarHeight = if (navBarId != 0) {
                    launcher.resources.getDimensionPixelSize(navBarId)
                } else {
                    page.dp(48f)
                }
                val bars = View(launcher).apply {
                    setBackgroundColor(page.librarySurface)
                    isClickable = false
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }
                root.addView(
                    bars,
                    0,
                    InsettableFrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        navBarHeight,
                    ).apply {
                        gravity = Gravity.BOTTOM
                        ignoreInsets = true
                    },
                )
                page.systemBarScrim = bars
            }
            launcher.dragLayer.addView(
                page,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                ),
            )
            page.panel.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(OPEN_DURATION_MS)
                .setInterpolator(DecelerateInterpolator())
                .start()
            page.scrim.animate()
                .alpha(1f)
                .setDuration(OPEN_DURATION_MS)
                .start()
            page.panel.requestFocus()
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
