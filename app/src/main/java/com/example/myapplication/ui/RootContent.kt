package com.example.myapplication.ui

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.example.myapplication.presentation.root.RootComponent
import com.example.myapplication.ui.tabs.MainTabsScreen

@Composable
fun RootContent(component: RootComponent) {
    Children(
        stack = component.childStack,
        animation = stackAnimation(slide())
    ) { target ->
        when (val child = target.instance) {
            is RootComponent.Child.Auth -> {

            }
            is RootComponent.Child.MainTabs -> {
                MainTabsScreen(component = child.component)
            }
        }
    }
}