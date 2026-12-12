/*
 * Copyright 2026, Launcher3-17 contributors.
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

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.android.launcher3.R
import org.json.JSONArray
import org.json.JSONObject
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale
import java.util.UUID

private const val SMART_ACTIONS_PREFS = "launcher_smart_actions"
private const val SMART_ACTIONS_RULES = "rules"
private const val SMART_ACTIONS_CHANNEL = "scheduled_app_actions"
private const val ACTION_FIRE_SMART_ACTION = "com.android.launcher3.action.FIRE_SMART_ACTION"
private const val EXTRA_SMART_ACTION_ID = "smart_action_id"

internal data class SmartActionRule(
    val id: String,
    val appLabel: String,
    val packageName: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    /** Empty means every day; otherwise values use Calendar.DAY_OF_WEEK. */
    val daysOfWeek: Set<Int> = emptySet(),
)

private data class LaunchableApp(
    val label: String,
    val packageName: String,
)

@Composable
internal fun SmartActionsSettings() {
    val context = LocalContext.current
    var command by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var rules by remember { mutableStateOf(SmartActionStore.getAll(context)) }
    var pendingRule by remember { mutableStateOf<SmartActionRule?>(null) }
    val apps = remember { loadLaunchableApps(context) }

    val saveRule: (SmartActionRule) -> Unit = { rule ->
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            status = context.getString(R.string.smart_actions_enable_notifications)
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
            )
        } else {
            SmartActionStore.save(context, rule)
            SmartActionScheduler.scheduleNext(context, rule)
            rules = SmartActionStore.getAll(context)
            command = ""
            status = context.getString(R.string.smart_actions_saved)
        }
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val rule = pendingRule
        pendingRule = null
        if (granted && rule != null) {
            saveRule(rule)
        } else if (!granted) {
            status = context.getString(R.string.smart_actions_permission_denied)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.smart_actions_create_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = stringResource(R.string.smart_actions_create_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = command,
                    onValueChange = {
                        command = it
                        status = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.smart_actions_command_label)) },
                    placeholder = { Text(stringResource(R.string.smart_actions_command_hint)) },
                    minLines = 2,
                    shape = RoundedCornerShape(16.dp),
                )
                Button(
                    onClick = {
                        val rule = parseSmartActionCommand(command, apps)
                        if (rule == null) {
                            status = context.getString(R.string.smart_actions_parse_error)
                        } else if (
                            Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS,
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            pendingRule = rule
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            saveRule(rule)
                        }
                    },
                    enabled = command.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.smart_actions_create_button))
                }
                Text(
                    text = stringResource(R.string.smart_actions_local_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (status.isNotBlank()) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.smart_actions_automations_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        if (rules.isEmpty()) {
            Text(
                text = stringResource(R.string.smart_actions_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        } else {
            rules.forEach { rule ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = rule.appLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = context.getString(
                                    R.string.smart_actions_schedule,
                                    "%02d:%02d".format(rule.hour, rule.minute),
                                    formatSmartActionDays(context, rule.daysOfWeek),
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = rule.enabled,
                            onCheckedChange = { enabled ->
                                SmartActionStore.setEnabled(context, rule.id, enabled)
                                if (enabled) {
                                    SmartActionStore.find(context, rule.id)?.let {
                                        SmartActionScheduler.scheduleNext(context, it)
                                    }
                                } else {
                                    SmartActionScheduler.cancel(context, rule.id)
                                }
                                rules = SmartActionStore.getAll(context)
                            },
                        )
                        IconButton(
                            onClick = {
                                SmartActionScheduler.cancel(context, rule.id)
                                SmartActionStore.delete(context, rule.id)
                                rules = SmartActionStore.getAll(context)
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.smart_actions_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.smart_actions_delivery_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun loadLaunchableApps(context: Context): List<LaunchableApp> {
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return context.packageManager.queryIntentActivities(launcherIntent, 0)
        .mapNotNull { resolveInfo ->
            val activity = resolveInfo.activityInfo ?: return@mapNotNull null
            if (activity.packageName == context.packageName) return@mapNotNull null
            LaunchableApp(
                label = resolveInfo.loadLabel(context.packageManager).toString(),
                packageName = activity.packageName,
            )
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
}

private fun parseSmartActionCommand(
    command: String,
    apps: List<LaunchableApp>,
): SmartActionRule? {
    val normalized = command.map { char ->
        when (char) {
            '٠' -> '0'
            '١' -> '1'
            '٢' -> '2'
            '٣' -> '3'
            '٤' -> '4'
            '٥' -> '5'
            '٦' -> '6'
            '٧' -> '7'
            '٨' -> '8'
            '٩' -> '9'
            else -> char
        }
    }.joinToString("")

    val time = Regex("""(\d{1,2})\s*[:٫]\s*(\d{2})""").find(normalized) ?: return null
    val hour = time.groupValues[1].toIntOrNull() ?: return null
    val minute = time.groupValues[2].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null

    val app = apps
        .filter { normalized.contains(it.label, ignoreCase = true) }
        .maxByOrNull { it.label.length }
        ?: return null

    return SmartActionRule(
        id = UUID.randomUUID().toString(),
        appLabel = app.label,
        packageName = app.packageName,
        hour = hour,
        minute = minute,
        daysOfWeek = parseSmartActionDays(normalized),
    )
}

private fun parseSmartActionDays(command: String): Set<Int> {
    val text = command.lowercase(Locale.getDefault())
    if (Regex("(?<![\\p{L}])weekdays(?![\\p{L}])").containsMatchIn(text) ||
        text.contains("أيام العمل") || text.contains("ايام العمل")
    ) {
        return setOf(Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY)
    }
    if (Regex("(?<![\\p{L}])weekends?(?![\\p{L}])").containsMatchIn(text) ||
        text.contains("عطلة نهاية الأسبوع") || text.contains("عطلة نهاية الاسبوع")
    ) {
        return setOf(Calendar.SATURDAY, Calendar.SUNDAY)
    }

    val names = mapOf(
        Calendar.MONDAY to listOf("monday", "mon", "الاثنين", "الإثنين", "الاتنين"),
        Calendar.TUESDAY to listOf("tuesday", "tue", "الثلاثاء"),
        Calendar.WEDNESDAY to listOf("wednesday", "wed", "الأربعاء", "الاربعاء"),
        Calendar.THURSDAY to listOf("thursday", "thu", "الخميس"),
        Calendar.FRIDAY to listOf("friday", "fri", "الجمعة"),
        Calendar.SATURDAY to listOf("saturday", "sat", "السبت"),
        Calendar.SUNDAY to listOf("sunday", "sun", "الأحد", "الاحد"),
    )
    return names.filterValues { aliases ->
        aliases.any { alias ->
            Regex("(?<![\\p{L}])${Regex.escape(alias)}(?![\\p{L}])").containsMatchIn(text)
        }
    }.keys
}

private fun formatSmartActionDays(context: Context, days: Set<Int>): String {
    if (days.isEmpty()) return context.getString(R.string.smart_actions_every_day)
    val weekdays = setOf(Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY)
    val weekend = setOf(Calendar.SATURDAY, Calendar.SUNDAY)
    if (days == weekdays) return context.getString(R.string.smart_actions_weekdays)
    if (days == weekend) return context.getString(R.string.smart_actions_weekends)
    val names = DateFormatSymbols.getInstance().shortWeekdays
    return listOf(
        Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
        Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY,
    ).filter { it in days }.joinToString(", ") { names[it] }
}

internal object SmartActionStore {
    private fun preferences(context: Context) =
        context.getSharedPreferences(SMART_ACTIONS_PREFS, Context.MODE_PRIVATE)

    fun getAll(context: Context): List<SmartActionRule> {
        return try {
            val array = JSONArray(preferences(context).getString(SMART_ACTIONS_RULES, "[]"))
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                SmartActionRule(
                    id = item.optString("id"),
                    appLabel = item.optString("appLabel"),
                    packageName = item.optString("packageName"),
                    hour = item.optInt("hour", -1),
                    minute = item.optInt("minute", -1),
                    enabled = item.optBoolean("enabled", true),
                    daysOfWeek = item.optJSONArray("daysOfWeek")?.let { days ->
                        (0 until days.length()).mapNotNull { index ->
                            days.optInt(index, -1).takeIf { it in Calendar.SUNDAY..Calendar.SATURDAY }
                        }.toSet()
                    } ?: emptySet(),
                ).takeIf {
                    it.id.isNotBlank() && it.packageName.isNotBlank() &&
                        it.hour in 0..23 && it.minute in 0..59
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun find(context: Context, id: String) = getAll(context).firstOrNull { it.id == id }

    fun save(context: Context, rule: SmartActionRule) {
        val updated = getAll(context).filterNot { it.id == rule.id } + rule
        write(context, updated)
    }

    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        write(
            context,
            getAll(context).map { if (it.id == id) it.copy(enabled = enabled) else it },
        )
    }

    fun delete(context: Context, id: String) {
        write(context, getAll(context).filterNot { it.id == id })
    }

    private fun write(context: Context, rules: List<SmartActionRule>) {
        val array = JSONArray()
        rules.forEach { rule ->
            array.put(
                JSONObject()
                    .put("id", rule.id)
                    .put("appLabel", rule.appLabel)
                    .put("packageName", rule.packageName)
                    .put("hour", rule.hour)
                    .put("minute", rule.minute)
                    .put("enabled", rule.enabled)
                    .put("daysOfWeek", JSONArray(rule.daysOfWeek.sorted())),
            )
        }
        preferences(context).edit().putString(SMART_ACTIONS_RULES, array.toString()).apply()
    }
}

private object SmartActionScheduler {
    fun scheduleNext(context: Context, rule: SmartActionRule) {
        if (!rule.enabled) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, rule.hour)
            set(Calendar.MINUTE, rule.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val now = System.currentTimeMillis()
            var daysAhead = 0
            while (
                timeInMillis <= now ||
                    (rule.daysOfWeek.isNotEmpty() && get(Calendar.DAY_OF_WEEK) !in rule.daysOfWeek)
            ) {
                add(Calendar.DAY_OF_YEAR, 1)
                daysAhead++
                if (daysAhead > 7) break
            }
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent(context, rule.id),
        )
    }

    fun cancel(context: Context, id: String) {
        val intent = Intent(context, ScheduledSmartActionReceiver::class.java)
            .setAction(ACTION_FIRE_SMART_ACTION)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun scheduleAll(context: Context) {
        SmartActionStore.getAll(context)
            .filter { it.enabled }
            .forEach { scheduleNext(context, it) }
    }

    private fun pendingIntent(context: Context, id: String): PendingIntent {
        val intent = Intent(context, ScheduledSmartActionReceiver::class.java)
            .setAction(ACTION_FIRE_SMART_ACTION)
            .putExtra(EXTRA_SMART_ACTION_ID, id)
        return PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

class ScheduledSmartActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE_SMART_ACTION) return
        val id = intent.getStringExtra(EXTRA_SMART_ACTION_ID) ?: return
        val rule = SmartActionStore.find(context, id) ?: return
        if (!rule.enabled) return
        postSmartActionNotification(context, rule)
        SmartActionScheduler.scheduleNext(context, rule)
    }
}

class SmartActionBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> SmartActionScheduler.scheduleAll(context)
        }
    }
}

private fun postSmartActionNotification(context: Context, rule: SmartActionRule) {
    val manager = context.getSystemService(NotificationManager::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        manager.createNotificationChannel(
            NotificationChannel(
                SMART_ACTIONS_CHANNEL,
                context.getString(R.string.smart_actions_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
    }

    val launchIntent = context.packageManager.getLaunchIntentForPackage(rule.packageName)
        ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    val contentIntent = launchIntent?.let {
        PendingIntent.getActivity(
            context,
            rule.id.hashCode() xor 0x51A7,
            it,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    val notification = NotificationCompat.Builder(context, SMART_ACTIONS_CHANNEL)
        .setSmallIcon(android.R.drawable.ic_menu_view)
        .setContentTitle(context.getString(R.string.smart_actions_notification_title))
        .setContentText(
            if (launchIntent != null) {
                context.getString(R.string.smart_actions_notification_body, rule.appLabel)
            } else {
                context.getString(R.string.smart_actions_app_missing, rule.appLabel)
            },
        )
        .setContentIntent(contentIntent)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .apply {
            if (contentIntent != null) {
                addAction(
                    android.R.drawable.ic_menu_view,
                    context.getString(R.string.smart_actions_open_app),
                    contentIntent,
                )
            }
        }
        .build()

    try {
        NotificationManagerCompat.from(context).notify(rule.id.hashCode(), notification)
    } catch (_: SecurityException) {
        // Notification permission may have been revoked after the rule was created.
    }
}
