package com.example.myapplication.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.myapplication.domain.model.AnimeDetails
import com.example.myapplication.domain.model.RelatedAnime
import com.example.myapplication.domain.model.UserListStatus
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModel
import com.example.myapplication.presentation.animedetail.AnimeDetailsViewModel.Intent


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeDetailsScreen(viewModel: AnimeDetailsViewModel) {
    val viewState by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(viewState.anime?.titleRu ?: "Загрузка...") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(Intent.ClickBack) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                })
        }) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (viewState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            viewState.error?.let { error ->
                Text(text = error, color = Color.Red, modifier = Modifier.align(Alignment.Center))
            }

            viewState.anime?.let { anime ->
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWideScreen = this.maxWidth > 800.dp

                    if (isWideScreen) {
                        // 📺 ГРИД ДЛЯ ТВ, ПК И ПЛАНШЕТОВ (Две колонки)
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalArrangement = Arrangement.spacedBy(32.dp)
                        ) {
                            Column(modifier = Modifier.width(240.dp)) {
                                PosterView(posterUrl = anime.posterUrl, title = anime.titleRu)
                                Spacer(modifier = Modifier.height(16.dp))
                                StatusButtonsBlock(
                                    currentStatus = viewState.userListStatus,
                                    onStatusChange = { viewModel.onIntent(Intent.ChangeUserStatus(it)) })
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                MainInfoBlock(
                                    anime = anime,
                                    viewState = viewState,
                                    onPlayClick = { viewModel.onIntent(Intent.ClickPlay) },
                                    onSelectEpisodeClick = {
                                        viewModel.onIntent(
                                            Intent.ClickSelectEpisode
                                        )
                                    })
                                DescriptionBlock(description = anime.description)
                                RelatedAnimeBlock(
                                    relatedList = anime.relatedAnime,
                                    isWide = true,
                                    onRelatedClick = { id ->
                                        viewModel.onIntent(
                                            Intent.ClickRelatedAnime(id)
                                        )
                                    })
                            }
                        }
                    } else {
                        // 📱 ЛЕНТА ДЛЯ СМАРТФОНОВ (Вертикальный скролл)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            PosterView(
                                posterUrl = anime.posterUrl,
                                title = anime.titleRu,
                                isPhonePoster = true
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                MainInfoBlock(
                                    anime = anime,
                                    viewState = viewState,
                                    onPlayClick = { viewModel.onIntent(Intent.ClickPlay) },
                                    onSelectEpisodeClick = { viewModel.onIntent(Intent.ClickSelectEpisode) })
                                StatusButtonsBlock(
                                    currentStatus = viewState.userListStatus,
                                    onStatusChange = { viewModel.onIntent(Intent.ChangeUserStatus(it)) })
                                DescriptionBlock(description = anime.description)
                                RelatedAnimeBlock(
                                    relatedList = anime.relatedAnime,
                                    isWide = false,
                                    onRelatedClick = { id ->
                                        viewModel.onIntent(
                                            Intent.ClickRelatedAnime(id)
                                        )
                                    })
                            }
                        }
                    }
                }
            }
        }
    }
}

// 🖼️ Компонент отображения обложки
@Composable
fun PosterView(
    posterUrl: String?, title: String, modifier: Modifier = Modifier, isPhonePoster: Boolean = false
) {
    if (!isPhonePoster) {
        Box(
            modifier = modifier
                .aspectRatio(0.7f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (!posterUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(0.8f)
                .background(Color.Black)
        ) {
            if (!posterUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(24.dp),
                    contentScale = ContentScale.Crop,
                    alpha = 0.35f
                )

                AsyncImage(
                    model = posterUrl,
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 16.dp)
                        .aspectRatio(0.7f)
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }

}

// 📋 Основной блок инфо (Рейтинг, Эпизоды, Умная кнопка)
@Composable
fun MainInfoBlock(
    anime: AnimeDetails,
    viewState: AnimeDetailsViewModel.State,
    onPlayClick: () -> Unit,
    onSelectEpisodeClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = anime.titleRu,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(text = anime.titleEn, style = MaterialTheme.typography.titleMedium, color = Color.Gray)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "⭐ ${anime.rating}",
                color = Color(0xFFFFD700),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            val epText =
                if (anime.status == "ongoing") "${anime.episodesIssued} из ${anime.episodesTotal} эп." else "${anime.episodesTotal} эп."
            Text(text = "•  $epText", style = MaterialTheme.typography.bodyLarge)
            Text(text = "•  ${anime.airedDate}", style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "•  ${anime.ageRating}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .background(
                        Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Text(
            text = "Жанры: ${anime.genres.joinToString(", ")}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()
        ) {
            val playButtonText =
                if (viewState.lastWatchedEpisode != null) "Продолжить с ${viewState.lastWatchedEpisode + 1} серии" else "Смотреть"
            Button(
                onClick = onPlayClick, modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(text = playButtonText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onSelectEpisodeClick, modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(text = "Выбрать серию", fontSize = 16.sp)
            }
        }
    }
}

// 📝 Блок раскрывающегося или обычного текста описания тайтла
@Composable
fun DescriptionBlock(description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Описание",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 24.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Justify
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusButtonsBlock(
    currentStatus: UserListStatus,
    onStatusChange: (UserListStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusItems = listOf(
        Triple(
            UserListStatus.Planned,
            if (currentStatus == UserListStatus.Planned) Icons.Default.AddCircle else Icons.Default.AddCircle,
            "В планах"
        ), Triple(
            UserListStatus.Watched,
            if (currentStatus == UserListStatus.Watched) Icons.Default.CheckCircle else Icons.Default.CheckCircle,
            "Просмотрено"
        ), Triple(
            UserListStatus.Dropped,
            if (currentStatus == UserListStatus.Dropped) Icons.Default.Delete else Icons.Default.Delete,
            "Брошено"
        )
    )

    MultiChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth()
    ) {
        statusItems.forEachIndexed { index, (status, icon, label) ->
            val isSelected = currentStatus == status

            SegmentedButton(
                checked = isSelected,
                onCheckedChange = {
                    // Если кликнули по уже активной иконке — сбрасываем статус в None, иначе включаем новый
                    onStatusChange(if (isSelected) UserListStatus.None else status)
                },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = statusItems.size),
                icon = {}, // Отключаем стандартную галочку Material, так как мы сами меняем контурные иконки на залитые
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                })
        }
    }
}

// 🔀 БЛОК СВЯЗАННОГО АНИМЕ (Карусель для ТВ / Список для мобилок)
@Composable
fun RelatedAnimeBlock(
    relatedList: List<RelatedAnime>, isWide: Boolean, onRelatedClick: (Int) -> Unit
) {
    if (relatedList.isEmpty()) return
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Связанное аниме",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (isWide) {
            // 📺 Карусель для Android TV (горизонтальная лента, идеально под пульт)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(relatedList) { item ->
                    RelatedCard(
                        item = item,
                        modifier = Modifier.width(140.dp),
                        onClick = { onRelatedClick(item.id) })
                }
            }
        } else {
            // 📱 Вертикальный список с полной шириной для мобильных устройств
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()
            ) {
                relatedList.forEach { item ->
                    RelatedCard(
                        item = item,
                        modifier = Modifier.fillMaxWidth(),
                        isHorizontal = true,
                        onClick = { onRelatedClick(item.id) })
                }
            }
        }
    }
}

// 🎴 Маленькая карточка связанного тайтла
@Composable
fun RelatedCard(
    item: RelatedAnime,
    modifier: Modifier = Modifier,
    isHorizontal: Boolean = false,
    onClick: () -> Unit,
) {
    Card(
        onClick = { onClick() }, modifier = modifier.then(
            if (isHorizontal) Modifier.height(72.dp) else Modifier.aspectRatio(0.6f)
        )
    ) {
        if (isHorizontal) {
            Row(
                modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically
            ) {
                PosterView(
                    posterUrl = item.posterUrl,
                    title = item.title,
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(50.dp)
                )
                Column(
                    modifier = Modifier
                        .padding(8.dp)
                        .weight(1f)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.relationType,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                if (!item.posterUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = item.posterUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent, Color.Black.copy(alpha = 0.8f)
                                )
                            )
                        )
                        .align(Alignment.BottomCenter)
                )


                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}