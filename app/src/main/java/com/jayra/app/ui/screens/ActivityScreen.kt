package com.jayra.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jayra.app.R
import com.jayra.app.ui.JayraViewModel
import com.jayra.app.ui.components.RoutePreviewCanvas
import com.jayra.app.ui.components.SoftCard

@Composable
fun ActivityScreen(vm: JayraViewModel) {
    val live by vm.liveSession.collectAsState()
    val focus by vm.focusTimer.collectAsState()
    val weights by vm.weightBmiLogs.collectAsState()
    val places by vm.placesVisited.collectAsState()

    var selectedType by remember { mutableStateOf("WALKING") }
    var useGpsOptIn by remember { mutableStateOf(false) }
    var placeInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf(weights.firstOrNull()?.weightKg?.toString() ?: "68") }
    var heightInput by remember { mutableStateOf(weights.firstOrNull()?.heightCm?.toString() ?: "170") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp)
    ) {
        item {
            Text(
                stringResource(R.string.activity_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // 1. Movement & Session-Based GPS Tracker
        item {
            SoftCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "WALKING" to R.string.activity_walking,
                        "RUNNING" to R.string.activity_running,
                        "CYCLING" to R.string.activity_cycling,
                        "JOURNEY" to R.string.activity_journey
                    ).forEach { (code, resId) ->
                        FilterChip(
                            selected = (if (live.isTracking) live.activityType else selectedType) == code,
                            onClick = { if (!live.isTracking) selectedType = code },
                            label = { Text(stringResource(resId), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.activity_gps_opt_in), style = MaterialTheme.typography.bodySmall)
                    Switch(checked = useGpsOptIn, onCheckedChange = { if (!live.isTracking) useGpsOptIn = it })
                }

                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatMini(stringResource(R.string.home_distance), "${"%.2f".format(live.distanceKm)} km")
                    StatMini(stringResource(R.string.activity_speed), "${"%.1f".format(live.currentSpeedKmh)} km/h")
                    StatMini(stringResource(R.string.activity_avg_pace), "${"%.1f".format(live.avgPaceMinPerKm)} m/k")
                    StatMini(stringResource(R.string.activity_max_speed), "${"%.1f".format(live.maxSpeedKmh)} km/h")
                }

                if (live.routePoints.size >= 2) {
                    Spacer(Modifier.height(10.dp))
                    RoutePreviewCanvas(live.routePoints, MaterialTheme.colorScheme.primary)
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (live.isTracking) vm.stopActivitySession()
                        else vm.startActivitySession(selectedType, useGpsOptIn)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(if (live.isTracking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (live.isTracking) "${stringResource(R.string.activity_stop_session)} (${live.elapsedSec / 60}m ${live.elapsedSec % 60}s)"
                        else stringResource(R.string.activity_start_session)
                    )
                }
            }
        }

        // 2. Focus & Productivity Timer (Deep Work, Study, Reading + Distractions)
        item {
            SoftCard {
                Text(
                    stringResource(R.string.activity_focus_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "DEEP_WORK" to R.string.activity_deep_work,
                        "STUDY" to R.string.activity_study,
                        "READING" to R.string.activity_reading
                    ).forEach { (code, resId) ->
                        FilterChip(
                            selected = focus.mode == code,
                            onClick = { vm.selectFocusMode(code) },
                            label = { Text(stringResource(resId)) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                val mm = focus.remainingSec / 60
                val ss = focus.remainingSec % 60
                Text(
                    text = "%02d:%02d".format(mm, ss),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "${stringResource(R.string.activity_distractions)}: ${focus.distractions}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { vm.toggleFocusTimer() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(if (focus.isRunning) stringResource(R.string.activity_stop_session) else stringResource(R.string.activity_start_session))
                    }
                    OutlinedButton(
                        onClick = { vm.logDistraction() },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.activity_log_distraction))
                    }
                }
            }
        }

        // 3. Opt-In Places Visited Check-in
        item {
            SoftCard {
                Text(
                    stringResource(R.string.activity_places_visited),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = placeInput,
                        onValueChange = { placeInput = it },
                        label = { Text(stringResource(R.string.activity_add_place)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    FilledTonalButton(
                        onClick = {
                            vm.addPlaceVisited(placeInput, "Opt-in check-in")
                            placeInput = ""
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                }
                if (places.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Recent: ${places.take(3).joinToString(" • ") { it.placeName }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Weight Tracking & BMI Calculator + Working Hours Quick Log
        item {
            SoftCard {
                Text(
                    stringResource(R.string.activity_weight_bmi),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text(stringResource(R.string.activity_weight_kg)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = heightInput,
                        onValueChange = { heightInput = it },
                        label = { Text(stringResource(R.string.activity_height_cm)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                val latestBmi = weights.firstOrNull()?.bmi
                if (latestBmi != null) {
                    val bmiCat = when {
                        latestBmi < 18.5 -> "Underweight"
                        latestBmi < 25.0 -> "Healthy"
                        latestBmi < 30.0 -> "Overweight"
                        else -> "Obese"
                    }
                    Text(
                        "Latest BMI: ${"%.1f".format(latestBmi)} ($bmiCat)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val w = weightInput.toDoubleOrNull() ?: return@Button
                            val h = heightInput.toDoubleOrNull() ?: return@Button
                            vm.saveWeightBmi(w, h)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.activity_calculate_bmi))
                    }
                    FilledTonalButton(
                        onClick = { vm.logRoutine(workMin = 60) },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("+1h Work")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
