package com.example.myapplication.presentation.tabs

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import com.example.myapplication.presentation.animelist.CatalogComponentImpl
import com.example.myapplication.presentation.auth.ProfileComponentImpl
import org.koin.core.component.KoinComponent
import org.koin.core.component.get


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
        val activeChild = tabStack.value.active.instance

        if (tab is MainTabsComponent.TabConfig.Catalog && activeChild is MainTabsComponent.TabChild.Catalog) {
            (activeChild.component as? CatalogComponentImpl)?.resetToRoot()
        }

        navigation.bringToFront(tab)
    }

    private fun createTabChild(
        config: MainTabsComponent.TabConfig,
        context: ComponentContext
    ): MainTabsComponent.TabChild {
        return when (config) {
            MainTabsComponent.TabConfig.Profile -> {
                val profileNav = ProfileComponentImpl(
                    componentContext = context,
                    authRepository = get()
                )
                MainTabsComponent.TabChild.Profile(profileNav)
            }

            MainTabsComponent.TabConfig.Catalog -> {
                val catalogComponent = CatalogComponentImpl(componentContext = context)
                MainTabsComponent.TabChild.Catalog(catalogComponent)
            }

            MainTabsComponent.TabConfig.History -> MainTabsComponent.TabChild.History(Any())
        }
    }
}