package com.jayra.app.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jayra.app.R
import com.jayra.app.ui.JayraViewModel
import com.jayra.app.ui.components.SoftBarChart
import com.jayra.app.ui.components.SoftCard

@Composable
fun AnalyticsScreen(vm: JayraViewModel) {
    val context = LocalContext.current
    val recent by vm.recentDailyActivities.collectAsState()
    val usage by vm.usageSummary.collectAsState()
    val device by vm.deviceStats.collectAsState()
    val sleepLogs by vm.sleepLogs.collectAsState()
    val focusSessions by vm.focusSessions.collectAsState()
    val chargingSessions by vm.chargingSessions.collectAsState()
    val today by vm.todayActivity.collectAsState()

    var range by remember { mutableStateOf("WEEKLY") }
    val sliceCount = when (range) {
        "DAILY" -> 1
        "MONTHLY" -> 30
        else -> 7
    }
    val periodData = recent.take(sliceCount).reversed()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp)
    ) {
        item {
            Text(
                stringResource(R.string.analytics_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "DAILY" to R.string.analytics_daily,
                    "WEEKLY" to R.string.analytics_weekly,
                    "MONTHLY" to R.string.analytics_monthly
                ).forEach { (key, resId) ->
                    FilterChip(
                        selected = range == key,
                        onClick = { range = key },
                        label = { Text(stringResource(resId)) }
                    )
                }
            }
        }

        // Health & Fitness Trends Chart
        item {
            SoftCard {
                Text(stringResource(R.string.analytics_fitness_trends), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                val vals = if (periodData.isEmpty()) listOf(0f) else periodData.takeLast(7).map { it.steps.toFloat() }
                val labels = if (periodData.isEmpty()) listOf("-") else periodData.takeLast(7).map { it.dateIso.takeLast(2) }
                SoftBarChart(vals, labels, MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Total Steps: ${periodData.sumOf { it.steps }} • Distance: ${"%.2f".format(periodData.sumOf { it.distanceKm })} km • Active: ${periodData.sumOf { it.activeMinutes }} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Digital Wellbeing & App-wise Usage
        item {
            SoftCard {
                Text(stringResource(R.string.analytics_digital_wellbeing), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                if (!vm.hasUsagePermission) {
                    FilledTonalButton(
                        onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.analytics_grant_usage))
                    }
                } else {
                    Text(
                        "Total Screen Time: ${usage.totalScreenMinutes / 60}h ${usage.totalScreenMinutes % 60}m",
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Instagram: ${usage.instagramMinutes}m • YouTube: ${usage.youtubeMinutes}m • WhatsApp: ${usage.whatsappMinutes}m • Browser: ${usage.browserMinutes}m",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "${stringResource(R.string.analytics_screen_events)}: ${today.phoneUnlocks} unlocks • ${today.screenOnCount} screen-ons • ${stringResource(R.string.analytics_notif_count)}: ${today.notificationCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Sleep & Productivity Report
        item {
            SoftCard {
                Text(stringResource(R.string.analytics_sleep_report), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                val avgSleepH = if (sleepLogs.isEmpty()) 0.0 else sleepLogs.take(7).map { it.totalSleepMinutes / 60.0 }.average()
                val totalFocusMin = focusSessions.take(14).sumOf { it.durationMinutes }
                val totalDistractions = focusSessions.take(14).sumOf { it.distractionsCount }
                val prodScore = ((totalFocusMin * 1.2) - (totalDistractions * 5)).toInt().coerceIn(0, 100)
                Text("Weekly Avg Sleep: ${"%.1f".format(avgSleepH)} hrs • Logged Nights: ${sleepLogs.take(7).size}")
                Spacer(Modifier.height(4.dp))
                Text("${stringResource(R.string.analytics_productivity)}: $prodScore / 100 (Focus: ${totalFocusMin}m, Distractions: $totalDistractions)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Battery & Device Stats
        item {
            SoftCard {
                Text(stringResource(R.string.analytics_device_battery), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text("Battery: ${device.batteryLevelPct}% (${if (device.isCharging) "Charging" else "Discharging"}) • ${stringResource(R.string.analytics_battery_health)}: ${device.batteryHealthLabel}")
                Text("${stringResource(R.string.analytics_temperature)}: ${"%.1f".format(device.temperatureC)} °C • ${stringResource(R.string.analytics_charging_sessions)}: ${chargingSessions.size}",
                    style = MaterialTheme.typography.bodySmall)
                Text("${stringResource(R.string.analytics_storage)}: ${"%.1f".format(device.storageUsedGb)} / ${"%.1f".format(device.storageTotalGb)} GB • ${stringResource(R.string.analytics_network)}: ${"%.1f".format(device.networkTodayMb)} MB",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
