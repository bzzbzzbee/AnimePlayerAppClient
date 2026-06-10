package com.example.myapplication.presentation.tabs

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModel
import com.example.myapplication.presentation.animelist.AnimeListViewModel
import kotlinx.serialization.Serializable

interface CatalogComponent {
    val catalogStack: Value<ChildStack<*, Child>>

    sealed interface Child {
        data class List(val viewModel: AnimeListViewModel) : Child
        data class Details(val viewModel: AnimeDetailsViewModel) : Child
    }

    @Serializable
    sealed interface Config {
        @Serializable
        data object List : Config
        @Serializable
        data class Details(val animeId: Int,  val uniqueId: String = java.util.UUID.randomUUID().toString()) : Config
    }
}