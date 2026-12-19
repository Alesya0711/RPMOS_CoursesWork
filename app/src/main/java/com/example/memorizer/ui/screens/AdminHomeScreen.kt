package com.example.memorizer.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.memorizer.ui.theme.Card
import com.example.memorizer.ui.theme.TextMuted

/**
 * Модель раздела административной панели.
 *
 * @property icon Значок раздела.
 * @property title Название раздела.
 * @property description Краткое описание его назначения.
 * @property route Маршрут для перехода к разделу.
 */
private data class AdminSection(
    val icon: String,
    val title: String,
    val description: String,
    val route: String
)

// Разделы и описания те же, что на странице «Центр управления» сайта
private val sections = listOf(
    AdminSection(
        "👥", "Пользователи",
        "Блокировка и разблокировка учётных записей, смена ролей.",
        "admin/users"
    ),
    AdminSection(
        "🗂", "Типы карточек",
        "Справочник типов карточек и алгоритмов проверки.",
        "admin/card-types"
    ),
    AdminSection(
        "🏆", "Достижения",
        "Справочник достижений: условие и порог получения.",
        "admin/achievements"
    ),
    AdminSection(
        "📚", "Системные колоды",
        "Создайте колоду и отметьте «Системная»: она станет доступна всем пользователям.",
        "admin/system-decks"
    ),
    AdminSection(
        "📊", "Отчёты об активности",
        "Активность пользователей за период, выгрузка в Excel и PDF.",
        "admin/reports"
    ),
    AdminSection(
        "✉️", "Напоминания",
        "Рассылка напоминаний на e-mail, ручной запуск службы.",
        "admin/reminders"
    )
)

/**
 * Отображает главный экран административной панели.
 *
 * Содержит список доступных разделов управления и обеспечивает переход
 * к выбранному разделу по соответствующему маршруту.
 *
 * @param onOpen Обработчик перехода к выбранному разделу.
 */
@Composable
fun AdminHomeScreen(onOpen: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AdminHeader(
            "Центр управления",
            "Системные настройки, пользователи, отчёты и глобальные колоды"
        )

        sections.forEach { section ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpen(section.route) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(section.icon, style = MaterialTheme.typography.headlineMedium)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(section.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            section.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    Text("›", style = MaterialTheme.typography.headlineSmall, color = TextMuted)
                }
            }
        }
    }
}