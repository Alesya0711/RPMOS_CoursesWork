package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.remote.model.DeckView
import com.example.memorizer.ui.theme.GradientTitle
import com.example.memorizer.ui.theme.OutlinedButton
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.viewmodel.DeckViewModel

/** Каталог публичных колод других пользователей с подпиской и отпиской. */
/**
 * Отображает список публичных колод, позволяет просматривать их,
 * подписываться на колоды и отменять подписку.
 *
 * @param viewModel модель представления, управляющая загрузкой колод и подписками.
 * @param onOpenDeck обработчик открытия выбранной колоды по её идентификатору.
 */
@Composable
fun PublicDecksScreen(
    viewModel: DeckViewModel,
    onOpenDeck: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var deckToLeave by remember { mutableStateOf<DeckView?>(null) }

    LaunchedEffect(Unit) {
        viewModel.clearError()
        viewModel.loadDecks()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GradientTitle("Публичные колоды")

        Text(
            "Колоды других пользователей. Подпишитесь, чтобы учить их вместе со своими.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        if (state.isLoading && state.publicDecks.isEmpty()) {
            CircularProgressIndicator()
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = state.publicDecks, key = { "public_${it.id}" }) { deck ->
                DeckCard(deck = deck, onOpen = { onOpenDeck(deck.id) }) {
                    when {
                        deck.owned -> Text(
                            "Ваша колода",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        deck.subscribed -> OutlinedButton(
                            onClick = { deckToLeave = deck },
                            modifier = Modifier.weight(1f)
                        ) { Text("Отписаться") }

                        else -> OutlinedButton(
                            onClick = { viewModel.subscribe(deck.id) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Подписаться") }
                    }
                }
            }

            if (state.publicDecks.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "Публичных колод пока нет.",
                        color = TextMuted
                    )
                }
            }
        }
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