package com.example.moviebrowsertestapp.data.mapper

import com.example.moviebrowsertestapp.data.local.FavoriteMovieEntity
import com.example.moviebrowsertestapp.data.remote.dto.MovieDetailsDto
import com.example.moviebrowsertestapp.data.remote.dto.MovieListItemDto
import com.example.moviebrowsertestapp.domain.model.Movie
import com.example.moviebrowsertestapp.domain.model.MovieDetails

/**
 * Public TMDB image CDN. We keep using it because mock posters reference TMDB
 * image paths (it serves images with no API key required). If the JSON ever
 * starts carrying absolute URLs from another host, [imageUrl] returns them
 * unchanged.
 */
private const val IMAGE_CDN_BASE = "https://image.tmdb.org/t/p/"
private const val POSTER_SIZE = "w500"
private const val BACKDROP_SIZE = "w1280"

private fun imageUrl(path: String?, size: String): String? {
    if (path.isNullOrBlank()) return null
    if (path.startsWith("http://", ignoreCase = true) ||
        path.startsWith("https://", ignoreCase = true)
    ) {
        return path
    }
    return "$IMAGE_CDN_BASE$size$path"
}

private fun posterUrl(path: String?): String = imageUrl(path, POSTER_SIZE).orEmpty()

private fun backdropUrl(path: String?): String? = imageUrl(path, BACKDROP_SIZE)

fun MovieListItemDto.toDomain(isFavorite: Boolean): Movie = Movie(
    id = id,
    title = title,
    overview = overview,
    posterUrl = posterUrl(posterPath),
    releaseDate = releaseDate,
    isFavorite = isFavorite
)

fun MovieDetailsDto.toDomain(isFavorite: Boolean): MovieDetails {
    val baseMovie = Movie(
        id = id,
        title = title,
        overview = overview,
        posterUrl = posterUrl(posterPath),
        releaseDate = releaseDate,
        isFavorite = isFavorite
    )
    return MovieDetails(
        movie = baseMovie,
        tagline = tagline?.takeIf { it.isNotBlank() },
        runtimeMinutes = runtimeMinutes,
        genres = genres.map { it.name },
        voteAverage = voteAverage,
        voteCount = voteCount,
        backdropUrl = backdropUrl(backdropPath)
    )
}

fun FavoriteMovieEntity.toDomain(): Movie = Movie(
    id = id,
    title = title,
    overview = overview,
    posterUrl = posterUrl,
    releaseDate = releaseDate,
    isFavorite = true
)

fun Movie.toFavoriteEntity(): FavoriteMovieEntity = FavoriteMovieEntity(
    id = id,
    title = title,
    overview = overview,
    posterUrl = posterUrl,
    releaseDate = releaseDate
)
