package com.example.moviebrowsertestapp.domain.usecase

import com.example.moviebrowsertestapp.domain.model.Movie
import com.example.moviebrowsertestapp.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoriteMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(): Flow<List<Movie>> = repository.getFavoriteMovies()
}
