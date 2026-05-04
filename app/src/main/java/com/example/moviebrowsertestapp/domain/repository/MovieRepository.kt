package com.example.moviebrowsertestapp.domain.repository

import com.example.moviebrowsertestapp.domain.model.Movie
import com.example.moviebrowsertestapp.domain.model.MovieDetails
import kotlinx.coroutines.flow.Flow

interface MovieRepository {

    fun getMovies(): Flow<Result<List<Movie>>>

    fun getMovieDetails(id: Int): Flow<Result<MovieDetails>>

    fun getFavoriteMovies(): Flow<List<Movie>>

    suspend fun toggleFavorite(movie: Movie)

    suspend fun removeFavorite(id: Int)
}
