package com.example.myapplication.ui.tabs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.value.getValue
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModel
import com.example.myapplication.presentation.animelist.AnimeListViewModel
import com.example.myapplication.presentation.root.NavEvent
import com.example.myapplication.presentation.tabs.CatalogComponent
import com.example.myapplication.presentation.tabs.CatalogComponentImpl
import com.example.myapplication.presentation.tabs.MainTabsComponent
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig.Catalog
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig.History
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig.Profile
import com.example.myapplication.ui.detail.AnimeDetailsScreen
import com.example.myapplication.ui.list.AnimeCatalogScreen

@Composable
fun MainTabsScreen(component: MainTabsComponent) {
    val tabStack by component.tabStack

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isMobile = this.maxWidth < 600.dp

        if (isMobile) {
            Scaffold(
                bottomBar = {
                    MobileBottomBar(
                        currentConfig = tabStack.active.configuration as TabConfig,
                        onTabClick = { config -> component.onTabSelect(config) }
                    )
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    TabContent(child = tabStack.active.instance)
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                DesktopNavigationRail(
                    currentConfig = tabStack.active.configuration as TabConfig,
                    onTabClick = { config -> component.onTabSelect(config) }
                )
                VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                ) {
                    TabContent(child = tabStack.active.instance)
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
            selected = currentConfig is TabConfig.Profile,
            onClick = { onTabClick(TabConfig.Profile) },
            icon = { Icon(Icons.Default.AccountCircle, "Профиль") },
            label = { Text("Профиль") }
        )
        NavigationBarItem(
            selected = currentConfig is TabConfig.Catalog,
            onClick = { onTabClick(TabConfig.Catalog) },
            icon = { Icon(Icons.Default.List, "Каталог") },
            label = { Text("Каталог") }
        )
        NavigationBarItem(
            selected = currentConfig is TabConfig.History,
            onClick = { onTabClick(TabConfig.History) },
            icon = { Icon(Icons.Default.AccountCircle, "История") },
            label = { Text("История") }
        )
    }
}

@Composable
fun DesktopNavigationRail(currentConfig: TabConfig, onTabClick: (TabConfig) -> Unit) {
    NavigationRail(modifier = Modifier.fillMaxHeight()) {
        Spacer(modifier = Modifier.weight(1f))
        NavigationRailItem(
            selected = currentConfig is Profile,
            onClick = { onTabClick(Profile) },
            icon = { Icon(Icons.Default.AccountCircle, "Профиль") },
            label = { Text("Профиль") }
        )
        NavigationRailItem(
            selected = currentConfig is Catalog,
            onClick = { onTabClick(Catalog) },
            icon = { Icon(Icons.Default.List, "Каталог") },
            label = { Text("Каталог") }
        )
        NavigationRailItem(
            selected = currentConfig is History,
            onClick = { onTabClick(History) },
            icon = { Icon(Icons.Default.AccountCircle, "История") },
            label = { Text("История") }
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun TabContent(child: MainTabsComponent.TabChild) {
    when (child) {
        is MainTabsComponent.TabChild.Profile -> {
            Box(modifier = Modifier.fillMaxSize()) { Text("Экран профиля") }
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
                                    NavEvent.Close -> {}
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

                                    is NavEvent.OpenDetails -> catalogComponent.openAnimeDetails(event.animeId)
                                }
                            }
                        }
                    }
                }
            }
        }

        is MainTabsComponent.TabChild.History -> {
            Box(modifier = Modifier.fillMaxSize()) { Text("Экран истории") }
        }
    }
}
