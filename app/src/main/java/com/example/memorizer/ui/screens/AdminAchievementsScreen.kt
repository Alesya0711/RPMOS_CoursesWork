package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.remote.model.AchievementAdminView
import com.example.memorizer.data.remote.model.AchievementForm
import com.example.memorizer.data.remote.model.ConditionOption
import com.example.memorizer.ui.theme.Button
import com.example.memorizer.ui.theme.Card
import com.example.memorizer.ui.theme.Cyan
import com.example.memorizer.ui.theme.OutlinedButton
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.viewmodel.AdminValidation
import com.example.memorizer.ui.viewmodel.AdminViewModel

/**
 * Отображает экран управления достижениями.
 *
 * Позволяет просматривать список достижений, добавлять новые,
 * редактировать существующие и удалять их.
 *
 * @param viewModel ViewModel для загрузки и управления достижениями.
 */
@Composable
fun AdminAchievementsScreen(viewModel: AdminViewModel) {
    val state by viewModel.achievements.collectAsState()

    var showCreate by remember { mutableStateOf(false) }
    var toEdit by remember { mutableStateOf<AchievementAdminView?>(null) }
    var toDelete by remember { mutableStateOf<AchievementAdminView?>(null) }
    var dialogError by remember { mutableStateOf<String?>(null) }
    var dialogBusy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAchievements()
    }

    /** Возвращает отображаемое название условия получения достижения. */
    fun labelOf(type: String): String =
        state.conditions.firstOrNull { it.value == type }?.label ?: type

    /** Закрывает диалог и сбрасывает связанные с ним данные. */
    fun closeDialog() {
        showCreate = false
        toEdit = null
        dialogError = null
        dialogBusy = false
    }

    /**
     * Передаёт данные достижения во ViewModel для сохранения.
     *
     * @param id идентификатор достижения при редактировании или null при создании.
     * @param form данные достижения для сохранения.
     */
    fun save(id: Long?, form: AchievementForm) {
        dialogBusy = true
        dialogError = null
        viewModel.saveAchievement(id, form) { error ->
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
        AdminHeader("Достижения", "Справочник достижений: условие и порог получения.")

        Button(
            onClick = {
                dialogError = null
                showCreate = true
            },
            enabled = state.conditions.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("+ Добавить достижение") }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        StatusMessages(state.message, state.error)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = state.achievements, key = { it.id }) { achievement ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🏆 ${achievement.title}", style = MaterialTheme.typography.titleMedium)

                        achievement.description?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }

                        Text(
                            "Условие: ${labelOf(achievement.conditionType)} — от ${achievement.threshold}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Cyan
                        )

                        Text(
                            "Получили пользователей: ${achievement.earnedCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    dialogError = null
                                    toEdit = achievement
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Изменить") }

                            OutlinedButton(
                                onClick = { toDelete = achievement },
                                modifier = Modifier.weight(1f)
                            ) { Text("Удалить") }
                        }
                    }
                }
            }

            if (state.achievements.isEmpty() && !state.isLoading) {
                item { Text("Достижений пока нет", color = TextMuted) }
            }
        }
    }

    if (showCreate) {
        AchievementDialog(
            conditions = state.conditions,
            initial = null,
            error = dialogError,
            busy = dialogBusy,
            onDismiss = { closeDialog() },
            onConfirm = { save(null, it) },
            onInvalid = { dialogError = it }
        )
    }

    toEdit?.let { achievement ->
        AchievementDialog(
            conditions = state.conditions,
            initial = achievement,
            error = dialogError,
            busy = dialogBusy,
            onDismiss = { closeDialog() },
            onConfirm = { save(achievement.id, it) },
            onInvalid = { dialogError = it }
        )
    }

    toDelete?.let { achievement ->
        ConfirmDialog(
            title = "Удалить достижение?",
            text = "Достижение «${achievement.title}» будет удалено. " +
                    "Записи о его получении пользователями тоже удалятся.",
            confirmText = "Удалить",
            onConfirm = {
                viewModel.deleteAchievement(achievement.id)
                toDelete = null
            },
            onDismiss = { toDelete = null }
        )
    }
}

/**
 * Отображает диалог создания или редактирования достижения.
 *
 * Содержит поля для ввода названия, описания, условия получения,
 * порога и ссылки на значок. Перед сохранением выполняется проверка данных.
 *
 * @param conditions список доступных условий получения достижений.
 * @param initial исходные данные достижения при редактировании или null при создании.
 * @param error сообщение об ошибке, отображаемое в диалоге.
 * @param busy признак выполнения операции сохранения.
 * @param onDismiss обработчик закрытия диалога.
 * @param onConfirm обработчик подтверждения с заполненной формой достижения.
 * @param onInvalid обработчик ошибки проверки введённых данных.
 */
@Composable
private fun AchievementDialog(
    conditions: List<ConditionOption>,
    initial: AchievementAdminView?,
    error: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (AchievementForm) -> Unit,
    onInvalid: (String) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var iconUrl by remember(initial) { mutableStateOf(initial?.iconUrl ?: "") }
    var threshold by remember(initial) { mutableStateOf(initial?.threshold?.toString() ?: "") }
    var condition by remember(initial) {
        mutableStateOf(initial?.conditionType ?: conditions.firstOrNull()?.value)
    }
    var menuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новое достижение" else "Редактирование достижения") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text("Условие получения", style = MaterialTheme.typography.labelMedium)

                    TextButton(onClick = { menuOpen = true }) {
                        Text(
                            conditions.firstOrNull { it.value == condition }?.label
                                ?: "Выберите условие"
                        )
                    }

                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        conditions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    condition = option.value
                                    menuOpen = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = threshold,
                    onValueChange = { value -> threshold = value.filter { it.isDigit() }.take(9) },
                    label = { Text("Порог (не меньше 1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = iconUrl,
                    onValueChange = { iconUrl = it.take(255) },
                    label = { Text("Ссылка на значок (необязательно)") },
                    singleLine = true,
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
                    val problem = AdminValidation.achievement(title, threshold, condition, iconUrl)
                    val type = condition

                    if (problem != null || type == null) {
                        onInvalid(problem ?: "Выберите условие")
                    } else {
                        onConfirm(
                            AchievementForm(
                                title = title.trim(),
                                description = description.trim().ifBlank { null },
                                iconUrl = iconUrl.trim().ifBlank { null },
                                conditionType = type,
                                threshold = threshold.trim().toInt()
                            )
                        )
                    }
                },
                enabled = !busy
            ) { Text(if (initial == null) "Добавить" else "Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}