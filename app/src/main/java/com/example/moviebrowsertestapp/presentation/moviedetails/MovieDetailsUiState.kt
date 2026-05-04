package com.example.moviebrowsertestapp.presentation.moviedetails

import com.example.moviebrowsertestapp.domain.model.MovieDetails

data class MovieDetailsUiState(
    val isLoading: Boolean = true,
    val details: MovieDetails? = null,
    val hasError: Boolean = false,
    val errorMessage: String? = null
)
