package com.example.moviebrowsertestapp.di

import android.content.Context
import androidx.room.Room
import com.example.moviebrowsertestapp.data.local.FavoritesDao
import com.example.moviebrowsertestapp.data.local.FavoritesDatabase
import com.example.moviebrowsertestapp.data.remote.MockMovieDataSource
import com.example.moviebrowsertestapp.data.remote.MovieRemoteDataSource
import com.example.moviebrowsertestapp.data.repository.MovieRepositoryImpl
import com.example.moviebrowsertestapp.domain.repository.MovieRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideFavoritesDatabase(
        @ApplicationContext context: Context
    ): FavoritesDatabase = Room.databaseBuilder(
        context,
        FavoritesDatabase::class.java,
        FavoritesDatabase.DATABASE_NAME
    )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    fun provideFavoritesDao(database: FavoritesDatabase): FavoritesDao =
        database.favoritesDao()

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository

    @Binds
    @Singleton
    abstract fun bindMovieRemoteDataSource(
        impl: MockMovieDataSource
    ): MovieRemoteDataSource
}
