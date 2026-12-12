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

package com.android.launcher3.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.android.launcher3.BuildConfig
import com.android.launcher3.Launcher
import com.android.launcher3.LauncherFiles
import com.android.launcher3.InvariantDeviceProfile
import com.android.launcher3.LauncherPrefs
import com.android.launcher3.R
import com.android.launcher3.dagger.LauncherComponentProvider
import com.android.launcher3.graphics.ThemeManager
import com.android.launcher3.graphics.theme.ThemePreference
import com.android.launcher3.shapes.ShapesProvider
import java.io.OutputStreamWriter
import kotlin.math.roundToInt

/**
 * Lawnchair-style settings entry point.
 *
 * The dashboard intentionally uses the same preference keys as the legacy XML settings so the
 * launcher keeps reading the same values.
 */
class LawnchairSettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            LauncherSettingsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    LauncherSettingsScreen()
                }
            }
        }
    }
}

private enum class SettingsPage {
    Root,
    General,
    HomeScreen,
    Appearance,
    AppDrawer,
    Notifications,
    Folders,
    Gestures,
    Backup,
    SmartActions,
    Dock,
    About,
}

private const val KEY_ADD_ICON_TO_HOME = "pref_add_icon_to_home"
private const val KEY_IOS_DOCK = "pref_ios_dock"
private const val KEY_IOS_DOCK_ICON_SCALE = "pref_ios_dock_icon_scale"
private const val KEY_IOS_DOCK_ICON_SPACING = "pref_ios_dock_icon_spacing"
private const val KEY_IOS_DOCK_OPACITY = "pref_ios_dock_opacity"

@Composable
private fun LauncherSettingsScreen() {
    var page by rememberSaveable { mutableStateOf(SettingsPage.Root) }
    BackHandler(enabled = page != SettingsPage.Root) { page = SettingsPage.Root }

    when (page) {
        SettingsPage.Root -> SettingsHome(onOpen = { page = it })
        SettingsPage.General -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_general_title),
            onBack = { page = SettingsPage.Root },
        ) {
            GeneralSettings()
        }
        SettingsPage.HomeScreen -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_home_screen_title),
            onBack = { page = SettingsPage.Root },
        ) {
            HomeScreenSettings()
        }
        SettingsPage.Appearance -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_appearance_title),
            onBack = { page = SettingsPage.Root },
        ) {
            AppearanceSettings()
        }
        SettingsPage.AppDrawer -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_app_drawer_title),
            onBack = { page = SettingsPage.Root },
        ) {
            AppDrawerSettings()
        }
        SettingsPage.Notifications -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_notifications_title),
            onBack = { page = SettingsPage.Root },
        ) {
            NotificationsSettings()
        }
        SettingsPage.Folders -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_folders_title),
            onBack = { page = SettingsPage.Root },
        ) {
            FolderSettings()
        }
        SettingsPage.Gestures -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_gestures_title),
            onBack = { page = SettingsPage.Root },
        ) {
            GestureSettings()
        }
        SettingsPage.Backup -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_backup_title),
            onBack = { page = SettingsPage.Root },
        ) {
            BackupSettings()
        }
        SettingsPage.SmartActions -> SettingsPageScaffold(
            title = stringResource(R.string.smart_actions_title),
            onBack = { page = SettingsPage.Root },
        ) {
            SmartActionsSettings()
        }
        SettingsPage.Dock -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_dock_title),
            onBack = { page = SettingsPage.Root },
        ) {
            DockSettings()
        }
        SettingsPage.About -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_about_title),
            onBack = { page = SettingsPage.Root },
        ) {
            AboutSettings()
        }
    }
}

@Composable
private fun SettingsHome(onOpen: (SettingsPage) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val categories = listOf(
        SettingsCategory(
            page = SettingsPage.HomeScreen,
            icon = Icons.Rounded.Home,
            title = stringResource(R.string.lawnchair_settings_home_screen_title),
            summary = stringResource(R.string.lawnchair_settings_home_screen_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Dock,
            icon = Icons.Rounded.Smartphone,
            title = stringResource(R.string.lawnchair_settings_dock_title),
            summary = stringResource(R.string.lawnchair_settings_dock_summary),
        ),
        SettingsCategory(
            page = SettingsPage.AppDrawer,
            icon = Icons.Rounded.Apps,
            title = stringResource(R.string.lawnchair_settings_app_drawer_title),
            summary = stringResource(R.string.lawnchair_settings_app_drawer_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Notifications,
            icon = Icons.Rounded.Notifications,
            title = stringResource(R.string.lawnchair_settings_notifications_title),
            summary = stringResource(R.string.lawnchair_settings_notifications_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Appearance,
            icon = Icons.Rounded.Palette,
            title = stringResource(R.string.lawnchair_settings_appearance_title),
            summary = stringResource(R.string.lawnchair_settings_appearance_summary),
        ),
        SettingsCategory(
            page = SettingsPage.General,
            icon = Icons.Rounded.Settings,
            title = stringResource(R.string.lawnchair_settings_general_title),
            summary = stringResource(R.string.lawnchair_settings_general_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Folders,
            icon = Icons.Rounded.Folder,
            title = stringResource(R.string.lawnchair_settings_folders_title),
            summary = stringResource(R.string.lawnchair_settings_folders_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Gestures,
            icon = Icons.Rounded.TouchApp,
            title = stringResource(R.string.lawnchair_settings_gestures_title),
            summary = stringResource(R.string.lawnchair_settings_gestures_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Backup,
            icon = Icons.Rounded.Backup,
            title = stringResource(R.string.lawnchair_settings_backup_title),
            summary = stringResource(R.string.lawnchair_settings_backup_summary),
        ),
        SettingsCategory(
            page = SettingsPage.SmartActions,
            icon = Icons.Rounded.Schedule,
            title = stringResource(R.string.smart_actions_title),
            summary = stringResource(R.string.smart_actions_summary),
        ),
        SettingsCategory(
            page = SettingsPage.About,
            icon = Icons.Rounded.Info,
            title = stringResource(R.string.lawnchair_settings_about_title),
            summary = stringResource(R.string.lawnchair_settings_about_summary),
        ),
    ).filter {
        query.isBlank() || it.title.contains(query, ignoreCase = true) ||
            it.summary.contains(query, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.lawnchair_settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(
                            R.string.lawnchair_settings_version_footer,
                            BuildConfig.VERSION_NAME,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { (context as? Activity)?.finish() }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.lawnchair_settings_close),
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.lawnchair_settings_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
            )
        }
        items(categories) { category ->
            SettingsCategoryCard(category = category, onClick = { onOpen(category.page) })
        }
    }
}

@Composable
private fun SettingsCategoryCard(category: SettingsCategory, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = category.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsPageScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.settings_back),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

@Composable
private fun GeneralSettings() {
    val context = LocalContext.current
    SettingsGroup {
        SettingsRow(
            icon = Icons.Rounded.Settings,
            title = stringResource(R.string.lawnchair_settings_default_launcher_title),
            summary = stringResource(R.string.lawnchair_settings_default_launcher_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.Info,
            title = stringResource(R.string.lawnchair_settings_app_info_title),
            summary = stringResource(R.string.lawnchair_settings_app_info_summary),
            onClick = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}"),
                    ),
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.Settings,
            title = stringResource(R.string.lawnchair_settings_system_settings_title),
            summary = stringResource(R.string.lawnchair_settings_system_settings_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_SETTINGS)) },
        )
    }
}

@Composable
private fun NotificationsSettings() {
    val context = LocalContext.current
    SettingsGroup {
        SettingsRow(
            icon = Icons.Rounded.Notifications,
            title = stringResource(R.string.lawnchair_settings_notifications_access_title),
            summary = stringResource(R.string.lawnchair_settings_notifications_access_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_SETTINGS)) },
        )
    }
    Text(
        text = stringResource(R.string.lawnchair_settings_notifications_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun HomeScreenSettings() {
    val context = LocalContext.current
    val prefs = remember { context.launcherPrefs() }
    val idp = remember(context) { InvariantDeviceProfile.INSTANCE.get(context) }
    val gridOptions = remember(idp, context) { idp.parseAllGridOptions(context) }
    var selectedGrid by remember {
        mutableStateOf(LauncherPrefs.get(context).get(LauncherPrefs.GRID_NAME))
    }
    var addIcons by remember { mutableStateOf(prefs.getBoolean(KEY_ADD_ICON_TO_HOME, true)) }
    val launcherPrefs = remember { LauncherPrefs.get(context) }
    var showLabels by remember {
        mutableStateOf(!launcherPrefs.get(LauncherPrefs.WORKSPACE_ITEMS_LABEL_HIDDEN))
    }
    var twoLineAllApps by remember {
        mutableStateOf(launcherPrefs.get(LauncherPrefs.ENABLE_TWOLINE_ALLAPPS_TOGGLE))
    }

    Text(
        text = stringResource(R.string.home_screen),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
    SettingsGroup {
        gridOptions.forEachIndexed { index, option ->
            val isSelected = selectedGrid == option.name
            SettingsRow(
                icon = Icons.Rounded.Home,
                title = option.gridTitle ?: option.name,
                summary = stringResource(
                    R.string.lawnchair_settings_grid_dimensions,
                    option.numColumns,
                    option.numRows,
                ) + if (isSelected) " • " + stringResource(
                    R.string.lawnchair_settings_grid_selected,
                ) else "",
                onClick = {
                    selectedGrid = option.name
                    idp.setCurrentGrid(option.name)
                },
            )
            if (index != gridOptions.lastIndex) SettingsDivider()
        }
    }

    Text(
        text = stringResource(R.string.lawnchair_settings_general_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
    SettingsGroup {
        SwitchRow(
            icon = Icons.Rounded.Home,
            title = stringResource(R.string.auto_add_shortcuts_label),
            summary = stringResource(R.string.auto_add_shortcuts_description),
            checked = addIcons,
            onCheckedChange = {
                addIcons = it
                prefs.edit().putBoolean(KEY_ADD_ICON_TO_HOME, it).apply()
            },
        )
    }

    Text(
        text = stringResource(R.string.lawnchair_settings_appearance_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
    SettingsGroup {
        SwitchRow(
            icon = Icons.Rounded.Tune,
            title = stringResource(R.string.settings_workspace_labels_title),
            summary = stringResource(R.string.settings_workspace_labels_summary),
            checked = showLabels,
            onCheckedChange = {
                showLabels = it
                launcherPrefs.put(
                    LauncherPrefs.WORKSPACE_ITEMS_LABEL_HIDDEN.to(!it),
                )
                restartLauncher(context)
            },
        )
        SettingsDivider()
        SwitchRow(
            icon = Icons.Rounded.Apps,
            title = stringResource(R.string.settings_two_line_all_apps_title),
            summary = stringResource(R.string.settings_two_line_all_apps_summary),
            checked = twoLineAllApps,
            onCheckedChange = {
                twoLineAllApps = it
                launcherPrefs.put(LauncherPrefs.ENABLE_TWOLINE_ALLAPPS_TOGGLE.to(it))
                restartLauncher(context)
            },
        )
    }
    Text(
        text = stringResource(R.string.lawnchair_settings_home_screen_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun AppearanceSettings() {
    val context = LocalContext.current
    val prefs = remember { LauncherPrefs.get(context) }
    val themePreference = remember { LauncherComponentProvider.get(context).getThemePreference() }
    var themedIcons by remember {
        mutableStateOf(ThemePreference.MONO_THEME_VALUE == themePreference.value)
    }
    var selectedShape by remember { mutableStateOf(prefs.get(ThemeManager.PREF_ICON_SHAPE)) }
    val shapes = remember { ShapesProvider.iconShapes.toList() }

    SettingsGroup {
        SwitchRow(
            icon = Icons.Rounded.Palette,
            title = stringResource(R.string.themed_icons_title),
            summary = stringResource(R.string.themed_icons_summary),
            checked = themedIcons,
            onCheckedChange = {
                themedIcons = it
                themePreference.setValue(if (it) ThemePreference.MONO_THEME_VALUE else null)
            },
        )
    }
    SettingsSectionTitle(stringResource(R.string.settings_icon_shape_title))
    SettingsGroup {
        shapes.forEachIndexed { index, shape ->
            val selected = selectedShape == shape.key
            SettingsRow(
                icon = Icons.Rounded.Palette,
                title = stringResource(shape.titleId),
                summary = if (selected) {
                    stringResource(R.string.settings_selected)
                } else {
                    stringResource(R.string.settings_icon_shape_summary)
                },
                onClick = {
                    selectedShape = shape.key
                    prefs.put(ThemeManager.PREF_ICON_SHAPE.to(shape.key))
                    restartLauncher(context)
                },
            )
            if (index != shapes.lastIndex) SettingsDivider()
        }
    }
    Text(
        text = stringResource(R.string.settings_icon_shape_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun AppDrawerSettings() {
    val context = LocalContext.current
    val prefs = remember { LauncherPrefs.get(context) }
    var alpha by remember {
        mutableFloatStateOf(prefs.get(LauncherPrefs.ALL_APPS_BACKGROUND_ALPHA).toFloat())
    }
    var labelsVisible by remember {
        mutableStateOf(prefs.get(LauncherPrefs.ALL_APPS_LABELS_VISIBLE))
    }
    var backgroundColor by remember {
        mutableStateOf(prefs.get(LauncherPrefs.ALL_APPS_BACKGROUND_COLOR))
    }

    SettingsGroup {
        SwitchRow(
            icon = Icons.Rounded.Apps,
            title = stringResource(R.string.settings_all_apps_labels_title),
            summary = stringResource(R.string.settings_all_apps_labels_summary),
            checked = labelsVisible,
            onCheckedChange = {
                labelsVisible = it
                prefs.put(LauncherPrefs.ALL_APPS_LABELS_VISIBLE.to(it))
                restartLauncher(context)
            },
        )
    }

    SliderRow(
        title = stringResource(R.string.settings_all_apps_background_alpha_title),
        summary = stringResource(R.string.settings_all_apps_background_alpha_summary),
        value = alpha,
        valueText = "${alpha.roundToInt()}%",
        range = 20f..100f,
        steps = 15,
        onValueChange = { alpha = it },
        onValueChangeFinished = {
            prefs.put(LauncherPrefs.ALL_APPS_BACKGROUND_ALPHA.to(alpha.roundToInt()))
            restartLauncher(context)
        },
    )

    ColorPaletteRow(
        title = stringResource(R.string.settings_all_apps_background_color_title),
        summary = stringResource(R.string.settings_all_apps_background_color_summary),
        selected = backgroundColor,
        onSelect = {
            backgroundColor = it
            prefs.put(LauncherPrefs.ALL_APPS_BACKGROUND_COLOR.to(it))
            restartLauncher(context)
        },
    )
}

@Composable
private fun FolderSettings() {
    val context = LocalContext.current
    val prefs = remember { LauncherPrefs.get(context) }
    var alpha by remember {
        mutableFloatStateOf(prefs.get(LauncherPrefs.FOLDER_BACKGROUND_ALPHA).toFloat())
    }
    var color by remember {
        mutableStateOf(prefs.get(LauncherPrefs.FOLDER_BACKGROUND_COLOR))
    }

    SliderRow(
        title = stringResource(R.string.settings_folder_background_alpha_title),
        summary = stringResource(R.string.settings_folder_background_alpha_summary),
        value = alpha,
        valueText = "${alpha.roundToInt()}%",
        range = 20f..100f,
        steps = 15,
        onValueChange = { alpha = it },
        onValueChangeFinished = {
            prefs.put(LauncherPrefs.FOLDER_BACKGROUND_ALPHA.to(alpha.roundToInt()))
            restartLauncher(context)
        },
    )

    ColorPaletteRow(
        title = stringResource(R.string.settings_folder_background_color_title),
        summary = stringResource(R.string.settings_folder_background_color_summary),
        selected = color,
        onSelect = {
            color = it
            prefs.put(LauncherPrefs.FOLDER_BACKGROUND_COLOR.to(it))
            restartLauncher(context)
        },
    )
}

@Composable
private fun GestureSettings() {
    val context = LocalContext.current
    val prefs = remember { LauncherPrefs.get(context) }
    var selected by remember { mutableStateOf(prefs.get(LauncherPrefs.DOUBLE_TAP_ACTION)) }
    val actions = listOf(
        "none" to R.string.settings_double_tap_none,
        "app_library" to R.string.settings_double_tap_app_library,
        "all_apps" to R.string.settings_double_tap_all_apps,
        "settings" to R.string.settings_double_tap_settings,
    )

    SettingsSectionTitle(stringResource(R.string.settings_double_tap_title))
    SettingsGroup {
        actions.forEachIndexed { index, (value, label) ->
            SettingsRow(
                icon = Icons.Rounded.TouchApp,
                title = stringResource(label),
                summary = if (selected == value) {
                    stringResource(R.string.settings_selected)
                } else {
                    stringResource(R.string.settings_double_tap_summary)
                },
                onClick = {
                    selected = value
                    prefs.put(LauncherPrefs.DOUBLE_TAP_ACTION.to(value))
                },
            )
            if (index != actions.lastIndex) SettingsDivider()
        }
    }
    Text(
        text = stringResource(R.string.settings_double_tap_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun BackupSettings() {
    val context = LocalContext.current
    var status by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    val createDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            status = runCatching {
                writeSettingsBackup(context, uri)
                context.getString(R.string.settings_backup_export_success)
            }.getOrElse {
                context.getString(R.string.settings_backup_export_failed)
            }
        }
    }
    val openDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            status = runCatching {
                readSettingsBackup(context, uri)
                restartLauncher(context)
                context.getString(R.string.settings_backup_import_success)
            }.getOrElse {
                context.getString(R.string.settings_backup_import_failed)
            }
        }
    }

    SettingsGroup {
        SettingsRow(
            icon = Icons.Rounded.FileUpload,
            title = stringResource(R.string.settings_backup_export_title),
            summary = stringResource(R.string.settings_backup_export_summary),
            onClick = {
                createDocument.launch("launcher3-settings-backup.json")
            },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.FileDownload,
            title = stringResource(R.string.settings_backup_import_title),
            summary = stringResource(R.string.settings_backup_import_summary),
            onClick = {
                openDocument.launch(arrayOf("application/json", "text/plain"))
            },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.RestartAlt,
            title = stringResource(R.string.settings_reset_title),
            summary = stringResource(R.string.settings_reset_summary),
            onClick = { showResetDialog = true },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.settings_reset_confirm_title)) },
            text = { Text(stringResource(R.string.settings_reset_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        resetLauncherSettings(context)
                        status = context.getString(R.string.settings_reset_success)
                        showResetDialog = false
                    },
                ) {
                    Text(stringResource(R.string.settings_reset_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.settings_reset_cancel))
                }
            },
        )
    }

    status?.let {
        Text(
            text = it,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
    Text(
        text = stringResource(R.string.settings_backup_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun ColorPaletteRow(
    title: String,
    summary: String,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = listOf(
        0 to R.string.settings_color_default,
        0xFFEFEDED.toInt() to R.string.settings_color_light,
        0xFF1F2020.toInt() to R.string.settings_color_dark,
        0xFFD7E3FF.toInt() to R.string.settings_color_blue,
        0xFFD9E7D3.toInt() to R.string.settings_color_green,
        0xFFE8DEF8.toInt() to R.string.settings_color_purple,
        0xFFFFDAD6.toInt() to R.string.settings_color_red,
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                colors.forEach { (color, labelRes) ->
                    val label = stringResource(labelRes)
                    val isSelected = selected == color
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (color == 0) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    Color(color)
                                },
                            )
                            .semantics { contentDescription = label }
                            .clickable { onSelect(color) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (color == 0) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onPrimary
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockSettings() {
    val context = LocalContext.current
    val prefs = remember { context.launcherPrefs() }
    var dockEnabled by remember { mutableStateOf(prefs.getBoolean(KEY_IOS_DOCK, true)) }
    var iconScale by remember { mutableFloatStateOf(prefs.getInt(KEY_IOS_DOCK_ICON_SCALE, 100).toFloat()) }
    var iconSpacing by remember { mutableFloatStateOf(prefs.getInt(KEY_IOS_DOCK_ICON_SPACING, 0).toFloat()) }
    var opacity by remember { mutableFloatStateOf(prefs.getInt(KEY_IOS_DOCK_OPACITY, 60).toFloat()) }

    SettingsGroup {
        SwitchRow(
            icon = Icons.Rounded.Wallpaper,
            title = stringResource(R.string.ios_dock_title),
            summary = stringResource(R.string.ios_dock_summary),
            checked = dockEnabled,
            onCheckedChange = {
                dockEnabled = it
                prefs.edit().putBoolean(KEY_IOS_DOCK, it).apply()
            },
        )
    }
    SliderRow(
        title = stringResource(R.string.ios_dock_icon_scale_title),
        summary = stringResource(R.string.ios_dock_icon_scale_summary),
        value = iconScale,
        valueText = "${iconScale.roundToInt()}%",
        range = 100f..125f,
        steps = 4,
        onValueChange = { iconScale = it },
        onValueChangeFinished = {
            prefs.edit().putInt(KEY_IOS_DOCK_ICON_SCALE, iconScale.roundToInt()).apply()
        },
    )
    SliderRow(
        title = stringResource(R.string.ios_dock_icon_spacing_title),
        summary = stringResource(R.string.ios_dock_icon_spacing_summary),
        value = iconSpacing,
        valueText = "${iconSpacing.roundToInt()} dp",
        range = 0f..24f,
        steps = 23,
        onValueChange = { iconSpacing = it },
        onValueChangeFinished = {
            prefs.edit().putInt(KEY_IOS_DOCK_ICON_SPACING, iconSpacing.roundToInt()).apply()
        },
    )
    SliderRow(
        title = stringResource(R.string.ios_dock_opacity_title),
        summary = stringResource(R.string.ios_dock_opacity_summary),
        value = opacity,
        valueText = "${opacity.roundToInt()}%",
        range = 10f..100f,
        steps = 17,
        onValueChange = { opacity = it },
        onValueChangeFinished = {
            prefs.edit().putInt(KEY_IOS_DOCK_OPACITY, opacity.roundToInt()).apply()
        },
    )
}

@Composable
private fun AboutSettings() {
    val context = LocalContext.current
    SettingsGroup {
        SettingsRow(
            icon = Icons.Rounded.Info,
            title = stringResource(R.string.lawnchair_settings_about_title),
            summary = "${stringResource(R.string.derived_app_name)} ${BuildConfig.VERSION_NAME}",
            onClick = null,
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.Settings,
            title = stringResource(R.string.lawnchair_settings_source_title),
            summary = stringResource(R.string.lawnchair_settings_source_summary),
            onClick = {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://github.com/Gautier7799/Launcher3-17"),
                    ),
                )
            },
        )
    }
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 64.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsIcon(icon)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsIcon(icon)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SliderRow(
    title: String,
    summary: String,
    value: Float,
    valueText: String,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(8.dp))
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                steps = steps,
                onValueChangeFinished = onValueChangeFinished,
            )
        }
    }
}

@Composable
private fun SettingsIcon(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun LauncherSettingsTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (dark) {
        darkColorScheme(
            primary = Color(0xFFA8C7FA),
            onPrimary = Color(0xFF0A305F),
            primaryContainer = Color(0xFF284777),
            onPrimaryContainer = Color(0xFFD6E3FF),
            background = Color(0xFF101418),
            surface = Color(0xFF101418),
            surfaceContainer = Color(0xFF1B2026),
            onSurface = Color(0xFFE2E2E9),
            onSurfaceVariant = Color(0xFFC4C6D0),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF3B5F91),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD6E3FF),
            onPrimaryContainer = Color(0xFF001B3D),
            background = Color(0xFFF8F9FF),
            surface = Color(0xFFF8F9FF),
            surfaceContainer = Color(0xFFEEF1F8),
            onSurface = Color(0xFF191C20),
            onSurfaceVariant = Color(0xFF44474F),
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

private data class SettingsCategory(
    val page: SettingsPage,
    val icon: ImageVector,
    val title: String,
    val summary: String,
)

private const val SMART_ACTIONS_PREFS_FILE = "launcher_smart_actions"

private val SETTINGS_BACKUP_KEYS = listOf(
    KEY_ADD_ICON_TO_HOME,
    KEY_IOS_DOCK,
    KEY_IOS_DOCK_ICON_SCALE,
    KEY_IOS_DOCK_ICON_SPACING,
    KEY_IOS_DOCK_OPACITY,
    "themed_icons",
    LauncherPrefs.WORKSPACE_ITEMS_LABEL_HIDDEN.sharedPrefKey,
    LauncherPrefs.ENABLE_TWOLINE_ALLAPPS_TOGGLE.sharedPrefKey,
    LauncherPrefs.ALL_APPS_BACKGROUND_ALPHA.sharedPrefKey,
    LauncherPrefs.ALL_APPS_BACKGROUND_COLOR.sharedPrefKey,
    LauncherPrefs.ALL_APPS_LABELS_VISIBLE.sharedPrefKey,
    LauncherPrefs.FOLDER_BACKGROUND_ALPHA.sharedPrefKey,
    LauncherPrefs.FOLDER_BACKGROUND_COLOR.sharedPrefKey,
    LauncherPrefs.DOUBLE_TAP_ACTION.sharedPrefKey,
    ThemeManager.PREF_ICON_SHAPE.sharedPrefKey,
)

private fun resetLauncherSettings(context: Context) {
    val prefs = LauncherPrefs.get(context)
    prefs.put(LauncherPrefs.ALL_APPS_BACKGROUND_ALPHA, 100)
    prefs.put(LauncherPrefs.ALL_APPS_BACKGROUND_COLOR, 0)
    prefs.put(LauncherPrefs.ALL_APPS_LABELS_VISIBLE, true)
    prefs.put(LauncherPrefs.FOLDER_BACKGROUND_ALPHA, 100)
    prefs.put(LauncherPrefs.FOLDER_BACKGROUND_COLOR, 0)
    prefs.put(LauncherPrefs.DOUBLE_TAP_ACTION, "none")
    prefs.put(LauncherPrefs.WORKSPACE_ITEMS_LABEL_HIDDEN, false)
    prefs.put(LauncherPrefs.ENABLE_TWOLINE_ALLAPPS_TOGGLE, false)
    prefs.put(LauncherPrefs.IOS_DOCK, true)
    prefs.put(LauncherPrefs.IOS_DOCK_OPACITY, 60)
    prefs.put(LauncherPrefs.IOS_DOCK_ICON_SPACING, 0)
    prefs.put(ThemeManager.PREF_ICON_SHAPE, "")
    context.launcherPrefs().edit()
        .putBoolean(KEY_ADD_ICON_TO_HOME, true)
        .putInt(KEY_IOS_DOCK_ICON_SCALE, 100)
        .apply()
    restartLauncher(context)
}

private fun writeSettingsBackup(context: Context, uri: Uri) {
    val prefs = LauncherPrefs.getPrefs(context)
    val settings = SETTINGS_BACKUP_KEYS.mapNotNull { key ->
        prefs.all[key]?.let { key to it as Any }
    }.toMap()
    val smartActions = context.getSharedPreferences(
        SMART_ACTIONS_PREFS_FILE,
        Context.MODE_PRIVATE,
    ).all.mapValues { it.value as Any }
    val backup = SettingsBackupCodec.encode(settings, smartActions)
    context.contentResolver.openOutputStream(uri)?.use { stream ->
        OutputStreamWriter(stream).use { it.write(backup) }
    } ?: error("Unable to open backup destination")
}

private fun readSettingsBackup(context: Context, uri: Uri) {
    val text = context.contentResolver.openInputStream(uri)?.use { it.reader().readText() }
        ?: error("Unable to open backup")
    val backup = SettingsBackupCodec.decode(text)

    val editor = LauncherPrefs.getPrefs(context).edit()
    backup.settings.forEach { (key, value) ->
        when (value) {
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is Double -> editor.putFloat(key, value.toFloat())
            is String -> editor.putString(key, value)
        }
    }
    editor.apply()

    val smartEditor = context.getSharedPreferences(
        SMART_ACTIONS_PREFS_FILE,
        Context.MODE_PRIVATE,
    ).edit()
    backup.smartActions.forEach { (key, value) ->
        when (value) {
            is Boolean -> smartEditor.putBoolean(key, value)
            is Int -> smartEditor.putInt(key, value)
            is String -> smartEditor.putString(key, value)
        }
    }
    smartEditor.apply()
}

private fun restartLauncher(context: Context) {
    val launcher = Launcher.getRunningLauncher()
    if (launcher != null) {
        launcher.recreate()
    } else {
        context.startActivity(
            Intent(context, Launcher::class.java).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK,
            ),
        )
    }
}

private fun Context.launcherPrefs() =
    getSharedPreferences(LauncherFiles.SHARED_PREFERENCES_KEY, Context.MODE_PRIVATE)
