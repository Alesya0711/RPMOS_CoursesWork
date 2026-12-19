package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.memorizer.ui.theme.Button
import com.example.memorizer.ui.theme.Card
import com.example.memorizer.ui.theme.Cyan
import com.example.memorizer.ui.theme.StatTile
import com.example.memorizer.ui.theme.Success
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.viewmodel.AdminViewModel

/**
 * Отображает экран управления рассылкой электронных напоминаний.
 *
 * Показывает состояние автоматической рассылки, интервал проверки,
 * текущее время сервера и позволяет вручную запустить отправку писем.
 * Перед запуском рассылки запрашивает подтверждение администратора.
 *
 * @param viewModel ViewModel для получения состояния службы напоминаний
 * и выполнения операций управления рассылкой.
 */
@Composable
fun AdminRemindersScreen(viewModel: AdminViewModel) {
    val state by viewModel.reminders.collectAsState()

    var confirmRun by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadReminders()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AdminHeader(
            "Рассылка напоминаний",
            "Управление фоновой службой отправки e-mail писем"
        )

        if (state.isLoading && state.status == null) {
            CircularProgressIndicator()
        }

        StatusMessages(state.message, state.error)

        state.status?.let { status ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Автоматическая рассылка:", style = MaterialTheme.typography.titleMedium)
                        Pill(
                            if (status.enabled) "Включена" else "Выключена",
                            if (status.enabled) Success else TextMuted
                        )
                    }

                    if (status.enabled) {
                        Text(
                            "Проверка каждые ${status.intervalMinutes} мин.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Cyan
                        )
                    }

                    Text(
                        "Письмо получает пользователь, у которого напоминания включены, наступило " +
                                "указанное в профиле время (UTC), есть карточки к повторению и сегодня " +
                                "письмо ещё не отправлялось. Автоматическая рассылка включается свойством " +
                                "app.reminders.enabled=true в настройках сервера.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    StatTile(
                        label = "Текущее время сервера (UTC)",
                        value = status.nowUtc,
                        accent = Cyan,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Button(
            onClick = { confirmRun = true },
            enabled = !state.isRunning,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isRunning) "Выполняется..." else "Запустить рассылку сейчас")
        }

        Text(
            "Выполняет ту же проверку, что и планировщик: письма получат только те, кому они положены прямо сейчас.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )

        TextButton(onClick = { viewModel.loadReminders() }) {
            Text("Обновить состояние")
        }
    }

    if (confirmRun) {
        ConfirmDialog(
            title = "Запустить рассылку?",
            text = "Сервер отправит реальные письма всем, кому напоминание положено прямо сейчас.",
            confirmText = "Запустить",
            onConfirm = {
                confirmRun = false
                viewModel.runReminders()
            },
            onDismiss = { confirmRun = false }
        )
    }
}