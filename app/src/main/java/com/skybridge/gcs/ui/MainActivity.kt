package com.skybridge.gcs.ui

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.skybridge.gcs.auth.AuthViewModel
import com.skybridge.gcs.auth.LoginScreen
import com.skybridge.gcs.auth.RegisterScreen
import com.skybridge.gcs.ui.screen.*
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            SkyBridgeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SkyBridgeColors.Background
                ) {
                    SkyBridgeNavigation()
                }
            }
        }

        handleUsbIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleUsbIntent(intent)
    }

    private fun handleUsbIntent(intent: Intent?) {
        intent?.let {
            if (android.hardware.usb.UsbManager.ACTION_USB_ACCESSORY_ATTACHED == it.action) {
                // USB RC-N1 branché — le DjiDroneController gère la connexion
            }
        }
    }
}

@Composable
fun SkyBridgeNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()

    // Point de départ : vérifier si déjà connecté
    val startDestination = if (authViewModel.isLoggedIn()) "main" else "permissions"

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(tween(350)) { it } + fadeIn(tween(280))
        },
        exitTransition = {
            slideOutHorizontally(tween(320)) { -it / 3 } + fadeOut(tween(250))
        },
        popEnterTransition = {
            slideInHorizontally(tween(350)) { -it / 3 } + fadeIn(tween(280))
        },
        popExitTransition = {
            slideOutHorizontally(tween(320)) { it } + fadeOut(tween(250))
        }
    ) {
        // ─── Permissions ───────────────────────────────────────────
        composable(
            route = "permissions",
            enterTransition = { fadeIn(tween(500)) },
            exitTransition = { fadeOut(tween(350)) }
        ) {
            PermissionScreen(
                onPermissionsGranted = {
                    val dest = if (authViewModel.isLoggedIn()) "main" else "login"
                    navController.navigate(dest) {
                        popUpTo("permissions") { inclusive = true }
                    }
                }
            )
        }

        // ─── Authentification ───────────────────────────────────────
        composable(
            route = "login",
            enterTransition = { fadeIn(tween(600)) },
            exitTransition = { fadeOut(tween(400)) }
        ) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        composable(route = "register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Cockpit principal ──────────────────────────────────────
        composable(
            route = "main",
            enterTransition = {
                scaleIn(tween(450), initialScale = 0.94f) + fadeIn(tween(380))
            },
            popEnterTransition = {
                slideInHorizontally(tween(380)) { -it / 4 } + fadeIn(tween(300))
            }
        ) {
            MainScreen(
                onNavigateToMission = { navController.navigate("mission") }
            )
        }

        // ─── Mission Planner ────────────────────────────────────────
        composable(route = "mission") {
            MissionPlannerScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Config Drone ───────────────────────────────────────────
        composable(route = "drone_config") {
            DroneConfigScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Logs de vol ────────────────────────────────────────────
        composable(route = "flight_logs") {
            FlightLogScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Paramètres ─────────────────────────────────────────────
        composable(route = "settings") {
            SettingsScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}