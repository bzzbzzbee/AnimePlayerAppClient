package com.example.myapplication.presentation.root

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModel
import com.example.myapplication.presentation.tabs.MainTabsComponent
import kotlinx.serialization.Serializable

interface RootComponent {
    val childStack: Value<ChildStack<*, Child>>

    sealed interface Child {
        data class Auth(val component: Any) : Child
        data class MainTabs(val component: MainTabsComponent) : Child
    }

    @Serializable
    sealed interface Config {
        @Serializable data object Auth : Config
        @Serializable data object Main : Config
    }
}
