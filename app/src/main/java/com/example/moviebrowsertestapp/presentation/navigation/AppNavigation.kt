package com.example.moviebrowsertestapp.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moviebrowsertestapp.presentation.favorites.FavoritesScreen
import com.example.moviebrowsertestapp.presentation.moviedetails.MovieDetailsScreen
import com.example.moviebrowsertestapp.presentation.movielist.MovieListScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in setOf(Screen.MovieList.route, Screen.Favorites.route)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (selected) return@NavigationBarItem
                                backStackEntry?.ifResumed {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.MovieList.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.MovieList.route) { entry ->
                MovieListScreen(
                    onMovieClick = { movieId ->
                        entry.ifResumed {
                            navController.navigate(Screen.MovieDetails.createRoute(movieId))
                        }
                    }
                )
            }
            composable(Screen.Favorites.route) { entry ->
                FavoritesScreen(
                    onMovieClick = { movieId ->
                        entry.ifResumed {
                            navController.navigate(Screen.MovieDetails.createRoute(movieId))
                        }
                    }
                )
            }
            composable(
                route = Screen.MovieDetails.route,
                arguments = listOf(
                    navArgument(NAV_ARG_MOVIE_ID) { type = NavType.IntType }
                )
            ) { entry ->
                MovieDetailsScreen(
                    onBack = {
                        entry.ifResumed { navController.popBackStack() }
                    }
                )
            }
        }
    }
}
