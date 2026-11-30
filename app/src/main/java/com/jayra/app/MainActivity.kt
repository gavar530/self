package com.jayra.app
import androidx.compose.ui.unit.dp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jayra.app.ui.JayraViewModel
import com.jayra.app.ui.screens.*
import com.jayra.app.ui.theme.JayraTheme

enum class JayraTab(val labelRes: Int, val icon: ImageVector) {
    HOME(R.string.nav_home, Icons.Rounded.Home),
    ACTIVITY(R.string.nav_activity, Icons.Rounded.DirectionsRun),
    ANALYTICS(R.string.nav_analytics, Icons.Rounded.Insights),
    HISTORY(R.string.nav_history, Icons.Rounded.History),
    SETTINGS(R.string.nav_settings, Icons.Rounded.Settings)
}

class MainActivity : AppCompatActivity() {

    private var unlockedState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as JayraApplication
        unlockedState = !app.appLockManager.isLockEnabled

        setContent {
            JayraTheme {
                val vm: JayraViewModel = viewModel()
                if (!unlockedState) {
                    AppLockScreen(
                        lockManager = vm.lockManager,
                        onUnlocked = { unlockedState = true },
                        onRequestBiometric = { promptBiometric { unlockedState = true } }
                    )
                } else {
                    JayraMainShell(vm)
                }
            }
        }
    }

    private fun promptBiometric(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.lock_title))
            .setSubtitle(getString(R.string.lock_subtitle))
            .setNegativeButtonText(getString(R.string.action_cancel))
            .build()
        prompt.authenticate(info)
    }
}

@Composable
private fun JayraMainShell(vm: JayraViewModel) {
    var selectedTab by remember { mutableStateOf(JayraTab.HOME) }

    Scaffold(
        bottomBar = {
            NavigationBar(tonalElevation = 2.dp) {
                JayraTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = {
                            selectedTab = tab
                            if (tab == JayraTab.ANALYTICS) vm.refreshSystemStats()
                        },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                        label = { Text(stringResource(tab.labelRes), maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                JayraTab.HOME -> HomeScreen(vm, onNavigateToActivity = { selectedTab = JayraTab.ACTIVITY })
                JayraTab.ACTIVITY -> ActivityScreen(vm)
                JayraTab.ANALYTICS -> AnalyticsScreen(vm)
                JayraTab.HISTORY -> HistoryScreen(vm)
                JayraTab.SETTINGS -> SettingsScreen(vm)
            }
        }
    }
}
