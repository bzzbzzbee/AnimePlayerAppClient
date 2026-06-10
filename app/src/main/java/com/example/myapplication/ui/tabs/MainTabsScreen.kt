package com.example.myapplication.ui.tabs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.value.getValue
import com.example.myapplication.presentation.animelist.CatalogComponent
import com.example.myapplication.presentation.animelist.CatalogComponentImpl
import com.example.myapplication.presentation.auth.AuthViewModel
import com.example.myapplication.presentation.auth.ProfileComponent
import com.example.myapplication.presentation.root.NavEvent
import com.example.myapplication.presentation.tabs.MainTabsComponent
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig.Catalog
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig.History
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig.Profile
import com.example.myapplication.ui.auth.AuthScreen
import com.example.myapplication.ui.detail.AnimeDetailsScreen
import com.example.myapplication.ui.list.AnimeCatalogScreen
import kotlin.coroutines.EmptyCoroutineContext.get

@Composable
fun MainTabsScreen(component: MainTabsComponent) {
    val stack by component.tabStack.subscribeAsState()
    val activeConfig = stack.active.configuration as TabConfig

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isMobile = this.maxWidth < 800.dp

        if (isMobile) {
            Scaffold(
                bottomBar = {
                    MobileBottomBar(
                        currentConfig = activeConfig,
                        onTabClick = { config -> component.onTabSelect(config) })
                }) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    Children(stack = component.tabStack) { target ->
                        TabContent(child = target.instance)
                    }
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                DesktopNavigationRail(
                    currentConfig = activeConfig,
                    onTabClick = { config -> component.onTabSelect(config) })
                VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                ) {
                    Children(stack = component.tabStack) { target ->
                        TabContent(child = target.instance)
                    }
                }
            }
        }
    }
}

// 📱 Компонент нижней навигации для мобилок
@Composable
fun MobileBottomBar(currentConfig: TabConfig, onTabClick: (TabConfig) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = currentConfig == Profile,
            onClick = { onTabClick(Profile) },
            icon = { Icon(Icons.Default.AccountCircle, "Профиль") },
            label = { Text("Профиль") })
        NavigationBarItem(
            selected = currentConfig == Catalog,
            onClick = { onTabClick(Catalog) },
            icon = { Icon(Icons.Default.List, "Каталог") },
            label = { Text("Каталог") })
        NavigationBarItem(
            selected = currentConfig == History,
            onClick = { onTabClick(History) },
            icon = { Icon(Icons.Default.AccountCircle, "История") },
            label = { Text("История") })
    }
}

@Composable
fun DesktopNavigationRail(currentConfig: TabConfig, onTabClick: (TabConfig) -> Unit) {
    NavigationRail(modifier = Modifier.fillMaxHeight()) {
        Spacer(modifier = Modifier.weight(1f))
        NavigationRailItem(
            selected = currentConfig == Profile,
            onClick = { onTabClick(Profile) },
            icon = { Icon(Icons.Default.AccountCircle, "Профиль") },
            label = { Text("Профиль") })
        NavigationRailItem(
            selected = currentConfig == Catalog,
            onClick = { onTabClick(Catalog) },
            icon = { Icon(Icons.AutoMirrored.Filled.List, "Каталог") },
            label = { Text("Каталог") })
        NavigationRailItem(
            selected = currentConfig == History,
            onClick = { onTabClick(History) },
            icon = { Icon(Icons.Default.AccountCircle, "История") },
            label = { Text("История") })
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun TabContent(child: MainTabsComponent.TabChild) {
    when (child) {
        is MainTabsComponent.TabChild.Profile -> {
            val profileComponent = child.component

            Children(stack = profileComponent.profileStack) { target ->
                when (val innerChild = target.instance) {
                    is ProfileComponent.Child.Auth -> {
                        AuthScreen(viewModel = innerChild.component)
                    }

                    is ProfileComponent.Child.UserProfile -> {
                        Box(
                            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Добро пожаловать, залогиненный пользователь!",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }

        is MainTabsComponent.TabChild.Catalog -> {
            val catalogComponent = child.component as CatalogComponentImpl

            Children(stack = child.component.catalogStack) { target ->
                when (val innerChild = target.instance) {
                    is CatalogComponent.Child.List -> {
                        AnimeCatalogScreen(viewModel = innerChild.viewModel)

                        LaunchedEffect(innerChild.viewModel) {
                            innerChild.viewModel.navigationEvents.collect { event ->
                                when (event) {
                                    is NavEvent.OpenDetails -> {
                                        catalogComponent.openAnimeDetails(event.animeId)
                                    }
                                    else -> {}
                                }
                            }
                        }
                    }

                    is CatalogComponent.Child.Details -> {
                        AnimeDetailsScreen(viewModel = innerChild.viewModel)

                        LaunchedEffect(innerChild.viewModel) {
                            innerChild.viewModel.navigationEvents.collect { event ->
                                when (event) {
                                    NavEvent.Close -> {
                                        catalogComponent.navigation.pop()
                                    }

                                    is NavEvent.OpenDetails -> catalogComponent.openAnimeDetails(
                                        event.animeId
                                    )
                                    is NavEvent.OpenAuthTab -> {
                                        catalogComponent.openAuthScreen()
                                    }
                                }
                            }
                        }
                    }

                    is CatalogComponent.Child.Auth -> {
                        AuthScreen(viewModel = innerChild.viewModel)
                    }
                }
            }
        }

        is MainTabsComponent.TabChild.History -> {
            Box(modifier = Modifier.fillMaxSize()) { Text("Экран истории") }
        }
    }
}
