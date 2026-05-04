package com.example.moviebrowsertestapp.data.remote

import com.example.moviebrowsertestapp.data.remote.dto.MovieDetailsDto
import com.example.moviebrowsertestapp.data.remote.dto.MovieListItemDto

/**
 * Abstraction over the source of movie data. The repository does not care
 * which implementation is bound by Hilt; today it reads from bundled mock
 * JSON in app assets.
 */
interface MovieRemoteDataSource {

    suspend fun getPopularMovies(): List<MovieListItemDto>

    suspend fun getMovieDetails(id: Int): MovieDetailsDto
}
