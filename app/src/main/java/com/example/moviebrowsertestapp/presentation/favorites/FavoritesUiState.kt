package com.example.moviebrowsertestapp.presentation.favorites

import com.example.moviebrowsertestapp.domain.model.Movie

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val favorites: List<Movie> = emptyList()
)
