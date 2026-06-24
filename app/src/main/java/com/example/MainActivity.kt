package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.repository.AuthRepositoryImpl
import com.example.domain.usecase.LoginUseCase
import com.example.ui.dashboard.AdminDashboardScreen
import com.example.ui.dashboard.PlaceholderDashboardScreen
import com.example.ui.login.LoginScreen
import com.example.ui.login.LoginViewModel
import com.example.ui.login.LoginViewModelFactory
import com.example.ui.navigation.AdminDashboardRoute
import com.example.ui.navigation.LoginRoute
import com.example.ui.navigation.PlaceholderDashboardRoute
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Clean Architecture - Direct Manual Dependency Injection
        val authRepository = AuthRepositoryImpl()
        val loginUseCase = LoginUseCase(authRepository)
        val loginViewModelFactory = LoginViewModelFactory(loginUseCase)

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Instantiating parent-scoped ViewModel to preserve states through login
                    val loginViewModel: LoginViewModel = viewModel(factory = loginViewModelFactory)

                    NavHost(
                        navController = navController,
                        startDestination = LoginRoute
                    ) {
                        // 1. Secure Login Route
                        composable<LoginRoute> {
                            LoginScreen(
                                viewModel = loginViewModel,
                                onNavigateToAdminDashboard = { user ->
                                    navController.navigate(
                                        AdminDashboardRoute(
                                            username = user.username,
                                            fullName = user.fullName,
                                            email = user.email
                                        )
                                    ) {
                                        // Pop the login screen off the backstack upon success
                                        popUpTo(LoginRoute) { inclusive = true }
                                    }
                                },
                                onNavigateToOtherDashboard = { role, username, fullName ->
                                    navController.navigate(
                                        PlaceholderDashboardRoute(
                                            roleDisplayName = role.displayName,
                                            username = username,
                                            fullName = fullName
                                        )
                                    ) {
                                        popUpTo(LoginRoute) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. High-fidelity Admin Dashboard Route
                        composable<AdminDashboardRoute> { backStackEntry ->
                            val route: AdminDashboardRoute = backStackEntry.toRoute()
                            AdminDashboardScreen(
                                username = route.username,
                                fullName = route.fullName,
                                email = route.email,
                                onLogout = {
                                    // Pop everything back to login cleanly
                                    navController.navigate(LoginRoute) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 3. Status roadmaps for non-admin placeholder routes
                        composable<PlaceholderDashboardRoute> { backStackEntry ->
                            val route: PlaceholderDashboardRoute = backStackEntry.toRoute()
                            PlaceholderDashboardScreen(
                                roleDisplayName = route.roleDisplayName,
                                username = route.username,
                                fullName = route.fullName,
                                onLogout = {
                                    navController.navigate(LoginRoute) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
