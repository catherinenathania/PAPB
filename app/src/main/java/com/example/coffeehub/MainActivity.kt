package com.example.coffeehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.coffeehub.ui.theme.*
import com.example.coffeehub.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val viewModel: MainViewModel = viewModel()

            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            // Bottom Bar hanya muncul di halaman utama User
            val showBottomBar = currentRoute in listOf("home", "orders", "history")

            Scaffold(
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar {
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Home, "Home") },
                                label = { Text("Home") },
                                selected = currentRoute == "home",
                                onClick = { navController.navigate("home") { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.List, "Order") },
                                label = { Text("Order") },
                                selected = currentRoute == "orders",
                                onClick = { navController.navigate("orders") { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.History, "History") },
                                label = { Text("History") },
                                selected = currentRoute == "history",
                                onClick = { navController.navigate("history") { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = "login",
                    modifier = Modifier.padding(innerPadding)
                ) {
                    // 1. LOGIN
                    composable("login") {
                        LoginScreen(viewModel) { role ->
                            if (role == "admin") {
                                navController.navigate("admin") { popUpTo("login") { inclusive = true } }
                            } else {
                                navController.navigate("home") { popUpTo("login") { inclusive = true } }
                            }
                        }
                    }

                    // 2. USER FLOW
                    composable("home") {
                        UserHomeScreen(
                            viewModel,
                            onShopClick = { navController.navigate("detail") },
                            onLogout = {
                                viewModel.logout()
                                navController.navigate("login") { popUpTo(0) }
                            }
                        )
                    }

                    composable("detail") {
                        ShopDetailScreen(
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() }, // Logic Back Button
                            onCheckoutClick = { navController.navigate("orders") { popUpTo("home") } }
                        )
                    }

                    composable("orders") {
                        OrderListScreen(viewModel) { orderId ->
                            navController.navigate("review/$orderId")
                        }
                    }

                    composable("history") {
                        HistoryScreen(viewModel)
                    }

                    composable("review/{orderId}") { backStackEntry ->
                        val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                        ReviewScreen(
                            orderId = orderId,
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() } // Logic Back Button
                        )
                    }

                    // 3. ADMIN FLOW
                    composable("admin") {
                        AdminDashboardScreen(viewModel) {
                            viewModel.logout()
                            navController.navigate("login") { popUpTo(0) }
                        }
                    }
                }
            }
        }
    }
}