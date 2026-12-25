package com.machinist.calculator.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.machinist.calculator.ui.screens.*

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Calculator : Screen("calculator", "Calculator", Icons.Filled.Calculate)
    object FeedsSpeeds : Screen("feeds_speeds", "Feeds & Speeds", Icons.Filled.Speed)
    object Threads : Screen("threads", "Threads", Icons.Filled.Settings)
    object BoltCircle : Screen("bolt_circle", "Bolt Circle", Icons.Filled.GridOn)
    object Triangle : Screen("triangle", "Triangle", Icons.Filled.ChangeHistory)
    object Tolerances : Screen("tolerances", "Tolerances", Icons.Filled.Straighten)
    object Reference : Screen("reference", "Reference", Icons.AutoMirrored.Filled.MenuBook)
}

val allScreens = listOf(
    Screen.Calculator,
    Screen.FeedsSpeeds,
    Screen.Threads,
    Screen.BoltCircle,
    Screen.Triangle,
    Screen.Tolerances,
    Screen.Reference
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachinistCalculatorApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                allScreens.take(5).forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title, maxLines = 1) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Calculator.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Calculator.route) { CalculatorScreen() }
            composable(Screen.FeedsSpeeds.route) { FeedsSpeedsScreen() }
            composable(Screen.Threads.route) { ThreadsScreen() }
            composable(Screen.BoltCircle.route) { BoltCircleScreen() }
            composable(Screen.Triangle.route) { TriangleScreen() }
            composable(Screen.Tolerances.route) { TolerancesScreen() }
            composable(Screen.Reference.route) { ReferenceScreen() }
        }
    }
}
