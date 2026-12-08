package com.scamshield.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.scamshield.app.ui.screens.HomeScreen
import com.scamshield.app.ui.screens.PlaceholderScreen
import com.scamshield.app.ui.screens.ResultScreen

@Composable
fun AppNav(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val vm: ScanViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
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
            PlaceholderScreen("History") { navController.popBackStack() }
        }
        composable(Routes.LEARN) {
            PlaceholderScreen("Learn about scams") { navController.popBackStack() }
        }
        composable(Routes.SETTINGS) {
            PlaceholderScreen("Settings") { navController.popBackStack() }
        }
    }
}