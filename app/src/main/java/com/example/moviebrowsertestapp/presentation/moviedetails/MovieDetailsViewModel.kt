package com.example.moviebrowsertestapp.presentation.moviedetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviebrowsertestapp.domain.usecase.GetMovieDetailsUseCase
import com.example.moviebrowsertestapp.domain.usecase.ToggleFavoriteUseCase
import com.example.moviebrowsertestapp.presentation.navigation.NAV_ARG_MOVIE_ID
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetailsUseCase: GetMovieDetailsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle[NAV_ARG_MOVIE_ID])

    private val _uiState = MutableStateFlow(MovieDetailsUiState())
    val uiState: StateFlow<MovieDetailsUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        observeMovie()
    }

    fun onToggleFavorite() {
        val movie = _uiState.value.details?.movie ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase(movie)
        }
    }

    fun onRetry() {
        _uiState.update { it.copy(isLoading = true, hasError = false, errorMessage = null) }
        observeMovie()
    }

    private fun observeMovie() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            getMovieDetailsUseCase(movieId).collect { result ->
                result
                    .onSuccess { details ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                details = details,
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
