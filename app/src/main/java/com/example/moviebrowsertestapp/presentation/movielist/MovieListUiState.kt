package com.example.moviebrowsertestapp.presentation.movielist

import com.example.moviebrowsertestapp.domain.model.Movie

data class MovieListUiState(
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList(),
    val hasError: Boolean = false,
    val errorMessage: String? = null
)
