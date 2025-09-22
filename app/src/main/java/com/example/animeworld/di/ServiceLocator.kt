package com.example.animeworld.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.animeworld.data.Repository
import com.example.animeworld.data.local.AppDatabase
import com.example.animeworld.data.local.SettingsRepository
import com.example.animeworld.data.remote.JikanApiService
import com.example.animeworld.ui.detail.AnimeDetailViewModel
import com.example.animeworld.ui.list.AnimeListViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object ServiceLocator {

    @Volatile private var repositoryInstance: Repository? = null
    @Volatile private var dbInstance: AppDatabase? = null
    @Volatile private var settingsInstance: SettingsRepository? = null

    private fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private fun provideMoshi(): Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private fun provideRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(JikanApiService.BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create(provideMoshi()))
        .client(provideOkHttp())
        .build()

    private fun provideApi(): JikanApiService = provideRetrofit().create(JikanApiService::class.java)

    private fun provideDb(context: Context): AppDatabase =
        dbInstance ?: synchronized(this) {
            dbInstance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "anime.db").build()
                .also { dbInstance = it }
        }

    fun provideRepository(context: Context): Repository =
        repositoryInstance ?: synchronized(this) {
            repositoryInstance ?: Repository(
                api = provideApi(),
                dao = provideDb(context).animeDao()
            ).also { repositoryInstance = it }
        }

    fun provideSettings(context: Context): SettingsRepository =
        settingsInstance ?: synchronized(this) {
            settingsInstance ?: SettingsRepository(context.applicationContext).also { settingsInstance = it }
        }

    fun provideAnimeListViewModelFactory(context: Context): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return AnimeListViewModel(provideRepository(context)) as T
            }
        }

    fun provideAnimeDetailViewModelFactory(context: Context, id: Int): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return AnimeDetailViewModel(id, provideRepository(context)) as T
            }
        }
}
