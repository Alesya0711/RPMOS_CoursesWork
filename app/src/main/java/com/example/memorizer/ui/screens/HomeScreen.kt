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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.local.ConnectionState
import com.example.memorizer.ui.theme.Button
import com.example.memorizer.ui.theme.Card
import com.example.memorizer.ui.theme.Cyan
import com.example.memorizer.ui.theme.GradientTitle
import com.example.memorizer.ui.theme.PurpleLight
import com.example.memorizer.ui.theme.StatTile
import com.example.memorizer.ui.theme.StreakBadge
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.theme.XpBadge
import com.example.memorizer.ui.viewmodel.DeckViewModel
import com.example.memorizer.ui.viewmodel.ProfileViewModel
import com.example.memorizer.ui.viewmodel.StudyViewModel

/**
 * Главный экран приложения MEMORA.
 *
 * Отображает приветствие пользователя, показатели серии занятий и опыта,
 * информацию о карточках для повторения и новых карточках, а также список
 * пользовательских колод. Предоставляет переход к обучению и просмотру колод.
 *
 * @param profileViewModel модель представления профиля пользователя.
 * @param studyViewModel модель представления процесса обучения и статистики повторений.
 * @param deckViewModel модель представления пользовательских колод.
 * @param onStartStudy обработчик перехода к обучению.
 * @param onOpenDeck обработчик открытия колоды по её идентификатору.
 * @param onOpenDecks обработчик перехода к полному списку колод.
 */
@Composable
fun HomeScreen(
    profileViewModel: ProfileViewModel,
    studyViewModel: StudyViewModel,
    deckViewModel: DeckViewModel,
    onStartStudy: () -> Unit,
    onOpenDeck: (Long) -> Unit,
    onOpenDecks: () -> Unit
) {
    val profileState by profileViewModel.uiState.collectAsState()
    val studyState by studyViewModel.uiState.collectAsState()
    val deckState by deckViewModel.uiState.collectAsState()
    val connection by ConnectionState.status.collectAsState()

    // Данные обновляются каждый раз, когда пользователь возвращается на главную
    LaunchedEffect(Unit) {
        profileViewModel.load()
        studyViewModel.loadOverview()
        deckViewModel.loadDecks()
    }

    val profile = profileState.profile
    val overview = studyState.overview
    val available = (overview?.dueCount ?: 0L) + (overview?.newCount ?: 0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Приветствие
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GradientTitle(
                text = if (profile != null) "Привет, ${profile.username}!" else "Добро пожаловать!"
            )
            Text(
                text = "Учитесь эффективно и запоминайте больше.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }

        // Серия и опыт
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StreakBadge("🔥 ${profile?.currentStreak ?: 0} дн.")
            XpBadge("⚡ ${profile?.xpPoints ?: 0} XP")
        }

        // Блок обучения
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xCC1E1B4B))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (available > 0) "Время повторять!" else "На сегодня всё",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(
                        label = "К повторению",
                        value = overview?.dueCount?.toString() ?: "—",
                        accent = Cyan,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Новых карточек",
                        value = overview?.newCount?.toString() ?: "—",
                        accent = PurpleLight,
                        modifier = Modifier.weight(1f)
                    )
                }

                val hint = when {
                    overview == null && studyState.error != null -> studyState.error
                    overview != null && available == 0L ->
                        "Карточек для повторения нет. Загляните позже или добавьте новые."
                    else -> null
                }
                if (hint != null) {
                    Text(hint, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }

                Button(
                    onClick = onStartStudy,
                    enabled = available > 0 && !connection.offline,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Начать обучение")
                }

                if (connection.offline) {
                    Text(
                        "Обучение с сохранением прогресса доступно при наличии связи. " +
                                "Без интернета можно открыть колоду и запустить тренировку без сохранения.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        // Мои колоды
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Мои колоды", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onOpenDecks) {
                Text("Все колоды")
            }
        }

        if (deckState.myDecks.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Колод пока нет", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Создайте свою первую колоду или подпишитесь на публичную.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        } else {
            deckState.myDecks.take(3).forEach { deck ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenDeck(deck.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(deck.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Карточек: ${deck.cardCount}",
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
}