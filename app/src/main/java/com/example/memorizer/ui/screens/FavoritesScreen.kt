package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.memorizer.ui.theme.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.memorizer.ui.theme.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.memorizer.ui.theme.GradientTitle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memorizer.ui.viewmodel.CardViewModel

/**
 * Экран просмотра избранных карточек пользователя.
 *
 * Загружает список избранного и позволяет просматривать ответы,
 * скрывать их и удалять карточки из избранного.
 *
 * @param viewModel модель представления, отвечающая за загрузку
 * избранных карточек и управление ими.
 */
@Composable
fun FavoritesScreen(viewModel: CardViewModel) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GradientTitle("Избранное")

        Text(
            "Карточки, которые вы отметили звёздочкой.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = state.favorites, key = { it.id }) { card ->
                var answerVisible by remember(card.id) { mutableStateOf(false) }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            card.deckTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(card.question, style = MaterialTheme.typography.titleMedium)

                        if (card.tags.isNotEmpty()) {
                            Text(
                                "Теги: ${card.tags.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (answerVisible) {
                            Text(card.answer, style = MaterialTheme.typography.bodyLarge)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { answerVisible = !answerVisible },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (answerVisible) "Скрыть ответ" else "Показать ответ")
                            }

                            OutlinedButton(
                                onClick = { viewModel.removeFromFavorites(card.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("★ Убрать")
                            }
                        }
                    }
                }
            }

            if (state.favorites.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "В избранном пока ничего нет. Нажмите ☆ на карточке в колоде.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}