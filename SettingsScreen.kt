package com.jayra.app.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jayra.app.R
import com.jayra.app.security.LocaleHelper
import com.jayra.app.ui.JayraViewModel
import com.jayra.app.ui.components.SoftCard

@Composable
fun SettingsScreen(vm: JayraViewModel) {
    val context = LocalContext.current
    val banner by vm.statusBanner.collectAsState()
    var currentLang by remember { mutableStateOf(LocaleHelper.currentLanguageTag()) }
    var lockEnabled by remember { mutableStateOf(vm.lockManager.isLockEnabled) }
    var bioEnabled by remember { mutableStateOf(vm.lockManager.isBiometricEnabled) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportJson(uri)
    }
    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) vm.exportCsv(uri)
    }
    val restoreJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.restoreJson(uri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp)
    ) {
        item {
            Text(
                stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (banner != null) {
            item {
                SoftCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text(banner ?: "", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        // Bilingual Language Switcher (English / Hindi)
        item {
            SoftCard {
                Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = currentLang == "en",
                        onClick = {
                            currentLang = "en"
                            LocaleHelper.setLanguage("en")
                        },
                        label = { Text(stringResource(R.string.settings_lang_en)) }
                    )
                    FilterChip(
                        selected = currentLang == "hi",
                        onClick = {
                            currentLang = "hi"
                            LocaleHelper.setLanguage("hi")
                        },
                        label = { Text(stringResource(R.string.settings_lang_hi)) }
                    )
                }
            }
        }

        // App Lock (PIN & Biometric)
        item {
            SoftCard {
                Text(stringResource(R.string.settings_security), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_enable_lock))
                    Switch(
                        checked = lockEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !vm.lockManager.hasPin()) {
                                showPinDialog = true
                            } else {
                                lockEnabled = enabled
                                vm.lockManager.isLockEnabled = enabled
                            }
                        }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_biometric))
                    Switch(
                        checked = bioEnabled,
                        onCheckedChange = {
                            bioEnabled = it
                            vm.lockManager.isBiometricEnabled = it
                        }
                    )
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { showPinDialog = true }, shape = RoundedCornerShape(14.dp)) {
                    Text(stringResource(R.string.settings_set_pin))
                }
            }
        }

        // Permissions
        item {
            SoftCard {
                Text(stringResource(R.string.settings_permissions), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(stringResource(R.string.settings_usage_perm), maxLines = 1) }
                    FilledTonalButton(
                        onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(stringResource(R.string.settings_notif_perm), maxLines = 1) }
                }
            }
        }

        // Local Backup, CSV/JSON Export & Restore
        item {
            SoftCard {
                Text(stringResource(R.string.settings_backup_section), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { exportJsonLauncher.launch("jayra-backup.json") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(stringResource(R.string.settings_export_json)) }
                    FilledTonalButton(
                        onClick = { exportCsvLauncher.launch("jayra-report.csv") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(stringResource(R.string.settings_export_csv)) }
                    OutlinedButton(
                        onClick = { restoreJsonLauncher.launch(arrayOf("application/json")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(stringResource(R.string.settings_restore_json)) }
                }
            }
        }

        // Delete All Local Data
        item {
            SoftCard {
                Text(stringResource(R.string.settings_danger_zone), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.settings_delete_all))
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.settings_privacy_promise),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(stringResource(R.string.settings_set_pin)) },
            text = {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                    label = { Text(stringResource(R.string.lock_enter_pin)) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (pin.length == 4) {
                        vm.lockManager.setPin(pin)
                        lockEnabled = true
                        showPinDialog = false
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.settings_delete_all)) },
            text = { Text(stringResource(R.string.settings_delete_confirm)) },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteAllLocalData()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
