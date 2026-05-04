package com.example.moviebrowsertestapp.domain.usecase

import com.example.moviebrowsertestapp.domain.repository.MovieRepository
import javax.inject.Inject

class RemoveFavoriteUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(id: Int) {
        repository.removeFavorite(id)
    }
}
