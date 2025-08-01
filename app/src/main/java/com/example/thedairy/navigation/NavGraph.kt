package com.example.thedairy.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.thedairy.ui.screens.SplashScreen
import com.example.thedairy.ui.screens.LoginScreen
import com.example.thedairy.ui.screens.SignUpScreen
import com.example.thedairy.ui.screens.SignInScreen
import com.example.thedairy.ui.screens.HomeScreen
import com.example.thedairy.ui.screens.AdminDashboard
import com.example.thedairy.ui.screens.UserDashboard

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object SignIn : Screen("signin")
    object Home : Screen("home")
    object AdminDashboard : Screen("admin_dashboard")
    object UserDashboard : Screen("user_dashboard")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        
        composable(Screen.SignUp.route) {
            SignUpScreen(navController)
        }
        
        composable(Screen.SignIn.route) {
            SignInScreen(navController)
        }
        
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        
        composable(Screen.AdminDashboard.route) {
            AdminDashboard(navController)
        }
        
        composable(
            route = Screen.UserDashboard.route + "?tab={tab}",
            arguments = listOf(
                navArgument("tab") {
                    type = androidx.navigation.NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val tab = backStackEntry.arguments?.getInt("tab") ?: 0
            UserDashboard(navController, initialTab = tab)
        }
    }
} 