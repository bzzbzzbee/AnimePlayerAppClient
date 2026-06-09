package com.example.myapplication.ui.tabs

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.value.getValue
import com.example.myapplication.presentation.tabs.MainTabsComponent
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig
import com.example.myapplication.presentation.tabs.MainTabsComponent.TabConfig.*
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
                Box(modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)) {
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
            Text("Экран профиля и авторизации", modifier = Modifier.fillMaxSize())
        }
        is MainTabsComponent.TabChild.Catalog -> {
            AnimeCatalogScreen(viewModel = child.viewModel)
        }
        is MainTabsComponent.TabChild.History -> {
            Text("Экран истории просмотра + Шоукейс сезона аниме", modifier = Modifier.fillMaxSize())
        }
    }
}
