package com.example.moviebrowsertestapp.domain.usecase

import com.example.moviebrowsertestapp.domain.model.MovieDetails
import com.example.moviebrowsertestapp.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieDetailsUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(id: Int): Flow<Result<MovieDetails>> = repository.getMovieDetails(id)
}
