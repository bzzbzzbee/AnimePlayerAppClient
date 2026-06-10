package com.example.myapplication.presentation.root

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import com.example.myapplication.presentation.root.RootComponent.Child.Auth
import com.example.myapplication.presentation.root.RootComponent.Child.MainTabs
import com.example.myapplication.presentation.tabs.MainTabsComponent
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf

class RootComponentImpl(
    componentContext: ComponentContext
) : RootComponent, ComponentContext by componentContext, KoinComponent {
    private val navigation = StackNavigation<RootComponent.Config>()


    override val childStack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = RootComponent.Config.serializer(),
        initialConfiguration = RootComponent.Config.Main,
        handleBackButton = true,
        childFactory = ::createChild
    )

    private fun createChild(
        config: RootComponent.Config,
        context: ComponentContext
    ): RootComponent.Child {
        return when (config) {
            RootComponent.Config.Auth -> {
                Auth(Any())
            }

            RootComponent.Config.Main -> {
                val tabsComponent = get<MainTabsComponent> { parametersOf(context) }
                MainTabs(tabsComponent)
            }
        }
    }
}