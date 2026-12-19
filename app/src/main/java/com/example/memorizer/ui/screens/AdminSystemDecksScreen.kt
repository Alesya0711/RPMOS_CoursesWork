package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.example.memorizer.ui.theme.Button
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.viewmodel.DeckViewModel

/**
 * Экран управления системными колодами, доступными всем пользователям приложения.
 *
 * Отображает системные колоды, загружает их список и предоставляет администратору
 * возможность создать новую системную колоду.
 *
 * @param viewModel модель представления для загрузки и создания колод.
 * @param onOpenDeck обработчик открытия выбранной колоды по её идентификатору.
 */
@Composable
fun AdminSystemDecksScreen(
    viewModel: DeckViewModel,
    onOpenDeck: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var showCreate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.clearError()
        viewModel.loadDecks()
    }

    val systemDecks = (state.myDecks + state.publicDecks)
        .filter { it.systemDeck }
        .distinctBy { it.id }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AdminHeader(
            "Системные колоды",
            "Создайте колоду и отметьте «Системная»: она станет доступна всем пользователям."
        )

        Button(
            onClick = {
                viewModel.clearError()
                showCreate = true
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) { Text("+ Создать системную колоду") }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        if (!showCreate) {
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = systemDecks, key = { it.id }) { deck ->
                DeckCard(deck = deck, onOpen = { onOpenDeck(deck.id) }) { }
            }

            if (systemDecks.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "Системных колод пока нет. Откройте любую колоду и включите «Системная» " +
                                "в её настройках, чтобы сделать её общей.",
                        color = TextMuted
                    )
                }
            }
        }
    }

    if (showCreate) {
        DeckEditDialog(
            initial = null,
            error = state.error,
            busy = state.isLoading,
            isAdmin = true,
            presetSystem = true,
            onDismiss = { showCreate = false },
            onConfirm = { title, description, publicDeck, systemDeck ->
                viewModel.createDeck(title, description, publicDeck, systemDeck) {
                    showCreate = false
                }
            }
        )
    }
}