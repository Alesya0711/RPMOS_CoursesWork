package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.remote.model.CardTypeView
import com.example.memorizer.ui.theme.Button
import com.example.memorizer.ui.theme.Card
import com.example.memorizer.ui.theme.Cyan
import com.example.memorizer.ui.theme.OutlinedButton
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.viewmodel.AdminValidation
import com.example.memorizer.ui.viewmodel.AdminViewModel

/**
 * Экран управления типами карточек в административной панели.
 *
 * Отображает список доступных типов карточек, позволяет создавать новые,
 * переименовывать и удалять пользовательские типы. Встроенные типы
 * защищены от изменения и удаления.
 *
 * @param viewModel ViewModel для загрузки и управления типами карточек.
 */
@Composable
fun AdminCardTypesScreen(viewModel: AdminViewModel) {
    val state by viewModel.cardTypes.collectAsState()

    var showCreate by remember { mutableStateOf(false) }
    var typeToRename by remember { mutableStateOf<CardTypeView?>(null) }
    var typeToDelete by remember { mutableStateOf<CardTypeView?>(null) }
    var dialogError by remember { mutableStateOf<String?>(null) }
    var dialogBusy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadCardTypes()
    }

    /**
     * Закрывает диалог и сбрасывает связанные с ним состояния.
     */
    fun closeDialog() {
        showCreate = false
        typeToRename = null
        dialogError = null
        dialogBusy = false
    }

    /**
     * Проверяет название типа карточки и сохраняет его.
     *
     * @param id Идентификатор типа карточки; null при создании нового типа.
     * @param name Новое название типа карточки.
     */
    fun save(id: Long?, name: String) {
        val problem = AdminValidation.cardTypeName(name)

        if (problem != null) {
            dialogError = problem
            return
        }

        dialogBusy = true
        dialogError = null
        viewModel.saveCardType(id, name.trim()) { error ->
            dialogBusy = false
            if (error == null) closeDialog() else dialogError = error
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AdminHeader("Типы карточек", "Справочник типов карточек и алгоритмов проверки.")

        Text(
            "Встроенные типы изменять и удалять нельзя: от них зависит работа обучения.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )

        Button(
            onClick = {
                dialogError = null
                showCreate = true
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("+ Добавить тип") }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        StatusMessages(state.message, state.error)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = state.types, key = { it.id }) { type ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                type.name,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (type.protectedType) {
                                Pill("Встроенный", Cyan)
                            }
                        }

                        Text(
                            "Используется в карточках: ${type.usage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        if (!type.protectedType) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        dialogError = null
                                        typeToRename = type
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Переименовать") }

                                OutlinedButton(
                                    onClick = { typeToDelete = type },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Удалить") }
                            }
                        }
                    }
                }
            }

            if (state.types.isEmpty() && !state.isLoading) {
                item { Text("Типов карточек пока нет", color = TextMuted) }
            }
        }
    }

    if (showCreate) {
        TextInputDialog(
            title = "Новый тип карточки",
            label = "Название типа",
            initial = "",
            confirmText = "Добавить",
            error = dialogError,
            busy = dialogBusy,
            maxLength = 30,
            onDismiss = { closeDialog() },
            onConfirm = { save(null, it) }
        )
    }

    typeToRename?.let { type ->
        TextInputDialog(
            title = "Редактирование типа",
            label = "Название типа",
            initial = type.name,
            confirmText = "Сохранить",
            error = dialogError,
            busy = dialogBusy,
            maxLength = 30,
            onDismiss = { closeDialog() },
            onConfirm = { save(type.id, it) }
        )
    }

    typeToDelete?.let { type ->
        ConfirmDialog(
            title = "Удалить тип?",
            text = "Тип «${type.name}» будет удалён. Если он используется в карточках, сервер не позволит это сделать.",
            confirmText = "Удалить",
            onConfirm = {
                viewModel.deleteCardType(type.id)
                typeToDelete = null
            },
            onDismiss = { typeToDelete = null }
        )
    }
}