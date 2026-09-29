package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log


import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

import androidx.core.content.ContextCompat

import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.local.UserSessionDataStore

import com.example.data.repository.SupplierProfile
import com.example.data.repository.SupplierStore

import android.content.Intent
import com.example.domain.model.User
import com.example.firebase.FcmTokenManager
import com.example.firebase.SoundManager

import com.example.ui.dashboard.AdminDashboardScreen
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.dashboard.DashboardViewModelFactory

import com.example.ui.login.LoginScreen
import com.example.ui.login.LoginViewModel
import com.example.ui.login.LoginViewModelFactory

import com.example.ui.navigation.AdminDashboardRoute
import com.example.ui.navigation.LoginRoute

import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Stop custom notification sound when user opens the app
        SoundManager.stopSound()

        enableEdgeToEdge()

        // Clean Architecture - Manual Dependency Injection
        val appContainer =
            (application as SupplierApplication).container

        val loginViewModelFactory =
            LoginViewModelFactory(
                appContainer.loginUseCase
            )

        val dashboardViewModelFactory =
            DashboardViewModelFactory(
                getProductsUseCase =
                    appContainer.getProductsUseCase,

                refreshProductsUseCase =
                    appContainer.refreshProductsUseCase,

                addProductUseCase =
                    appContainer.addProductUseCase,

                getPurchaseOrdersUseCase =
                    appContainer.getPurchaseOrdersUseCase,

                refreshPurchaseOrdersUseCase =
                    appContainer.refreshPurchaseOrdersUseCase,

                getSupplierProfileUseCase =
                    appContainer.getSupplierProfileUseCase,

                uploadChallanUseCase =
                    appContainer.uploadChallanUseCase,

                acceptOrderUseCase =
                    appContainer.acceptOrderUseCase,

                dispatchOrderUseCase =
                    appContainer.dispatchOrderUseCase,

                generateBillUseCase =
                    appContainer.generateBillUseCase,

                updateSupplierProfileUseCase =
                    appContainer.updateSupplierProfileUseCase,

                getSupplierTimelineUseCase =
                    appContainer.getSupplierTimelineUseCase,

                updateStockUseCase =
                    appContainer.updateStockUseCase
            )

        setContent {

            MyApplicationTheme {

                /*
                 * Check existing login session.
                 */
                SessionGate(
                    loginUseCase =
                        appContainer.loginUseCase,

                    loginViewModelFactory =
                        loginViewModelFactory,

                    dashboardViewModelFactory =
                        dashboardViewModelFactory
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        SoundManager.stopSound()
    }

    override fun onResume() {
        super.onResume()
        SoundManager.stopSound()
    }
}


@Composable
private fun SessionGate(
    loginUseCase: com.example.domain.usecase.LoginUseCase,
    loginViewModelFactory: LoginViewModelFactory,
    dashboardViewModelFactory: DashboardViewModelFactory
) {

    val context = LocalContext.current
    /*
     * null = session not checked yet
     * User = logged-in user
     * No user = login required
     */
    var currentUser by remember {
        mutableStateOf<User?>(null)
    }

    var sessionChecked by remember {
        mutableStateOf(false)
    }

    /*
     * Check the saved user only once when MainActivity starts.
     */
    LaunchedEffect(Unit) {

        val user =
            loginUseCase
                .getCurrentUser()
                .first()

        currentUser = user

        /*
         * Preserve the initialization that was
         * previously being done in LoginViewModel.
         */
        user?.let { loggedInUser ->

            SupplierStore.setCurrentSupplierId(
                loggedInUser.id
            )

            SupplierStore.updateProfile(
                SupplierProfile(
                    companyName =
                        loggedInUser.fullName,

                    gstNumber =
                        "GSTIN-27AABCP1234F1Z5",

                    contactPerson =
                        loggedInUser.fullName,

                    phone =
                        loggedInUser.phoneNumber,

                    email =
                        loggedInUser.email,

                    address =
                        loggedInUser.address,

                    bankName =
                        loggedInUser.bankName,

                    bankAccount =
                        loggedInUser.bankAccount,

                    bankIfsc =
                        loggedInUser.bankIfsc
                )
            )
        }

        sessionChecked = true
    }

    /*
     * Don't show Login/Dashboard until we know
     * whether a session exists.
     */
    if (!sessionChecked) {

        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { paddingValues ->

            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }
        }

        return
    }


    /*
     * Create the ViewModels once the session is known.
     */
    val loginViewModel: LoginViewModel =
        viewModel(
            factory = loginViewModelFactory
        )

    val dashboardViewModel: DashboardViewModel =
        viewModel(
            factory = dashboardViewModelFactory
        )


    val navController =
        rememberNavController()


    /*
     * IMPORTANT:
     *
     * Existing user -> Dashboard
     * No user       -> Login
     */
    val startDestination =
        if (currentUser != null) {

            AdminDashboardRoute(
                username =
                    currentUser!!.username,

                fullName =
                    currentUser!!.fullName,

                email =
                    currentUser!!.email
            )

        } else {

            LoginRoute
        }


    RequestNotificationPermission()


    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        NavHost(
            navController = navController,

            startDestination =
                startDestination
        ) {

            /*
             * LOGIN
             */
            composable<LoginRoute> {

                LoginScreen(
                    viewModel =
                        loginViewModel,

                    onNavigateToAdminDashboard = { user ->


                        navController.navigate(
                            AdminDashboardRoute(
                                username =
                                    user.username,

                                fullName =
                                    user.fullName,

                                email =
                                    user.email
                            )
                        ) {


                            popUpTo(LoginRoute) {
                                inclusive = true
                            }
                        }
                    }
                )
            }


            /*
             * DASHBOARD
             */
            composable<AdminDashboardRoute> { backStackEntry ->

                val route:
                        AdminDashboardRoute =
                    backStackEntry.toRoute()

                AdminDashboardScreen(
                    viewModel =
                        dashboardViewModel,

                    username =
                        route.username,

                    fullName =
                        route.fullName,

                    email =
                        route.email,

                    onLogout = {

                        CoroutineScope(Dispatchers.Main).launch {
                            FcmTokenManager.deleteToken(
                                onSuccess = {
                                    Log.d("FCM", "FCM token deleted on logout")
                                },
                                onFailure = { exception ->
                                    Log.e(
                                        "FCM",
                                        "Failed to delete FCM token on logout",
                                        exception
                                    )
                                }
                            )

                            val userSessionDataStore =
                                UserSessionDataStore(context)

                            userSessionDataStore.clearUser()

                            navController.navigate(
                                LoginRoute
                            ) {

                                popUpTo(0) {
                                    inclusive = true
                                }
                            }
                        }

                    }
                )
            }
        }
    }
}


@Composable
fun RequestNotificationPermission() {

    if (
        Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.TIRAMISU
    ) {

        val context =
            LocalContext.current

        val permissionLauncher =
            rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted ->

                if (isGranted) {

                    Log.d(
                        "FCM",
                        "Notification permission granted"
                    )

                } else {

                    Log.d(
                        "FCM",
                        "Notification permission denied"
                    )
                }
            }

        LaunchedEffect(Unit) {

            val permission =
                Manifest.permission.POST_NOTIFICATIONS

            if (
                ContextCompat.checkSelfPermission(
                    context,
                    permission
                ) !=
                PackageManager.PERMISSION_GRANTED
            ) {

                permissionLauncher.launch(
                    permission
                )
            }
        }
    }
}