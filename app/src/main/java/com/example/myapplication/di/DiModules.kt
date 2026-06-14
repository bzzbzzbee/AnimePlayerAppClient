package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import com.arkivanov.decompose.ComponentContext
import com.example.myapplication.data.datasource.AnimeRemoteDataSource
import com.example.myapplication.data.datasource.ShikimoriDataSourceImpl
import com.example.myapplication.data.network.ShikimoriApiClient
import com.example.myapplication.data.repository.AnimeRepositoryImpl
import com.example.myapplication.data.repository.AuthRepositoryImpl
import com.example.myapplication.data.room.AppDatabase
import com.example.myapplication.domain.repository.AnimeRepository
import com.example.myapplication.domain.repository.AuthRepository
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModel
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModelImpl
import com.example.myapplication.presentation.animelist.AnimeListViewModel
import com.example.myapplication.presentation.animelist.AnimeListViewModelImpl
import com.example.myapplication.presentation.auth.AuthViewModel
import com.example.myapplication.presentation.auth.AuthViewModelImpl
import com.example.myapplication.presentation.root.RootComponent
import com.example.myapplication.presentation.root.RootComponentImpl
import com.example.myapplication.presentation.tabs.MainTabsComponent
import com.example.myapplication.presentation.tabs.MainTabsComponentImpl
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

object DiModules {
    val dbModule = module {
        single<AppDatabase> {
            val context: Context = androidContext()

            Room.databaseBuilder<AppDatabase>(
                context = context, name = "anime_player.db"
            ).build()
        }
        single { get<AppDatabase>().genreDao() }
        single { get<AppDatabase>().authDao() }
    }

    val networkModule = module {
        single {
            HttpClient(OkHttp) {
                install(ContentNegotiation) {
                    json(Json {
                        ignoreUnknownKeys = true
                        prettyPrint = true
                        isLenient = true
                        encodeDefaults = true
                    })
                }

                install(Auth) {
                    bearer {
                        loadTokens {
                            val authRepository = get<AuthRepository>()
                            val token = authRepository.getValidAccessToken()

                            if (token != null) {
                                BearerTokens(accessToken = token, refreshToken = "")
                            } else {
                                null
                            }
                        }
                    }
                }
            }
        }
        single { ShikimoriApiClient(get()) }
        single<AnimeRemoteDataSource> { ShikimoriDataSourceImpl(get()) }
    }

    val domainModule = module {
        single<AnimeRepository> { AnimeRepositoryImpl(get(), get(), get()) }
        single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    }

    val presentationModule = module {
        factory<RootComponent> { (context: ComponentContext) ->
            RootComponentImpl(componentContext = context)
        }

        factory<MainTabsComponent> { (context: ComponentContext) ->
            MainTabsComponentImpl(componentContext = context)
        }

        factory<AnimeListViewModel> { (context: ComponentContext, onAnimeClick: (Int) -> Unit) ->
            AnimeListViewModelImpl(
                componentContext = context, animeRepository = get()
            )
        }

        factory<AnimeDetailsViewModel> { (animeId: Int, context: ComponentContext, onBackClick: () -> Unit) ->
            AnimeDetailsViewModelImpl(
                animeId = animeId,
                componentContext = context,
                animeRepository = get(),
                authRepository = get()
            )
        }

        factory<AuthViewModel> { (context: ComponentContext, onFinished: () -> Unit) ->
            AuthViewModelImpl(
                context, get(), onFinished
            )
        }
    }

    val appModules = listOf(dbModule, networkModule, domainModule, presentationModule)
}