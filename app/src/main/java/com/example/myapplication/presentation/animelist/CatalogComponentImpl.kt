package com.example.myapplication.presentation.animelist

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.popTo
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.value.Value
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModel
import com.example.myapplication.presentation.animelist.CatalogComponent.Child.Auth
import com.example.myapplication.presentation.animelist.CatalogComponent.Child.Details
import com.example.myapplication.presentation.auth.AuthViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf
import java.util.UUID

class CatalogComponentImpl(
    componentContext: ComponentContext
) : CatalogComponent, ComponentContext by componentContext, KoinComponent {

    val navigation = StackNavigation<CatalogComponent.Config>()

    override val catalogStack: Value<ChildStack<*, CatalogComponent.Child>> = childStack(
        source = navigation,
        serializer = CatalogComponent.Config.serializer(),
        initialConfiguration = CatalogComponent.Config.List,
        handleBackButton = true,
        childFactory = ::createChild
    )

    fun openAnimeDetails(animeId: Int) {
        navigation.push(
            CatalogComponent.Config.Details(
                animeId = animeId, uniqueId = UUID.randomUUID().toString()
            )
        )
    }

    fun openAuthScreen() {
        navigation.push(CatalogComponent.Config.Auth)
    }

    fun resetToRoot() {
        navigation.popTo(0)
    }

    private fun createChild(
        config: CatalogComponent.Config, context: ComponentContext
    ): CatalogComponent.Child {
        return when (config) {
            CatalogComponent.Config.List -> {
                val viewModel = get<AnimeListViewModel> {
                    parametersOf(context, ::openAnimeDetails)
                }
                CatalogComponent.Child.List(viewModel)
            }

            is CatalogComponent.Config.Details -> {
                val viewModel = get<AnimeDetailsViewModel> {
                    parametersOf(config.animeId, context, { navigation.pop() })
                }
                Details(viewModel)
            }

            is CatalogComponent.Config.Auth -> {
                val authComponent = get<AuthViewModel> {
                    parametersOf(context, { navigation.pop() })
                }
                Auth(authComponent)
            }
        }
    }
}