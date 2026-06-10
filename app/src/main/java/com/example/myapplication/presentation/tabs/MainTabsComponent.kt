package com.example.myapplication.presentation.tabs

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import com.example.myapplication.presentation.animelist.CatalogComponent
import com.example.myapplication.presentation.auth.ProfileComponent
import kotlinx.serialization.Serializable

interface MainTabsComponent {
    val tabStack: Value<ChildStack<*, TabChild>>

    fun onTabSelect(tab: TabConfig)

    @Serializable
    sealed interface TabConfig {
        @Serializable
        data object Profile : TabConfig

        @Serializable
        data object Catalog : TabConfig

        @Serializable
        data object History : TabConfig
    }

    sealed interface TabChild {
        data class Profile(val component: ProfileComponent) : TabChild
        data class Catalog(val component: CatalogComponent) : TabChild
        data class History(val component: Any) : TabChild
    }
}