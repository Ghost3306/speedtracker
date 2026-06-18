package com.example.speedtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.speedtracker.navigation.Route
import com.example.speedtracker.navigation.SpeedTrackerNavHost
import com.example.speedtracker.ui.theme.SpeedTrackerTheme
import com.example.speedtracker.util.PermissionUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val foregroundPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            requestBackgroundLocationIfNeeded()
        }

    private val backgroundPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestRuntimePermissions()
        setContent {
            SpeedTrackerTheme {
                SpeedTrackerAppContent()
            }
        }
    }

    private fun requestRuntimePermissions() {
        val permissions = PermissionUtils.foregroundLocationPermissions +
            PermissionUtils.notificationPermissions()
        foregroundPermissionLauncher.launch(permissions)
    }

    private fun requestBackgroundLocationIfNeeded() {
        val permission = PermissionUtils.backgroundLocationPermission() ?: return
        if (PermissionUtils.hasForegroundLocation(this)) {
            backgroundPermissionLauncher.launch(permission)
        }
    }
}

@Composable
private fun SpeedTrackerAppContent() {
    val navController = rememberNavController()
    val tabs = listOf(Route.Home, Route.Tracking, Route.History, Route.Statistics, Route.Settings)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination
                tabs.forEach { route ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == route.value } == true,
                        onClick = {
                            navController.navigate(route.value) {
                                popUpTo(Route.Home.value) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text(route.value.replaceFirstChar { it.titlecase() }) },
                        icon = { Text(route.value.first().uppercase()) }
                    )
                }
            }
        }
    ) { padding ->
        SpeedTrackerNavHost(navController = navController, modifier = Modifier.padding(padding))
    }
}
