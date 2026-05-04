package com.example.moviebrowsertestapp.data.remote

import android.content.Context
import com.example.moviebrowsertestapp.data.remote.dto.MovieDetailsDto
import com.example.moviebrowsertestapp.data.remote.dto.MovieListItemDto
import com.example.moviebrowsertestapp.data.remote.dto.MovieListResponseDto
import com.example.moviebrowsertestapp.di.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads movie data from JSON files bundled in `app/src/main/assets/`.
 *
 * Layout:
 *  - assets/movies.json                     -> [MovieListResponseDto]
 *  - assets/movie_details/{id}.json         -> [MovieDetailsDto]
 *
 * The popular-movies list is parsed once and cached in memory; details files
 * are read on demand. JSON parsing happens on the IO dispatcher so the Compose
 * layer stays unblocked.
 */
@Singleton
class MockMovieDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : MovieRemoteDataSource {

    private val popularCacheLock = Mutex()
    @Volatile private var cachedPopular: List<MovieListItemDto>? = null

    override suspend fun getPopularMovies(): List<MovieListItemDto> = withContext(ioDispatcher) {
        cachedPopular ?: popularCacheLock.withLock {
            cachedPopular ?: loadPopular().also { cachedPopular = it }
        }
    }

    override suspend fun getMovieDetails(id: Int): MovieDetailsDto = withContext(ioDispatcher) {
        val path = "$DETAILS_DIR/$id.json"
        val payload = runCatching { readAsset(path) }
            .getOrElse { cause ->
                throw IllegalStateException(
                    "Mock movie details JSON not found at assets/$path",
                    cause
                )
            }
        json.decodeFromString(MovieDetailsDto.serializer(), payload)
    }

    private fun loadPopular(): List<MovieListItemDto> {
        val payload = readAsset(POPULAR_FILE)
        val response = json.decodeFromString(MovieListResponseDto.serializer(), payload)
        return response.results
    }

    private fun readAsset(path: String): String =
        try {
            context.assets.open(path).use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            }
        } catch (e: FileNotFoundException) {
            throw FileNotFoundException("Asset not found: $path").apply { initCause(e) }
        }

    private companion object {
        const val POPULAR_FILE = "movies.json"
        const val DETAILS_DIR = "movie_details"
    }
}
