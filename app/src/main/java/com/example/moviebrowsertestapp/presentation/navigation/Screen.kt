package com.example.moviebrowsertestapp.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Movie
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.moviebrowsertestapp.R

const val NAV_ARG_MOVIE_ID: String = "movieId"

sealed class Screen(val route: String) {

    data object MovieList : Screen("movies")

    data object Favorites : Screen("favorites")

    data object MovieDetails : Screen("movies/{$NAV_ARG_MOVIE_ID}") {
        fun createRoute(movieId: Int): String = "movies/$movieId"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    @StringRes val labelRes: Int
)

val bottomNavItems: List<BottomNavItem> = listOf(
    BottomNavItem(Screen.MovieList, Icons.Filled.Movie, R.string.tab_movies),
    BottomNavItem(Screen.Favorites, Icons.Filled.Favorite, R.string.tab_favorites),
)
