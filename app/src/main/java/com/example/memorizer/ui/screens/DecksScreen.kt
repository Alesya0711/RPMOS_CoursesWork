package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.memorizer.ui.theme.Button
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
import com.example.memorizer.data.remote.model.DeckView
import com.example.memorizer.ui.viewmodel.DeckViewModel

/**
 * Экран просмотра и управления списком колод пользователя.
 *
 * Позволяет создавать колоды, открывать публичные колоды,
 * редактировать и удалять собственные колоды, а также
 * отписываться от колод других пользователей.
 *
 * @param viewModel модель представления для загрузки и управления колодами.
 * @param onOpenDeck обработчик открытия выбранной колоды.
 * @param onOpenPublic обработчик перехода к публичным колодам.
 * @param isAdmin признак того, что текущий пользователь является администратором.
 */
@Composable
fun DecksScreen(
    viewModel: DeckViewModel,
    onOpenDeck: (Long) -> Unit,
    onOpenPublic: () -> Unit,
    isAdmin: Boolean = false
) {
    val state by viewModel.uiState.collectAsState()

    var showCreate by remember { mutableStateOf(false) }
    var deckToEdit by remember { mutableStateOf<DeckView?>(null) }
    var deckToDelete by remember { mutableStateOf<DeckView?>(null) }
    var deckToLeave by remember { mutableStateOf<DeckView?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadDecks()
    }

    val dialogOpen = showCreate || deckToEdit != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GradientTitle("Колоды")

        OutlinedButton(
            onClick = onOpenPublic,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🌐 Публичные колоды")
        }

        Button(
            onClick = {
                viewModel.clearError()
                showCreate = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading
        ) {
            Text("+ Создать колоду")
        }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        if (!dialogOpen) {
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Мои колоды: ${state.myDecks.size}",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (state.myDecks.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "У вас пока нет колод. Создайте свою или подпишитесь на публичную.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(items = state.myDecks, key = { "my_${it.id}" }) { deck ->
                DeckCard(deck = deck, onOpen = { onOpenDeck(deck.id) }) {
                    if (deck.owned) {
                        OutlinedButton(
                            onClick = {
                                viewModel.clearError()
                                deckToEdit = deck
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Изменить") }

                        OutlinedButton(
                            onClick = { deckToDelete = deck },
                            modifier = Modifier.weight(1f)
                        ) { Text("Удалить") }
                    } else {
                        OutlinedButton(
                            onClick = { deckToLeave = deck },
                            modifier = Modifier.weight(1f)
                        ) { Text("Отписаться") }
                    }
                }
            }
        }
    }

    if (showCreate) {
        DeckEditDialog(
            initial = null,
            error = state.error,
            busy = state.isLoading,
            onDismiss = { showCreate = false },
            isAdmin = isAdmin,
            onConfirm = { title, description, publicDeck, systemDeck ->
                viewModel.createDeck(title, description, publicDeck, systemDeck) {
                    showCreate = false
                }
            }
        )
    }

    deckToEdit?.let { deck ->
        DeckEditDialog(
            initial = deck,
            error = state.error,
            busy = state.isLoading,
            onDismiss = { deckToEdit = null },
            isAdmin = isAdmin,
            onConfirm = { title, description, publicDeck, systemDeck ->
                viewModel.updateDeck(deck, title, description, publicDeck, systemDeck) {
                    deckToEdit = null
                }
            }
        )
    }

    deckToDelete?.let { deck ->
        ConfirmDialog(
            title = "Удалить колоду?",
            text = "Колода «${deck.title}» будет удалена вместе со всеми карточками и прогрессом. " +
                    "Это действие нельзя отменить.",
            confirmText = "Удалить",
            onConfirm = {
                viewModel.deleteDeck(deck.id)
                deckToDelete = null
            },
            onDismiss = { deckToDelete = null }
        )
    }

    deckToLeave?.let { deck ->
        ConfirmDialog(
            title = "Отписаться от колоды?",
            text = "Ваш прогресс по колоде «${deck.title}» будет удалён.",
            confirmText = "Отписаться",
            onConfirm = {
                viewModel.unsubscribe(deck.id)
                deckToLeave = null
            },
            onDismiss = { deckToLeave = null }
        )
    }
}

/**
 * Карточка колоды с основной информацией и действиями.
 *
 * Отображает название, описание, тип доступа, автора и количество карточек.
 * Дополнительные действия передаются через параметр [secondary].
 *
 * @param deck данные отображаемой колоды.
 * @param onOpen обработчик открытия колоды.
 * @param secondary содержимое области дополнительных действий.
 */
@Composable
internal fun DeckCard(
    deck: DeckView,
    onOpen: () -> Unit,
    secondary: @Composable RowScope.() -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(deck.title, style = MaterialTheme.typography.titleMedium)

            Text(
                deck.description?.takeIf { it.isNotBlank() } ?: "Без описания",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val meta = buildList {
                if (deck.systemDeck) add("Системная")
                add(if (deck.publicDeck) "Публичная" else "Приватная")
                if (!deck.owned) add("Автор: ${deck.ownerName ?: "неизвестен"}")
                add("Карточек: ${deck.cardCount}")
            }
            Text(meta.joinToString(" · "), style = MaterialTheme.typography.bodySmall)

            Button(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
                Text("Открыть")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = secondary
            )
        }
    }
}