package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.ui.components.AppleBottomNavBar
import com.example.ui.screens.*
import com.example.ui.viewmodel.IdeaVaultViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: IdeaVaultViewModel,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    val lastDeletedIdea by viewModel.lastDeletedIdea.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(lastDeletedIdea) {
        if (lastDeletedIdea != null) {
            coroutineScope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "'${lastDeletedIdea?.title}' moved to trash",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoDeleteIdea()
                }
            }
        }
    }

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Ideas.route,
        Screen.Tasks.route,
        Screen.Profile.route
    ) || (currentRoute?.startsWith("ideas?") == true)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppleBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (route == Screen.Home.route) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onCreateIdea = {
                        navController.navigate(Screen.CreateIdea.createRoute())
                    }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToIdeas = { category ->
                        navController.navigate(Screen.Ideas.createRoute(category = category))
                    },
                    onNavigateToIdeaDetail = { ideaId ->
                        navController.navigate(Screen.IdeaDetails.createRoute(ideaId))
                    },
                    onNavigateToCreateIdea = {
                        navController.navigate(Screen.CreateIdea.createRoute())
                    },
                    onNavigateToTasks = {
                        navController.navigate(Screen.Tasks.route)
                    },
                    onNavigateToStats = {
                        navController.navigate(Screen.Statistics.route)
                    }
                )
            }

            composable(
                route = Screen.Ideas.route,
                arguments = listOf(
                    navArgument("category") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("status") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("favoriteOnly") { type = NavType.BoolType; defaultValue = false }
                )
            ) { backStackEntry ->
                val category = backStackEntry.arguments?.getString("category")
                val status = backStackEntry.arguments?.getString("status")
                val favoriteOnly = backStackEntry.arguments?.getBoolean("favoriteOnly") ?: false

                IdeasScreen(
                    viewModel = viewModel,
                    initialCategory = category,
                    initialStatus = status,
                    initialFavoriteOnly = favoriteOnly,
                    onNavigateToIdeaDetail = { ideaId ->
                        navController.navigate(Screen.IdeaDetails.createRoute(ideaId))
                    },
                    onNavigateToCreateIdea = { ideaId ->
                        navController.navigate(Screen.CreateIdea.createRoute(ideaId))
                    }
                )
            }

            composable(
                route = Screen.CreateIdea.route,
                arguments = listOf(
                    navArgument("ideaId") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { backStackEntry ->
                val ideaId = backStackEntry.arguments?.getLong("ideaId")
                CreateEditIdeaScreen(
                    viewModel = viewModel,
                    ideaId = if (ideaId != null && ideaId > 0) ideaId else null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.IdeaDetails.route,
                arguments = listOf(
                    navArgument("ideaId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val ideaId = backStackEntry.arguments?.getLong("ideaId") ?: 0L
                IdeaDetailsScreen(
                    viewModel = viewModel,
                    ideaId = ideaId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { editId ->
                        navController.navigate(Screen.CreateIdea.createRoute(editId))
                    }
                )
            }

            composable(Screen.Tasks.route) {
                TasksScreen(
                    viewModel = viewModel
                )
            }

            composable(Screen.Statistics.route) {
                StatisticsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateToRecycleBin = {
                        navController.navigate(Screen.RecycleBin.route)
                    },
                    onNavigateToActivityCalendar = {
                        navController.navigate(Screen.ActivityCalendar.route)
                    }
                )
            }

            composable(Screen.RecycleBin.route) {
                RecycleBinScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ActivityCalendar.route) {
                ActivityCalendarScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToIdeaDetail = { ideaId ->
                        navController.navigate(Screen.IdeaDetails.createRoute(ideaId))
                    }
                )
            }
        }
    }
}
