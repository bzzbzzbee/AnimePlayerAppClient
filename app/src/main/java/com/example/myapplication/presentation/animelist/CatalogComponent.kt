package com.example.myapplication.presentation.animelist

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModel
import com.example.myapplication.presentation.auth.AuthViewModel
import kotlinx.serialization.Serializable
import java.util.UUID

interface CatalogComponent {
    val catalogStack: Value<ChildStack<*, Child>>

    sealed interface Child {
        data class List(val viewModel: AnimeListViewModel) : Child
        data class Details(val viewModel: AnimeDetailsViewModel) : Child
        data class Auth(val viewModel: AuthViewModel) : Child
    }

    @Serializable
    sealed interface Config {
        @Serializable
        data object List : Config
        @Serializable
        data class Details(val animeId: Int,  val uniqueId: String = UUID.randomUUID().toString()) : Config
        @Serializable
        data object Auth : Config
    }
}