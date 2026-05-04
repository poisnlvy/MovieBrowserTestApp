package com.example.moviebrowsertestapp.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String,
    val releaseDate: String,
    val isFavorite: Boolean
)

fun Movie.releaseYear(): String {
    val year = releaseDate.substringBefore('-', missingDelimiterValue = "")
    return year.takeIf { it.length == 4 && it.all(Char::isDigit) } ?: ""
}
