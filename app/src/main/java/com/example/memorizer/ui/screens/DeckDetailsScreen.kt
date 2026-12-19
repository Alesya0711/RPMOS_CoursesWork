package com.example.memorizer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.TextButton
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
import com.example.memorizer.data.local.ConnectionState
import com.example.memorizer.data.remote.model.CardForm
import com.example.memorizer.data.remote.model.CardView
import com.example.memorizer.ui.viewmodel.CardViewModel
import com.example.memorizer.ui.viewmodel.DeckViewModel
import com.example.memorizer.ui.viewmodel.StudyViewModel

/**
 * Отображает подробную информацию о колоде и её карточках.
 *
 * Позволяет просматривать карточки, подписываться на чужие колоды,
 * запускать обучение и тренировку, а владельцу или администратору —
 * создавать, редактировать и удалять карточки и колоды.
 *
 * @param deckId идентификатор открываемой колоды.
 * @param viewModel модель представления для управления карточками.
 * @param deckViewModel модель представления для управления колодами.
 * @param studyViewModel модель представления для режима обучения.
 * @param onBack обработчик возврата к предыдущему экрану.
 * @param isAdmin признак того, что текущий пользователь является администратором.
 */
@Composable
fun DeckDetailsScreen(
    deckId: Long,
    viewModel: CardViewModel,
    deckViewModel: DeckViewModel,
    studyViewModel: StudyViewModel,
    onBack: () -> Unit,
    isAdmin: Boolean = false
) {
    val state by viewModel.uiState.collectAsState()
    val deckState by deckViewModel.uiState.collectAsState()
    val connection by ConnectionState.status.collectAsState()

    val deck = deckState.currentDeck?.takeIf { it.id == deckId }
    // Администратор может управлять любой колодой, как на сайте
    val canManage = deck?.owned == true || (isAdmin && deck != null)

    var studyMode by remember { mutableStateOf(false) }
    var practiceMode by remember { mutableStateOf(false) }

    // Диалоги карточки: создание и редактирование
    var showCreateCard by remember { mutableStateOf(false) }
    var editCardId by remember { mutableStateOf<Long?>(null) }
    var editCardForm by remember { mutableStateOf<CardForm?>(null) }
    var cardDialogError by remember { mutableStateOf<String?>(null) }
    var cardDialogBusy by remember { mutableStateOf(false) }

    var showEditDeck by remember { mutableStateOf(false) }
    var cardToDelete by remember { mutableStateOf<CardView?>(null) }
    var confirmDeleteDeck by remember { mutableStateOf(false) }
    var confirmLeave by remember { mutableStateOf(false) }

    LaunchedEffect(deckId) {
        viewModel.loadCards(deckId)
        deckViewModel.loadDeck(deckId)
    }

    val deckTitle = deck?.title
        ?: state.cards.firstOrNull()?.deckTitle
        ?: "Колода"

    // Системная кнопка «назад» закрывает режим обучения, а не весь экран колоды
    BackHandler(enabled = studyMode) {
        studyMode = false
    }

    if (studyMode) {
        StudyScreen(
            deckName = deckTitle,
            deckId = deckId,
            viewModel = studyViewModel,
            onFinish = { studyMode = false }
        )
        return
    }

    if (practiceMode) {
        PracticeScreen(
            deckName = deckTitle,
            cards = state.cards,
            onFinish = { practiceMode = false }
        )
        return
    }

    /**
     * Закрывает диалог создания или редактирования карточки
     * и сбрасывает связанные с ним данные и состояние загрузки.
     */
    fun closeCardDialog() {
        showCreateCard = false
        editCardId = null
        editCardForm = null
        cardDialogError = null
        cardDialogBusy = false
    }

    val anyDialogOpen = showCreateCard || editCardId != null || showEditDeck

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GradientTitle(deckTitle)

        deck?.let {
            it.description?.takeIf { d -> d.isNotBlank() }?.let { d ->
                Text(d, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            val meta = buildList {
                if (it.systemDeck) add("Системная")
                add(if (it.publicDeck) "Публичная" else "Приватная")
                if (!it.owned) add("Автор: ${it.ownerName ?: "неизвестен"}")
                add("Карточек: ${state.cards.size}")
            }
            Text(meta.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
        }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        if (!anyDialogOpen) {
            (state.error ?: deckState.error)?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }

        // Подписка на чужую колоду
        if (deck != null && !deck.owned) {
            if (deck.subscribed) {
                OutlinedButton(
                    onClick = { confirmLeave = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Отписаться от колоды") }
            } else {
                OutlinedButton(
                    onClick = { deckViewModel.subscribe(deckId) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Подписаться на колоду") }
            }
        }

        Button(
            onClick = { studyMode = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.cards.isNotEmpty() && !state.isLoading &&
                    deck?.subscribed == true && !connection.offline
        ) {
            Text("Начать обучение")
        }

        OutlinedButton(
            onClick = { practiceMode = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.cards.isNotEmpty()
        ) {
            Text("Тренировка без сохранения прогресса")
        }

        if (connection.offline) {
            Text(
                "Нет связи: обучение с сохранением прогресса недоступно, " +
                        "а тренировка работает по сохранённым карточкам.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (deck != null && !deck.subscribed && state.cards.isNotEmpty()) {
            Text(
                "Чтобы учить эту колоду, подпишитесь на неё.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Действия владельца
        if (canManage) {
            Button(
                onClick = {
                    cardDialogError = null
                    showCreateCard = true
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading && state.cardTypes.isNotEmpty()
            ) {
                Text("+ Добавить карточку")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        deckViewModel.clearError()
                        showEditDeck = true
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Изменить колоду") }

                OutlinedButton(
                    onClick = { confirmDeleteDeck = true },
                    modifier = Modifier.weight(1f)
                ) { Text("Удалить колоду") }
            }
        }

        if (state.cardTypes.isEmpty() && !state.isLoading && canManage) {
            Text(
                "Не удалось получить типы карточек. Проверьте подключение к серверу.",
                color = MaterialTheme.colorScheme.error
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = state.cards, key = { it.id }) { card ->
                var answerVisible by remember(card.id) { mutableStateOf(false) }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Вопрос",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(card.question, style = MaterialTheme.typography.titleMedium)

                        Text("Тип: ${card.typeName}", style = MaterialTheme.typography.bodySmall)

                        if (card.tags.isNotEmpty()) {
                            Text(
                                "Теги: ${card.tags.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (answerVisible) {
                            Text(
                                "Ответ",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(card.answer, style = MaterialTheme.typography.bodyLarge)

                            if (card.typed && !card.expectedAnswer.isNullOrBlank()) {
                                Text(
                                    "Эталон для проверки: ${card.expectedAnswer}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { answerVisible = !answerVisible },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (answerVisible) "Скрыть" else "Ответ")
                            }

                            OutlinedButton(
                                onClick = { viewModel.toggleFavorite(deckId, card.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (card.favorite) "★" else "☆")
                            }
                        }

                        if (canManage) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        cardDialogError = null
                                        viewModel.loadCardForEdit(card.id) { form ->
                                            editCardForm = form
                                            editCardId = card.id
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Изменить") }

                                OutlinedButton(
                                    onClick = { cardToDelete = card },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Удалить") }
                            }
                        }
                    }
                }
            }

            if (state.cards.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "В этой колоде пока нет карточек.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Создание карточки
    if (showCreateCard) {
        CardEditDialog(
            deckId = deckId,
            cardTypes = state.cardTypes,
            initial = null,
            error = cardDialogError,
            busy = cardDialogBusy,
            onDismiss = { closeCardDialog() },
            onConfirm = { form ->
                cardDialogBusy = true
                cardDialogError = null
                viewModel.createCard(
                    deckId = deckId,
                    form = form,
                    onError = {
                        cardDialogError = it
                        cardDialogBusy = false
                    },
                    onSuccess = { closeCardDialog() }
                )
            }
        )
    }

    // Редактирование карточки
    val editingId = editCardId
    if (editingId != null && editCardForm != null) {
        CardEditDialog(
            deckId = deckId,
            cardTypes = state.cardTypes,
            initial = editCardForm,
            error = cardDialogError,
            busy = cardDialogBusy,
            onDismiss = { closeCardDialog() },
            onConfirm = { form ->
                cardDialogBusy = true
                cardDialogError = null
                viewModel.updateCard(
                    deckId = deckId,
                    cardId = editingId,
                    form = form,
                    onError = {
                        cardDialogError = it
                        cardDialogBusy = false
                    },
                    onSuccess = { closeCardDialog() }
                )
            }
        )
    }

    // Редактирование колоды
    if (showEditDeck && deck != null) {
        DeckEditDialog(
            initial = deck,
            error = deckState.error,
            busy = deckState.isLoading,
            onDismiss = { showEditDeck = false },
            isAdmin = isAdmin,
            onConfirm = { title, description, publicDeck, systemDeck ->
                deckViewModel.updateDeck(deck, title, description, publicDeck, systemDeck) {
                    showEditDeck = false
                }
            }
        )
    }

    cardToDelete?.let { card ->
        ConfirmDialog(
            title = "Удалить карточку?",
            text = "Карточка «${card.question}» будет удалена без возможности восстановления.",
            confirmText = "Удалить",
            onConfirm = {
                viewModel.deleteCard(deckId, card.id)
                cardToDelete = null
            },
            onDismiss = { cardToDelete = null }
        )
    }

    if (confirmDeleteDeck && deck != null) {
        ConfirmDialog(
            title = "Удалить колоду?",
            text = "Колода «${deck.title}» будет удалена вместе со всеми карточками и прогрессом.",
            confirmText = "Удалить",
            onConfirm = {
                confirmDeleteDeck = false
                deckViewModel.deleteDeck(deckId) { onBack() }
            },
            onDismiss = { confirmDeleteDeck = false }
        )
    }

    if (confirmLeave && deck != null) {
        ConfirmDialog(
            title = "Отписаться от колоды?",
            text = "Ваш прогресс по колоде «${deck.title}» будет удалён.",
            confirmText = "Отписаться",
            onConfirm = {
                confirmLeave = false
                deckViewModel.unsubscribe(deckId)
            },
            onDismiss = { confirmLeave = false }
        )
    }
}