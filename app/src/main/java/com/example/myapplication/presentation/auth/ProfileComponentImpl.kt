package com.example.myapplication.presentation.auth

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.example.myapplication.domain.repository.AuthRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf

class ProfileComponentImpl(
    componentContext: ComponentContext, private val authRepository: AuthRepository
) : ProfileComponent, ComponentContext by componentContext, KoinComponent {

    private val navigation = StackNavigation<ProfileComponent.Config>()

    private val initialConfig = if (authRepository.isAuthorized.value) {
        ProfileComponent.Config.UserProfile
    } else {
        ProfileComponent.Config.Auth
    }

    override val profileStack: Value<ChildStack<*, ProfileComponent.Child>> = childStack(
        source = navigation,
        serializer = ProfileComponent.Config.serializer(),
        initialConfiguration = initialConfig,
        handleBackButton = true,
        childFactory = ::createChild
    )

    init {
        coroutineScope().launch {
            authRepository.isAuthorized.collectLatest { isAuthed ->
                if (isAuthed) {
                    navigation.replaceAll(ProfileComponent.Config.UserProfile)
                } else {
                    navigation.replaceAll(ProfileComponent.Config.Auth)
                }
            }
        }
    }

    private fun createChild(
        config: ProfileComponent.Config, context: ComponentContext
    ): ProfileComponent.Child {
        return when (config) {
            ProfileComponent.Config.Auth -> {
                val authViewModel = get<AuthViewModel> {
                    parametersOf(context, {
                        // При выходе из авторизации можем возвращать пользователя на вкладку Каталога
                        // Но пока просто оставляем пустую лямбду, так как репозиторий сам переключит стек при успехе
                    })
                }
                ProfileComponent.Child.Auth(authViewModel)
            }

            ProfileComponent.Config.UserProfile -> {
                ProfileComponent.Child.UserProfile(Any())
            }
        }
    }
}