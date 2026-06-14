package com.example.myapplication.ui.list

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.domain.model.Anime
import com.example.myapplication.domain.model.ReleaseStatus
import com.example.myapplication.domain.model.UserListStatus
import com.example.myapplication.ui.theme.MyApplicationTheme

@Composable
fun AnimeCard(
    anime: Anime,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scaleFactor by animateFloatAsState(targetValue = if (isFocused) 1.05f else 1.0f)
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) MaterialTheme.colorScheme.primary else Color.Transparent
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.7f)
            .scale(scaleFactor)
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Постер аниме
            AsyncImage(
                model = if (anime.posterUrl.isNullOrEmpty()) R.drawable.test_anime_card else anime.posterUrl,
                contentDescription = anime.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 🚀 2. РЕЙТИНГ В ВЕРХНЕМ ЛЕВОМ УГЛУ КАРТОЧКИ
            if (anime.rating != "0.0") {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .background(
                            Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "⭐ ${anime.rating}",
                        color = Color(0xFFFFD700),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 🚀 3. СТАТУС РЕЛИЗА И СЕРИИ НА СТАРОМ МЕСТЕ РЕЙТИНГА (Под рейтингом)
            val (statusText, statusColor) = when (anime.releaseStatus) {
                ReleaseStatus.Released -> "Вышло" to Color.Green
                ReleaseStatus.Ongoing -> "Онгоинг" to Color(0xFF2EC4B6)
                ReleaseStatus.Anons -> "Анонс" to Color(0xFFFF9F1C)
                ReleaseStatus.Unknown -> "Н/З" to Color.LightGray
            }

            // 4. ИКОНКА ПОЛЬЗОВАТЕЛЬСКОГО СТАТУСА (ВЕРХНИЙ ПРАВЫЙ УГОЛ)
            if (anime.userStatus != UserListStatus.None) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(
                            color = when (anime.userStatus) {
                                UserListStatus.Planned -> Color(0xFF2EC4B6)
                                UserListStatus.Watched -> Color.Green
                                UserListStatus.Dropped -> Color(0xFFFF9F1C)
                                else -> Color.LightGray
                            }.copy(alpha = 0.9f),
                            shape = CircleShape
                        )
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = when (anime.userStatus) {
                            UserListStatus.Planned -> Icons.Default.AddCircle
                            UserListStatus.Watched -> Icons.Default.CheckCircle
                            UserListStatus.Dropped -> Icons.Default.Delete
                            else -> Icons.Default.KeyboardArrowUp
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // 5. Градиентный фон для названия внизу
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f)
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f),
                                Color.Black.copy(alpha = 0.95f)
                            )
                        )
                    )
            )

            // 6. ТЕКСТОВАЯ ИНФОРМАЦИЯ ВНИЗУ (Осталось только чистое название)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = anime.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(color = statusColor, shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (anime.totalEpisodes > 0) {
                        Text(
                            text = " • ${anime.totalEpisodes} эп.",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}


@Preview(name = "Мобильный вид (Узкий)", widthDp = 150)
@Preview(name = "ТВ / Планшет (Широкий)", widthDp = 240)
@Composable
fun AnimeCardPreview() {
    val mockAnime = Anime(
        id = 1,
        title = "Наруто: Ураганные хроники (ТВ-2)",
        searchQuery = "Naruto Shippuuden",
        posterUrl = null,
        rating = "8.65",
        totalEpisodes = 24,
        userStatus = UserListStatus.Planned,
        releaseStatus = ReleaseStatus.Anons
    )

    MyApplicationTheme {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            AnimeCard(
                anime = mockAnime,
                onClick = { }
            )
        }
    }
}