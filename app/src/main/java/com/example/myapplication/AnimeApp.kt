package com.example.myapplication

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.example.myapplication.di.DiModules.appModules
import com.example.myapplication.domain.repository.AuthRepository
import io.ktor.client.HttpClient
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class AnimeApp : Application() {
    private val authRepository: AuthRepository by inject()

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.ERROR)

            androidContext(this@AnimeApp)

            modules(appModules)
        }

        val myImageLoader = ImageLoader.Builder(this)
            .components {
                add(KtorNetworkFetcherFactory(HttpClient {
                    defaultRequest {
                        header("User-Agent", "AnimePlayerApp")
                        header("Referer", "https://shikimori.one")

                        val token = runBlocking { authRepository.getValidAccessToken() }

                        if (token != null) {
                            header("Authorization", "Bearer $token")
                        }
                    }
                }))
            }.build()

        SingletonImageLoader.setSafe(object : SingletonImageLoader.Factory {
            override fun newImageLoader(context: PlatformContext): ImageLoader {
                return myImageLoader
            }
        })
    }
}