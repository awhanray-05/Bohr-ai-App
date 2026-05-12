package com.example.bohr_ai.ui.navigation

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bohr_ai.ui.AppViewModel
import com.example.bohr_ai.ui.screens.achievements.AchievementsScreen
import com.example.bohr_ai.ui.screens.dashboard.DashboardScreen
import com.example.bohr_ai.ui.screens.leaderboard.LeaderboardScreen
import com.example.bohr_ai.ui.screens.rewards.RewardsScreen
import com.example.bohr_ai.ui.screens.settings.SettingsScreen
import com.example.bohr_ai.ui.screens.auth.LoginScreen
import com.example.bohr_ai.ui.screens.auth.SignUpScreen
import androidx.compose.runtime.collectAsState

@Composable
fun MainNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val appViewModel: AppViewModel = hiltViewModel()
    val authState by appViewModel.authState.collectAsState()
    val context = LocalContext.current
    var wasAuthenticated by remember { mutableStateOf(false) }
    val stateHolder = rememberSaveableStateHolder()
    val tabs = remember { BottomNavItem.defaultItems() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    LaunchedEffect(authState) {
        Log.d("BohrAI", "Auth state in nav: $authState")
        when (authState) {
            is AppViewModel.AuthState.Authenticated -> {
                wasAuthenticated = true
                navController.navigate("dashboard") {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
            is AppViewModel.AuthState.Unauthenticated -> {
                if (!wasAuthenticated) {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            is AppViewModel.AuthState.Loading -> Unit
        }
    }

    if (authState is AppViewModel.AuthState.Loading && !wasAuthenticated) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController = navController, items = tabs)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(padding)
        ) {
            composable("login") {
                LoginScreen(
                    onNavigateToSignUp = { navController.navigate("signup") },
                    onSignedIn = {
                        navController.navigate(BottomNavItem.Dashboard.route) {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }
            composable("signup") {
                SignUpScreen(
                    onSignedUp = {
                        navController.navigate(BottomNavItem.Dashboard.route) {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }
            composable(BottomNavItem.Dashboard.route) {
                stateHolder.SaveableStateProvider(BottomNavItem.Dashboard.route) {
                    DashboardScreen(
                        onOpenWebApp = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://bohr-ai.com"))
                            context.startActivity(intent)
                        }
                    )
                }
            }
            composable(BottomNavItem.Leaderboard.route) {
                stateHolder.SaveableStateProvider(BottomNavItem.Leaderboard.route) {
                    LeaderboardScreen()
                }
            }
            composable(BottomNavItem.Achievements.route) {
                stateHolder.SaveableStateProvider(BottomNavItem.Achievements.route) {
                    AchievementsScreen()
                }
            }
            composable(BottomNavItem.Rewards.route) {
                stateHolder.SaveableStateProvider(BottomNavItem.Rewards.route) {
                    RewardsScreen()
                }
            }
            composable(BottomNavItem.Settings.route) {
                stateHolder.SaveableStateProvider(BottomNavItem.Settings.route) {
                    SettingsScreen()
                }
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    navController: NavHostController,
    items: List<BottomNavItem>
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { item.icon() },
                label = { Text(item.label) }
            )
        }
    }
}

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
) {
    data object Dashboard : BottomNavItem(
        route = "dashboard",
        label = "Dashboard",
        icon = { androidx.compose.material3.Icon(Icons.Filled.Home, contentDescription = null) }
    )

    data object Leaderboard : BottomNavItem(
        route = "leaderboard",
        label = "Leaderboard",
        icon = { androidx.compose.material3.Icon(Icons.Filled.Leaderboard, contentDescription = null) }
    )

    data object Achievements : BottomNavItem(
        route = "achievements",
        label = "Achievements",
        icon = { androidx.compose.material3.Icon(Icons.Filled.EmojiEvents, contentDescription = null) }
    )

    data object Rewards : BottomNavItem(
        route = "rewards",
        label = "Rewards",
        icon = { androidx.compose.material3.Icon(Icons.Filled.CardGiftcard, contentDescription = null) }
    )

    data object Settings : BottomNavItem(
        route = "settings",
        label = "Settings",
        icon = { androidx.compose.material3.Icon(Icons.Filled.Settings, contentDescription = null) }
    )

    companion object {
        fun defaultItems(): List<BottomNavItem> = listOf(
            Dashboard,
            Leaderboard,
            Achievements,
            Rewards,
            Settings
        )
    }
}
