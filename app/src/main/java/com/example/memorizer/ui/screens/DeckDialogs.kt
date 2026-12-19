package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.remote.model.CardForm
import com.example.memorizer.data.remote.model.CardTypeView
import com.example.memorizer.data.remote.model.DeckView

/** Название типа карточки с вводом ответа (совпадает с начальными данными на сервере). */
const val TYPED_CARD_TYPE = "С вводом ответа"

/** Диалог создания и редактирования колоды. initial == null — создание новой. */
@Composable
fun DeckEditDialog(
    initial: DeckView?,
    error: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (title: String, description: String, publicDeck: Boolean, systemDeck: Boolean) -> Unit,
    /** Переключатель «Системная колода» доступен только администратору. */
    isAdmin: Boolean = false,
    /** Для новой колоды: сразу включить «Системная» (раздел «Системные колоды»). */
    presetSystem: Boolean = false
) {
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var publicDeck by remember(initial) { mutableStateOf(initial?.publicDeck ?: false) }
    var systemDeck by remember(initial) { mutableStateOf(initial?.systemDeck ?: presetSystem) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новая колода" else "Редактирование колоды") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text("Название колоды") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Публичная колода")
                    Switch(checked = publicDeck, onCheckedChange = { publicDeck = it })
                }

                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Системная колода")
                            Text(
                                "Станет доступна всем пользователям",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = systemDeck, onCheckedChange = { systemDeck = it })
                    }
                }

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(title.trim(), description.trim(), publicDeck, isAdmin && systemDeck) },
                enabled = title.isNotBlank() && !busy
            ) {
                Text(if (initial == null) "Создать" else "Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

/** Диалог создания и редактирования карточки. initial == null — создание новой. */
@Composable
fun CardEditDialog(
    deckId: Long,
    cardTypes: List<CardTypeView>,
    initial: CardForm?,
    error: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (CardForm) -> Unit
) {
    var question by remember(initial) { mutableStateOf(initial?.question ?: "") }
    var answer by remember(initial) { mutableStateOf(initial?.answer ?: "") }
    var expected by remember(initial) { mutableStateOf(initial?.expectedAnswer ?: "") }
    var tags by remember(initial) { mutableStateOf(initial?.tags ?: "") }
    var typeId by remember(initial) {
        mutableStateOf(initial?.cardTypeId ?: cardTypes.firstOrNull()?.id)
    }
    var menuOpen by remember { mutableStateOf(false) }

    val selectedType = cardTypes.firstOrNull { it.id == typeId }
    val typed = selectedType?.name == TYPED_CARD_TYPE

    val valid = question.isNotBlank() && answer.isNotBlank() &&
            typeId != null && (!typed || expected.isNotBlank())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новая карточка" else "Редактирование карточки") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Вопрос") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text("Ответ") },
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text("Тип карточки", style = MaterialTheme.typography.labelMedium)

                    TextButton(onClick = { menuOpen = true }) {
                        Text(selectedType?.name ?: "Выберите тип")
                    }

                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false }
                    ) {
                        cardTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    typeId = type.id
                                    menuOpen = false
                                }
                            )
                        }
                    }
                }

                if (typed) {
                    OutlinedTextField(
                        value = expected,
                        onValueChange = { expected = it },
                        label = { Text("Эталонный ответ для проверки") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Теги через запятую") },
                    modifier = Modifier.fillMaxWidth()
                )

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val id = typeId ?: return@TextButton
                    onConfirm(
                        CardForm(
                            cardTypeId = id,
                            question = question.trim(),
                            answer = answer.trim(),
                            expectedAnswer = if (typed) expected.trim() else null,
                            tags = tags.trim().ifBlank { null },
                            deckId = deckId
                        )
                    )
                },
                enabled = valid && !busy
            ) {
                Text(if (initial == null) "Добавить" else "Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

/** Простое подтверждение опасного действия. */
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
