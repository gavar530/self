package com.jayra.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jayra.app.R
import com.jayra.app.ui.JayraViewModel
import com.jayra.app.ui.components.SoftCard

@Composable
fun HistoryScreen(vm: JayraViewModel) {
    val sessions by vm.activitySessions.collectAsState()
    val sleepLogs by vm.sleepLogs.collectAsState()
    val focusLogs by vm.focusSessions.collectAsState()
    val appUsage by vm.appUsageHistory.collectAsState()

    var filter by remember { mutableStateOf("ROUTES") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp)
    ) {
        item {
            Text(
                stringResource(R.string.history_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "ROUTES" to R.string.history_routes,
                    "SLEEP" to R.string.history_sleep,
                    "FOCUS" to R.string.history_focus,
                    "APPS" to R.string.history_apps
                ).forEach { (key, resId) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(stringResource(resId)) }
                    )
                }
            }
        }

        when (filter) {
            "ROUTES" -> {
                if (sessions.isEmpty()) item { EmptyHistoryCard() }
                items(sessions, key = { it.id }) { s ->
                    SoftCard {
                        Text("${s.type} • ${s.dateIso}", fontWeight = FontWeight.SemiBold)
                        Text(
                            "${"%.2f".format(s.distanceKm)} km • ${s.durationSec / 60} min • Max ${"%.1f".format(s.maxSpeedKmh)} km/h • ${s.caloriesBurned.toInt()} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            "SLEEP" -> {
                if (sleepLogs.isEmpty()) item { EmptyHistoryCard() }
                items(sleepLogs, key = { it.id }) { sl ->
                    SoftCard {
                        Text("${sl.dateIso} • ${sl.sleepStartTime} → ${sl.wakeUpTime}", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Sleep: ${sl.totalSleepMinutes / 60}h ${sl.totalSleepMinutes % 60}m • Rest/Nap: ${sl.restNapMinutes}m",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            "FOCUS" -> {
                if (focusLogs.isEmpty()) item { EmptyHistoryCard() }
                items(focusLogs, key = { it.id }) { f ->
                    SoftCard {
                        Text("${f.mode} • ${f.dateIso}", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Duration: ${f.durationMinutes} min • Distractions: ${f.distractionsCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            "APPS" -> {
                if (appUsage.isEmpty()) item { EmptyHistoryCard() }
                items(appUsage, key = { it.id }) { a ->
                    SoftCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${a.appLabel} (${a.dateIso})", fontWeight = FontWeight.Medium)
                            Text("${a.usageMinutes} min", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard() {
    SoftCard {
        Text(
            stringResource(R.string.history_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
