package com.example.moviebrowsertestapp.presentation.movielist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviebrowsertestapp.domain.model.Movie
import com.example.moviebrowsertestapp.domain.usecase.GetMoviesUseCase
import com.example.moviebrowsertestapp.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieListViewModel @Inject constructor(
    private val getMoviesUseCase: GetMoviesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MovieListUiState())
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        observeMovies()
    }

    fun onToggleFavorite(movie: Movie) {
        viewModelScope.launch {
            toggleFavoriteUseCase(movie)
        }
    }

    fun onRetry() {
        _uiState.update { it.copy(isLoading = true, hasError = false, errorMessage = null) }
        observeMovies()
    }

    private fun observeMovies() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            getMoviesUseCase().collect { result ->
                result
                    .onSuccess { movies ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                movies = movies,
                                hasError = false,
                                errorMessage = null
                            )
                        }
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                hasError = true,
                                errorMessage = throwable.message
                            )
                        }
                    }
            }
        }
    }
}
