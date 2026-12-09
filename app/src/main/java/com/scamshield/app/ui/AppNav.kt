package com.scamshield.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scamshield.app.ui.screens.HistoryScreen
import com.scamshield.app.ui.screens.HomeScreen
import com.scamshield.app.ui.screens.LearnScreen
import com.scamshield.app.ui.screens.OnboardingScreen
import com.scamshield.app.ui.screens.ResultScreen
import com.scamshield.app.ui.screens.ScanDetailScreen
import com.scamshield.app.ui.screens.SettingsScreen

@Composable
fun AppNav(
    modifier: Modifier = Modifier,
    sharedText: String? = null,
    onSharedHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val vm: ScanViewModel = viewModel()

    // Decided once when the app opens, so it does not change mid-session
    val startDestination = remember {
        if (vm.onboardingDone) Routes.HOME else Routes.ONBOARDING
    }

    // When another app shares text to ScamShield, scan it straight away
    LaunchedEffect(sharedText) {
        if (!sharedText.isNullOrBlank()) {
            vm.scan(sharedText)
            navController.navigate(Routes.RESULT)
            onSharedHandled()
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    vm.finishOnboarding()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onScan = {
                    vm.scan(it)
                    navController.navigate(Routes.RESULT)
                },
                onHistory = { navController.navigate(Routes.HISTORY) },
                onLearn = { navController.navigate(Routes.LEARN) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.RESULT) {
            ResultScreen(vm.lastText, vm.lastResult) { navController.popBackStack() }
        }
        composable(Routes.HISTORY) {
            val scans by vm.history.collectAsState()
            HistoryScreen(
                scans = scans,
                onOpen = { navController.navigate(Routes.detail(it)) },
                onClearAll = { vm.clearAll() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            val scan by remember(id) { vm.scanById(id) }.collectAsState(initial = null)
            ScanDetailScreen(
                scan = scan,
                onSaveNote = { vm.updateNote(id, it) },
                onDelete = {
                    vm.delete(id)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.LEARN) {
            LearnScreen { navController.popBackStack() }
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                engine = vm.engine,
                alertsEnabled = vm.alertsEnabled,
                onEngineChange = { vm.changeEngine(it) },
                onAlertsChange = { vm.setAlerts(it) },
                onClearHistory = { vm.clearAll() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}