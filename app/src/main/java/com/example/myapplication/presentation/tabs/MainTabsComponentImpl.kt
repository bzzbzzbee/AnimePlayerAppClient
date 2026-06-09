package com.example.myapplication.presentation.tabs

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import com.example.myapplication.presentation.animelist.AnimeListViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf


class MainTabsComponentImpl(
    componentContext: ComponentContext
) : MainTabsComponent, ComponentContext by componentContext, KoinComponent {
    private val navigation = StackNavigation<MainTabsComponent.TabConfig>()

    override val tabStack: Value<ChildStack<*, MainTabsComponent.TabChild>> = childStack(
        source = navigation,
        serializer = MainTabsComponent.TabConfig.serializer(),
        initialConfiguration = MainTabsComponent.TabConfig.Catalog,
        handleBackButton = false,
        childFactory = ::createTabChild
    )

    override fun onTabSelect(tab: MainTabsComponent.TabConfig) {
        navigation.bringToFront(tab)
    }

    private fun createTabChild(
        config: MainTabsComponent.TabConfig, context: ComponentContext
    ): MainTabsComponent.TabChild {
        return when (config) {
            MainTabsComponent.TabConfig.Profile -> {
                MainTabsComponent.TabChild.Profile(Any())
            }

            MainTabsComponent.TabConfig.Catalog -> {
                val viewModel = get<AnimeListViewModel> { parametersOf(context) }
                MainTabsComponent.TabChild.Catalog(viewModel)
            }

            MainTabsComponent.TabConfig.History -> {
                MainTabsComponent.TabChild.History(Any())
            }
        }
    }
}