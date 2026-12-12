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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextAlign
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
    Apps,
    Sound,
    Advanced,
    Folders,
    Gestures,
    Backup,
    SmartActions,
    SmartActionCreator,
    ShortcutCreator,
    Automation,
    ShortcutEditor,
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
            HomeScreenSettings(onOpenDock = { page = SettingsPage.Dock })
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
        SettingsPage.Apps -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_apps_title),
            onBack = { page = SettingsPage.Root },
        ) {
            AppsSettings()
        }
        SettingsPage.Sound -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_sound_title),
            onBack = { page = SettingsPage.Root },
        ) {
            SoundSettings()
        }
        SettingsPage.Advanced -> SettingsPageScaffold(
            title = stringResource(R.string.lawnchair_settings_advanced_title),
            onBack = { page = SettingsPage.Root },
        ) {
            AdvancedSettings(onOpen = { page = it })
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
            SmartShortcutsSettings(onOpen = { page = it })
        }
        SettingsPage.SmartActionCreator -> SettingsPageScaffold(
            title = stringResource(R.string.smart_actions_title),
            onBack = { page = SettingsPage.SmartActions },
        ) {
            SmartActionsSettings()
        }
        SettingsPage.ShortcutCreator -> SettingsPageScaffold(
            title = stringResource(R.string.shortcut_creator_header),
            onBack = { page = SettingsPage.SmartActions },
        ) {
            ShortcutCreatorSettings(onOpenEditor = { page = SettingsPage.ShortcutEditor })
        }
        SettingsPage.Automation -> SettingsPageScaffold(
            title = stringResource(R.string.automation_title),
            onBack = { page = SettingsPage.SmartActions },
        ) {
            AutomationSettings()
        }
        SettingsPage.ShortcutEditor -> SettingsPageScaffold(
            title = stringResource(R.string.shortcut_editor_title),
            onBack = { page = SettingsPage.ShortcutCreator },
        ) {
            ShortcutEditorSettings()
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
    val categories = listOf(
        SettingsCategory(
            page = SettingsPage.HomeScreen,
            icon = Icons.Rounded.Home,
            title = stringResource(R.string.lawnchair_settings_home_screen_title),
            summary = stringResource(R.string.lawnchair_settings_home_screen_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Appearance,
            icon = Icons.Rounded.Palette,
            title = stringResource(R.string.lawnchair_settings_appearance_title),
            summary = stringResource(R.string.lawnchair_settings_appearance_summary),
        ),
        SettingsCategory(
            page = SettingsPage.SmartActions,
            icon = Icons.Rounded.Bolt,
            title = stringResource(R.string.smart_actions_title),
            summary = stringResource(R.string.smart_actions_summary),
            highlight = true,
        ),
        SettingsCategory(
            page = SettingsPage.Apps,
            icon = Icons.Rounded.Apps,
            title = stringResource(R.string.lawnchair_settings_apps_title),
            summary = stringResource(R.string.lawnchair_settings_apps_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Notifications,
            icon = Icons.Rounded.Notifications,
            title = stringResource(R.string.lawnchair_settings_notifications_title),
            summary = stringResource(R.string.lawnchair_settings_notifications_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Sound,
            icon = Icons.Rounded.VolumeUp,
            title = stringResource(R.string.lawnchair_settings_sound_title),
            summary = stringResource(R.string.lawnchair_settings_sound_summary),
        ),
        SettingsCategory(
            page = SettingsPage.Advanced,
            icon = Icons.Rounded.Settings,
            title = stringResource(R.string.lawnchair_settings_advanced_title),
            summary = stringResource(R.string.lawnchair_settings_advanced_summary),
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.lawnchair_settings_title),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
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
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                ),
            )
        }
        item {
            AccountCard()
        }
        items(categories) { category ->
            SettingsDashboardCard(category = category, onClick = { onOpen(category.page) })
        }
    }
}

@Composable
private fun AccountCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.lawnchair_settings_account_initial),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.lawnchair_settings_account_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.lawnchair_settings_account_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsDashboardCard(category: SettingsCategory, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (category.highlight) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = if (category.highlight) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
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
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.width(48.dp))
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
private fun AppsSettings() {
    val context = LocalContext.current
    SettingsGroup {
        SettingsRow(
            icon = Icons.Rounded.Apps,
            title = stringResource(R.string.lawnchair_settings_manage_apps_title),
            summary = stringResource(R.string.lawnchair_settings_manage_apps_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)) },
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
            title = stringResource(R.string.lawnchair_settings_default_launcher_title),
            summary = stringResource(R.string.lawnchair_settings_default_launcher_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) },
        )
    }
}

@Composable
private fun SoundSettings() {
    val context = LocalContext.current
    SettingsGroup {
        SettingsRow(
            icon = Icons.Rounded.VolumeUp,
            title = stringResource(R.string.lawnchair_settings_sound_controls_title),
            summary = stringResource(R.string.lawnchair_settings_sound_controls_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) },
        )
    }
}

@Composable
private fun AdvancedSettings(onOpen: (SettingsPage) -> Unit) {
    val context = LocalContext.current
    SettingsGroup {
        SettingsRow(
            icon = Icons.Rounded.Backup,
            title = stringResource(R.string.lawnchair_settings_backup_title),
            summary = stringResource(R.string.lawnchair_settings_backup_summary),
            onClick = { onOpen(SettingsPage.Backup) },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.Info,
            title = stringResource(R.string.lawnchair_settings_permissions_title),
            summary = stringResource(R.string.lawnchair_settings_permissions_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_PRIVACY_SETTINGS)) },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.Tune,
            title = stringResource(R.string.lawnchair_settings_performance_title),
            summary = stringResource(R.string.lawnchair_settings_performance_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.Settings,
            title = stringResource(R.string.lawnchair_settings_updates_title),
            summary = stringResource(R.string.lawnchair_settings_updates_summary),
            onClick = { context.startActivity(Intent(Settings.ACTION_SYSTEM_UPDATE_SETTINGS)) },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Rounded.Info,
            title = stringResource(R.string.lawnchair_settings_about_title),
            summary = stringResource(
                R.string.lawnchair_settings_about_summary,
                BuildConfig.VERSION_NAME,
            ),
            onClick = { onOpen(SettingsPage.About) },
        )
    }
}

@Composable
private fun SmartShortcutsSettings(onOpen: (SettingsPage) -> Unit) {
    val context = LocalContext.current
    val shortcutCount = remember { SmartActionStore.getAll(context).size }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.smart_shortcuts_hero_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.smart_shortcuts_hero_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = { onOpen(SettingsPage.ShortcutCreator) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.smart_shortcuts_create_button))
                }
            }
        }

        Text(
            text = stringResource(R.string.smart_shortcuts_automation_title),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
        )
        SettingsGroup {
            SettingsRow(
                icon = Icons.Rounded.Schedule,
                title = stringResource(R.string.smart_shortcuts_time_title),
                summary = stringResource(R.string.smart_shortcuts_time_summary),
                onClick = { onOpen(SettingsPage.Automation) },
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Rounded.Wifi,
                title = stringResource(R.string.smart_shortcuts_wifi_title),
                summary = stringResource(R.string.smart_shortcuts_wifi_summary),
                onClick = { onOpen(SettingsPage.Automation) },
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Rounded.Apps,
                title = stringResource(R.string.smart_shortcuts_app_title),
                summary = stringResource(R.string.smart_shortcuts_app_summary),
                onClick = { onOpen(SettingsPage.Automation) },
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Rounded.Bolt,
                title = stringResource(R.string.smart_shortcuts_mine_title),
                summary = stringResource(R.string.smart_shortcuts_mine_summary, shortcutCount),
                onClick = { onOpen(SettingsPage.SmartActionCreator) },
            )
        }
    }
}

@Composable
private fun ShortcutCreatorSettings(onOpenEditor: () -> Unit) {
    var command by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AssistantMark()
        Text(
            text = stringResource(R.string.shortcut_creator_headline),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.shortcut_creator_example),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        OutlinedTextField(
            value = command,
            onValueChange = { command = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.shortcut_creator_input_hint)) },
            trailingIcon = { Icon(Icons.Rounded.Mic, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
            ),
        )
        Text(
            text = stringResource(R.string.shortcut_creator_suggestions),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
        )
        ShortcutSuggestion(
            icon = Icons.Rounded.AutoAwesome,
            text = stringResource(R.string.shortcut_creator_suggestion_focus),
        ) { command = it }
        ShortcutSuggestion(
            icon = Icons.Rounded.Mic,
            text = stringResource(R.string.shortcut_creator_suggestion_message),
        ) { command = it }
        ShortcutSuggestion(
            icon = Icons.Rounded.WbSunny,
            text = stringResource(R.string.shortcut_creator_suggestion_brightness),
        ) { command = it }
        Button(
            onClick = onOpenEditor,
            enabled = command.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
        ) {
            Text(stringResource(R.string.shortcut_creator_create))
        }
    }
}

@Composable
private fun AssistantMark() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .offset(x = (-22).dp, y = (-18).dp)
                .size(38.dp)
                .background(Color(0xFF4285F4), CircleShape),
        )
        Box(
            modifier = Modifier
                .offset(x = 18.dp, y = (-24).dp)
                .size(20.dp)
                .background(Color(0xFFEA4335), CircleShape),
        )
        Box(
            modifier = Modifier
                .offset(x = 20.dp, y = (6).dp)
                .size(20.dp)
                .background(Color(0xFFFBBC05), CircleShape),
        )
        Box(
            modifier = Modifier
                .offset(x = (-10).dp, y = (18).dp)
                .size(14.dp)
                .background(Color(0xFF34A853), CircleShape),
        )
    }
}

@Composable
private fun ShortcutSuggestion(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: (String) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(text) },
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun AutomationSettings() {
    var timeEnabled by rememberSaveable { mutableStateOf(false) }
    var wifiEnabled by rememberSaveable { mutableStateOf(false) }
    var locationEnabled by rememberSaveable { mutableStateOf(false) }
    var appEnabled by rememberSaveable { mutableStateOf(false) }
    var batteryEnabled by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.automation_description),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
        )
        SettingsGroup {
            SwitchRow(
                icon = Icons.Rounded.Schedule,
                title = stringResource(R.string.automation_time_title),
                summary = stringResource(R.string.automation_time_summary),
                checked = timeEnabled,
                onCheckedChange = { timeEnabled = it },
            )
            SettingsDivider()
            SwitchRow(
                icon = Icons.Rounded.Wifi,
                title = stringResource(R.string.automation_wifi_title),
                summary = stringResource(R.string.automation_wifi_summary),
                checked = wifiEnabled,
                onCheckedChange = { wifiEnabled = it },
            )
            SettingsDivider()
            SwitchRow(
                icon = Icons.Rounded.LocationOn,
                title = stringResource(R.string.automation_location_title),
                summary = stringResource(R.string.automation_location_summary),
                checked = locationEnabled,
                onCheckedChange = { locationEnabled = it },
            )
            SettingsDivider()
            SwitchRow(
                icon = Icons.Rounded.Apps,
                title = stringResource(R.string.automation_app_title),
                summary = stringResource(R.string.automation_app_summary),
                checked = appEnabled,
                onCheckedChange = { appEnabled = it },
            )
            SettingsDivider()
            SwitchRow(
                icon = Icons.Rounded.BatteryChargingFull,
                title = stringResource(R.string.automation_battery_title),
                summary = stringResource(R.string.automation_battery_summary),
                checked = batteryEnabled,
                onCheckedChange = { batteryEnabled = it },
            )
        }
    }
}

@Composable
private fun ShortcutEditorSettings() {
    var steps by rememberSaveable { mutableStateOf(listOf(0, 1, 2)) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.DarkMode,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    text = stringResource(R.string.shortcut_editor_focus),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = stringResource(R.string.shortcut_editor_steps),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
        )
        SettingsGroup {
            steps.forEachIndexed { index, step ->
                ShortcutStepRow(index + 1, step)
                if (index != steps.lastIndex) SettingsDivider()
            }
        }
        Button(
            onClick = { steps = steps + steps.size },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
        ) {
            Text(stringResource(R.string.shortcut_editor_add_step))
        }
    }
}

@Composable
private fun ShortcutStepRow(number: Int, step: Int) {
    val icon = when (step % 3) {
        0 -> Icons.Rounded.DarkMode
        1 -> Icons.Rounded.MusicNote
        else -> Icons.Rounded.WbSunny
    }
    val title = when (step % 3) {
        0 -> stringResource(R.string.shortcut_editor_step_focus)
        1 -> stringResource(R.string.shortcut_editor_step_music)
        else -> stringResource(R.string.shortcut_editor_step_brightness)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(16.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun HomeScreenSettings(onOpenDock: () -> Unit) {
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

    SettingsGroup {
        SettingsRow(
            icon = Icons.Rounded.Wallpaper,
            title = stringResource(R.string.lawnchair_settings_dock_title),
            summary = stringResource(R.string.lawnchair_settings_dock_summary),
            onClick = onOpenDock,
        )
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
    val colorScheme = darkColorScheme(
        primary = Color(0xFFD9D7E3),
        onPrimary = Color(0xFF1B1B1F),
        primaryContainer = Color(0xFF3A3D45),
        onPrimaryContainer = Color(0xFFF2F0F4),
        background = Color(0xFF101216),
        onBackground = Color(0xFFF2F0F4),
        surface = Color(0xFF101216),
        onSurface = Color(0xFFF2F0F4),
        surfaceVariant = Color(0xFF2A2C31),
        onSurfaceVariant = Color(0xFFB8B6BF),
        surfaceContainer = Color(0xFF2A2C31),
        surfaceContainerHigh = Color(0xFF33353B),
        surfaceContainerHighest = Color(0xFF3D3F46),
        outline = Color(0xFF4A4C54),
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}

private data class SettingsCategory(
    val page: SettingsPage,
    val icon: ImageVector,
    val title: String,
    val summary: String,
    val highlight: Boolean = false,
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
