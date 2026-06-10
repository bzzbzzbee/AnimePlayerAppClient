package com.example.myapplication.presentation.auth

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import kotlinx.serialization.Serializable

interface ProfileComponent {
    val profileStack: Value<ChildStack<*, Child>>

    sealed interface Child {
        data class Auth(val component: AuthViewModel) : Child
        data class UserProfile(val component: Any) : Child
    }

    @Serializable
    sealed interface Config {
        @Serializable
        data object Auth : Config

        @Serializable
        data object UserProfile : Config
    }
}