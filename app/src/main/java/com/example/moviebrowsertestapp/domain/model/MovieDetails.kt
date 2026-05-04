package com.example.moviebrowsertestapp.domain.model

data class MovieDetails(
    val movie: Movie,
    val tagline: String?,
    val runtimeMinutes: Int?,
    val genres: List<String>,
    val voteAverage: Double,
    val voteCount: Int,
    val backdropUrl: String?
)

fun MovieDetails.formattedRuntime(): String? {
    val minutes = runtimeMinutes?.takeIf { it > 0 } ?: return null
    val hours = minutes / 60
    val mins = minutes % 60
    return when {
        hours == 0 -> "${mins}m"
        mins == 0 -> "${hours}h"
        else -> "${hours}h ${mins}m"
    }
}
