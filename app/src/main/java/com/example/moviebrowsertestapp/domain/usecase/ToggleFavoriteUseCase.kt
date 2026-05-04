package com.example.moviebrowsertestapp.domain.usecase

import com.example.moviebrowsertestapp.domain.model.Movie
import com.example.moviebrowsertestapp.domain.repository.MovieRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(movie: Movie) {
        repository.toggleFavorite(movie)
    }
}
