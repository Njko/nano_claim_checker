package com.constatvalidator.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.constatvalidator.ui.home.HomeScreen
import com.constatvalidator.ui.result.ResultScreen
import com.constatvalidator.ui.demo.DemoScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Result : Screen("result")
    object Demo : Screen("demo")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToResult = { navController.navigate(Screen.Result.route) },
                onNavigateToDemo = { navController.navigate(Screen.Demo.route) }
            )
        }
        composable(Screen.Result.route) {
            ResultScreen(
                onRescan = { navController.popBackStack() }
            )
        }
        composable(Screen.Demo.route) {
            DemoScreen(
                onNavigateToResult = { navController.navigate(Screen.Result.route) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
