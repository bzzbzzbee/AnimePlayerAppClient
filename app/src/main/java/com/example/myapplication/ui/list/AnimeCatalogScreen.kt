package com.example.myapplication.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.model.Anime
import com.example.myapplication.domain.model.ReleaseStatus
import com.example.myapplication.domain.model.UserListStatus
import com.example.myapplication.presentation.animelist.AnimeListViewModel
import com.example.myapplication.presentation.animelist.AnimeListViewModel.Intent
import com.example.myapplication.presentation.animelist.FakeAnimeListViewModel
import com.example.myapplication.ui.theme.MyApplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeCatalogScreen(viewModel: AnimeListViewModel) {
    val viewState by viewModel.state.collectAsState()
    var showMobileFilters by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = this.maxWidth > 800.dp

        Row(modifier = Modifier.fillMaxSize()) {

            // ЛЕВАЯ ЧАСТЬ: Поиск + Сетка аниме
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp)
            ) {
                HeaderPanel(
                    viewState = viewState,
                    viewModel = viewModel,
                    showFilterButton = !isWideScreen,
                    onFilterClick = { showMobileFilters = true })
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (viewState.isFirstPageLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    if (viewState.error != null && viewState.animeList.isEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .fillMaxWidth(0.8f)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = viewState.error!!,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.onIntent(AnimeListViewModel.Intent.LoadFirstPage) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("Повторить попытку")
                                }
                            }
                        }
                    }

                    if (viewState.animeList.isNotEmpty()) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 120.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(viewState.animeList.size) { index ->
                                val anime = viewState.animeList[index]

                                if (index >= viewState.animeList.size - 4 && !viewState.isNextPageLoading) {
                                    LaunchedEffect(viewState.animeList.size) {
                                        viewModel.onIntent(Intent.LoadNextPage)
                                    }
                                }

                                AnimeCard(anime = anime, onClick = {
                                    viewModel.onIntent(Intent.ClickAnime(anime.id))
                                })
                            }

                            if (viewState.isNextPageLoading) {
                                item(span = {
                                    androidx.compose.foundation.lazy.grid.GridItemSpan(
                                        maxLineSpan
                                    )
                                }) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                                    }
                                }
                            }
                        }
                    }
                }

            }

            if (isWideScreen) {
                VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                FilterSidePanel(
                    viewState = viewState,
                    viewModel = viewModel,
                    modifier = Modifier,
                    onDismiss = {})
            }

            if (!isWideScreen && showMobileFilters) {
                ModalBottomSheet(
                    onDismissRequest = { showMobileFilters = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.85f)
                            .padding(bottom = 16.dp)
                    ) {
                        FilterSidePanel(
                            viewState = viewState,
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxSize(),
                            onDismiss = { showMobileFilters = false })
                    }
                }
            }
        }
    }
}

// 🔍 Верхняя панель: строка поиска и кнопки страниц
@Composable
fun HeaderPanel(
    viewState: AnimeListViewModel.State,
    viewModel: AnimeListViewModel,
    showFilterButton: Boolean,
    onFilterClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OutlinedTextField(
            value = viewState.searchQuery,
            onValueChange = { viewModel.onIntent(Intent.ChangeSearchQuery(it)) },
            placeholder = { Text("Найти аниме по названию...") },
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
            singleLine = true
        )

        if (showFilterButton) {
            IconButton(
                onClick = onFilterClick, colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ), modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert, contentDescription = "Открыть фильтры"
                )
            }
        }
    }
}

// 🎛️ Боковая панель фильтров со скриншота
@Composable
fun FilterSidePanel(
    viewState: AnimeListViewModel.State,
    viewModel: AnimeListViewModel,
    modifier: Modifier,
    onDismiss: () -> Unit
) {
    Column(
        modifier = modifier
            .then(if (modifier == Modifier) Modifier.width(280.dp) else Modifier)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Фильтры", style = MaterialTheme.typography.titleMedium)

        // 1. Фильтр: Тип аниме
        Text("Тип аниме", style = MaterialTheme.typography.bodyMedium)
        FilterDropdown(
            selectedOption = viewState.selectedType ?: "Все типы",
            options = listOf("Все типы", "TV Сериал", "Фильм", "OVA", "Спешл"),
            onSelected = { type ->
                viewModel.onIntent(Intent.SelectType(if (type == "Все типы") null else type))
            })

        Text("Жанр аниме", style = MaterialTheme.typography.bodyMedium)
        val genreNames = listOf("Все жанры") + viewState.availableGenres.map { it.name }
        FilterDropdown(
            selectedOption = viewState.selectedGenre?.name ?: "Все жанры",
            options = genreNames,
            onSelected = { selectedName ->
                if (selectedName == "Все жанры") {
                    viewModel.onIntent(Intent.SelectGenre(null))
                } else {
                    val genreObj = viewState.availableGenres.find { it.name == selectedName }
                    viewModel.onIntent(Intent.SelectGenre(genreObj))
                }
            })

        // 2. Фильтр: Статус
        Text("Статус аниме", style = MaterialTheme.typography.bodyMedium)
        FilterDropdown(
            selectedOption = viewState.selectedStatus ?: "Все статусы",
            options = listOf("Все статусы", "Онгоинг", "Вышел", "Анонс"),
            onSelected = { status ->
                viewModel.onIntent(Intent.SelectStatus(if (status == "Все статусы") null else status))
            })

        // 3. Фильтр: Года (Интервал со скриншота)
        Text("Год выпуска", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = viewState.yearFrom,
                onValueChange = { viewModel.onIntent(Intent.ChangeYearFrom(it)) },
                label = { Text("От") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = viewState.yearTo,
                onValueChange = { viewModel.onIntent(Intent.ChangeYearTo(it)) },
                label = { Text("До") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Text("Сортировка", style = MaterialTheme.typography.bodyMedium)

        FilterDropdown(
            selectedOption = viewState.selectedOrder,
            options = listOf("По популярности", "По рейтингу", "По дате выхода", "По алфавиту", "По сериям"),
            onSelected = { orderName ->
                viewModel.onIntent(Intent.SelectOrder(orderName))
            }
        )

        Spacer(modifier = Modifier.weight(1f))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    viewModel.onIntent(Intent.ResetFilters)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Сбросить фильтры") }

            Button(
                onClick = {
                    viewModel.onIntent(Intent.ExecuteSearch)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Применить фильтры")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdown(selectedOption: String, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },

            ) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = {
                    onSelected(option)
                    expanded = false
                })
            }
        }
    }
}

@Preview(name = "Успех (ТВ/ПК)", widthDp = 900, heightDp = 600)
@Composable
fun CatalogSuccessWidePreview() {
    val fakeAnimeList = listOf(
        Anime(1, "Наруто", "Naruto", "", "8.5", 220, UserListStatus.Planned, ReleaseStatus.Released),
        Anime(2, "Ван Пис", "One Piece", "", "8.7", 1100,UserListStatus.Watched, ReleaseStatus.Unknown),
        Anime(3, "Блич", "Bleach", "", "8.3", 366,UserListStatus.None, ReleaseStatus.Anons),
        Anime(4, "Тетрадь смерти", "Death Note", "", "8.6", 37, UserListStatus.Dropped, ReleaseStatus.Ongoing)
    )

    val fakeViewModel = FakeAnimeListViewModel(
        initialState = AnimeListViewModel.State(
            animeList = fakeAnimeList, searchQuery = "Сёнен аниме"
        )
    )

    MyApplicationTheme {
        AnimeCatalogScreen(viewModel = fakeViewModel)
    }
}

@Preview(name = "Успех телефон", widthDp = 600, heightDp = 600)
@Composable
fun CatalogSuccessPhonePreview() {
    val fakeAnimeList = listOf(
        Anime(1, "Наруто", "Naruto", "", "8.5", 220, UserListStatus.Planned, ReleaseStatus.Released),
        Anime(2, "Ван Пис", "One Piece", "", "8.7", 1100, UserListStatus.Planned, ReleaseStatus.Unknown),
        Anime(3, "Блич", "Bleach", "", "8.3", 366, UserListStatus.Planned, ReleaseStatus.Anons),
        Anime(4, "Тетрадь смерти", "Death Note", "", "8.6", 37, UserListStatus.Dropped, ReleaseStatus.Ongoing)
    )

    val fakeViewModel = FakeAnimeListViewModel(
        initialState = AnimeListViewModel.State(
            animeList = fakeAnimeList, searchQuery = "Сёнен аниме"
        )
    )

    MyApplicationTheme {
        AnimeCatalogScreen(viewModel = fakeViewModel)
    }
}

@Preview(name = "Ошибка сети (Мобилка)", widthDp = 360, heightDp = 640)
@Composable
fun CatalogErrorPreview() {
    val fakeViewModel = FakeAnimeListViewModel(
        initialState = AnimeListViewModel.State(
            error = "Отсутствует подключение к интернету. Проверьте Wi-Fi соединение."
        )
    )

    MyApplicationTheme {
        AnimeCatalogScreen(viewModel = fakeViewModel)
    }
}

@Preview(name = "Загрузка (Планшет)", widthDp = 600, heightDp = 800)
@Composable
fun CatalogLoadingPreview() {
    val fakeViewModel = FakeAnimeListViewModel(
        initialState = AnimeListViewModel.State(
            isFirstPageLoading = true
        )
    )

    MyApplicationTheme {
        AnimeCatalogScreen(viewModel = fakeViewModel)
    }
}

