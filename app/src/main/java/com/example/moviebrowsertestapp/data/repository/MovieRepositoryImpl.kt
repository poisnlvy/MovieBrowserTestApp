package com.example.moviebrowsertestapp.data.repository

import com.example.moviebrowsertestapp.data.local.FavoritesDao
import com.example.moviebrowsertestapp.data.mapper.toDomain
import com.example.moviebrowsertestapp.data.mapper.toFavoriteEntity
import com.example.moviebrowsertestapp.data.remote.MovieRemoteDataSource
import com.example.moviebrowsertestapp.di.IoDispatcher
import com.example.moviebrowsertestapp.domain.model.Movie
import com.example.moviebrowsertestapp.domain.model.MovieDetails
import com.example.moviebrowsertestapp.domain.repository.MovieRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepositoryImpl @Inject constructor(
    private val remoteDataSource: MovieRemoteDataSource,
    private val favoritesDao: FavoritesDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : MovieRepository {

    override fun getMovies(): Flow<Result<List<Movie>>> {
        val networkFlow = flow { emit(Result.success(remoteDataSource.getPopularMovies())) }
            .catch { throwable -> emit(Result.failure(throwable)) }
            .flowOn(ioDispatcher)

        return combine(networkFlow, favoritesDao.observeIds()) { result, favoriteIds ->
            result.map { dtos ->
                val favoriteSet = favoriteIds.toHashSet()
                dtos.map { dto -> dto.toDomain(isFavorite = dto.id in favoriteSet) }
            }
        }
    }

    override fun getMovieDetails(id: Int): Flow<Result<MovieDetails>> {
        val networkFlow = flow { emit(Result.success(remoteDataSource.getMovieDetails(id))) }
            .catch { throwable -> emit(Result.failure(throwable)) }
            .flowOn(ioDispatcher)

        return combine(networkFlow, favoritesDao.observeIds()) { result, favoriteIds ->
            result.map { dto -> dto.toDomain(isFavorite = id in favoriteIds) }
        }
    }

    override fun getFavoriteMovies(): Flow<List<Movie>> =
        favoritesDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun toggleFavorite(movie: Movie) = withContext(ioDispatcher) {
        if (favoritesDao.exists(movie.id)) {
            favoritesDao.deleteById(movie.id)
        } else {
            favoritesDao.upsert(movie.toFavoriteEntity())
        }
    }

    override suspend fun removeFavorite(id: Int) = withContext(ioDispatcher) {
        favoritesDao.deleteById(id)
    }
}
