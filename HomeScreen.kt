package com.jayra.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jayra.app.R
import com.jayra.app.ui.JayraViewModel
import com.jayra.app.ui.components.MetricTile
import com.jayra.app.ui.components.SoftCard

@Composable
fun HomeScreen(vm: JayraViewModel, onNavigateToActivity: () -> Unit) {
    val today by vm.todayActivity.collectAsState()
    val sleepLogs by vm.sleepLogs.collectAsState()
    val focusSessions by vm.focusSessions.collectAsState()
    val habits by vm.habitsTasks.collectAsState()
    val wellnessScore = vm.computeWellnessScore(today, sleepLogs, focusSessions)

    var showSleepDialog by remember { mutableStateOf(false) }
    var showHabitDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        stringResource(R.string.home_greeting),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                AssistChip(
                    onClick = {},
                    label = { Text(stringResource(R.string.home_offline_badge), style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = { Icon(Icons.Rounded.VerifiedUser, null, modifier = Modifier.size(16.dp)) }
                )
            }
        }

        // Daily Balance Hero Card
        item {
            SoftCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.home_wellness_score),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "$wellnessScore / 100",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { wellnessScore / 100f },
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                    IconButton(onClick = { vm.addSteps(500) }) {
                        Icon(Icons.Rounded.DirectionsWalk, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // 2x2 Key Metrics Grid
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricTile(
                    label = stringResource(R.string.home_steps),
                    value = "${today.steps}",
                    icon = Icons.Rounded.DirectionsWalk,
                    tint = Color(0xFF2D6A5B),
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = stringResource(R.string.home_calories),
                    value = "${today.estimatedCalories.toInt()} kcal",
                    icon = Icons.Rounded.LocalFireDepartment,
                    tint = Color(0xFFD97742),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricTile(
                    label = stringResource(R.string.home_water),
                    value = "${today.waterMl} ml",
                    icon = Icons.Rounded.WaterDrop,
                    tint = Color(0xFF3B82C4),
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = stringResource(R.string.home_screen_time),
                    value = "${today.screenTimeMinutes / 60}h ${today.screenTimeMinutes % 60}m",
                    icon = Icons.Rounded.Smartphone,
                    tint = Color(0xFF7B61A8),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions
        item {
            Text(
                stringResource(R.string.home_quick_actions),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = { vm.addWater(250) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.home_add_water), maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { showSleepDialog = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.home_log_sleep), maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onNavigateToActivity,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.home_start_focus), maxLines = 1)
                }
            }
        }

        // Habits, Goals & Daily Tasks
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.home_habits_tasks),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = { showHabitDialog = true }) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add))
                }
            }
        }

        items(habits, key = { it.id }) { item ->
            SoftCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.isCompletedToday,
                        onCheckedChange = { vm.toggleHabitTask(item) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Medium)
                        Text(
                            "${item.category} • ${item.streakDays}d streak",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { vm.deleteHabitTask(item) }) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showSleepDialog) {
        SleepLogDialog(
            onDismiss = { showSleepDialog = false },
            onSave = { start, wake, hrs, nap ->
                vm.logSleep(start, wake, (hrs * 60).toInt(), nap, 4)
                showSleepDialog = false
            }
        )
    }

    if (showHabitDialog) {
        AddHabitDialog(
            onDismiss = { showHabitDialog = false },
            onAdd = { title, cat ->
                vm.addHabitTask(title, cat)
                showHabitDialog = false
            }
        )
    }
}

@Composable
private fun SleepLogDialog(onDismiss: () -> Unit, onSave: (String, String, Float, Int) -> Unit) {
    var start by remember { mutableStateOf("23:00") }
    var wake by remember { mutableStateOf("07:00") }
    var hours by remember { mutableStateOf("8.0") }
    var napMin by remember { mutableStateOf("20") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_log_sleep)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Sleep Start (HH:mm)") })
                OutlinedTextField(value = wake, onValueChange = { wake = it }, label = { Text("Wake-up Time (HH:mm)") })
                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Total Hours") })
                OutlinedTextField(value = napMin, onValueChange = { napMin = it }, label = { Text("Rest / Nap (min)") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(start, wake, hours.toFloatOrNull() ?: 7.5f, napMin.toIntOrNull() ?: 0) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun AddHabitDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("HABIT") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_add_habit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("HABIT", "GOAL", "TASK").forEach { c ->
                        FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onAdd(title, cat) }) { Text(stringResource(R.string.action_add)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
