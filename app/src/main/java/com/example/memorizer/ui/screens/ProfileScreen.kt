package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.memorizer.ui.theme.Button
import com.example.memorizer.ui.theme.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.memorizer.ui.theme.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.memorizer.ui.theme.GradientTitle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.remote.model.AchievementView
import com.example.memorizer.ui.viewmodel.ProfileViewModel

/**
 * Отображает профиль пользователя, его прогресс, достижения и настройки аккаунта.
 *
 * @param viewModel модель представления, управляющая загрузкой и сохранением данных профиля;
 * @param onLogout обработчик выхода из аккаунта;
 * @param isAdmin определяет, следует ли отображать переход в панель администратора;
 * @param onOpenAdmin обработчик открытия панели администратора.
 */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit,
    isAdmin: Boolean = false,
    onOpenAdmin: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    // Поля формы заново заполняются, когда с сервера пришли настройки
    var email by remember(state.form) { mutableStateOf(state.form?.email ?: "") }
    var dailyCards by remember(state.form) {
        mutableStateOf(state.form?.dailyNewCards?.toString() ?: "")
    }
    var remindersEnabled by remember(state.form) {
        mutableStateOf(state.form?.remindersEnabled ?: false)
    }
    var reminderTime by remember(state.form) {
        mutableStateOf(state.form?.reminderTime ?: "")
    }

    val profile = state.profile

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GradientTitle("Профиль")

        if (isAdmin) {
            Button(onClick = onOpenAdmin, modifier = Modifier.fillMaxWidth()) {
                Text("🛡 Панель администратора")
            }
        }

        if (profile == null) {
            if (state.isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                state.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
                OutlinedButton(onClick = { viewModel.load() }) {
                    Text("Повторить")
                }
            }
        } else {
            // Основные сведения
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(profile.username, style = MaterialTheme.typography.titleLarge)
                    Text(
                        profile.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Прогресс
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("Опыт", "${profile.xpPoints} XP", Modifier.weight(1f))
                StatCard("Серия", "${profile.currentStreak} дн.", Modifier.weight(1f))
                StatCard("Рекорд", "${profile.longestStreak} дн.", Modifier.weight(1f))
            }

            // Достижения
            Text("Достижения", style = MaterialTheme.typography.titleLarge)

            if (profile.achievements.isEmpty()) {
                Text(
                    "Достижений пока нет",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                profile.achievements.forEach { AchievementItem(it) }
            }

            // Настройки
            Text("Настройки", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-mail") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dailyCards,
                onValueChange = { value -> dailyCards = value.filter { it.isDigit() }.take(3) },
                label = { Text("Новых карточек в день (1–200)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Напоминания на e-mail")
                Switch(
                    checked = remindersEnabled,
                    onCheckedChange = { remindersEnabled = it }
                )
            }

            if (remindersEnabled) {
                OutlinedTextField(
                    value = reminderTime,
                    onValueChange = { reminderTime = it.take(5) },
                    label = { Text("Время напоминания (UTC, ЧЧ:ММ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            state.message?.let {
                Text(it, color = Color(0xFF34D399))
            }

            Button(
                onClick = {
                    viewModel.save(email, dailyCards, remindersEnabled, reminderTime)
                },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isSaving) "Сохранение..." else "Сохранить настройки")
            }
        }

        // Напоминания на телефоне: работают и без связи с сервером
        PhoneReminderSection()

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Выйти")
        }
    }
}

/**
 * Отображает отдельный показатель пользовательской статистики.
 *
 * @param title название показателя;
 * @param value значение показателя;
 * @param modifier модификатор оформления и расположения карточки.
 */
@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium)
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Отображает достижение пользователя с учётом его текущего статуса.
 *
 * @param achievement данные достижения, включая название, описание,
 * признак получения и дату получения.
 */
@Composable
private fun AchievementItem(achievement: AchievementView) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.earned) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = (if (achievement.earned) "🏆 " else "🔒 ") + achievement.title,
                style = MaterialTheme.typography.titleMedium
            )

            achievement.description?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }

            if (achievement.earned && achievement.earnedAt != null) {
                Text(
                    // Дата приходит в формате ISO: 2026-11-25T10:00:00Z
                    "Получено: ${achievement.earnedAt.take(10)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}