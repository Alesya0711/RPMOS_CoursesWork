package com.example.memorizer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.memorizer.ui.theme.Button
import com.example.memorizer.ui.theme.Card
import com.example.memorizer.ui.theme.Cyan
import com.example.memorizer.ui.theme.GradeForgot
import com.example.memorizer.ui.theme.GradeHard
import com.example.memorizer.ui.theme.GradeRemembered
import com.example.memorizer.ui.theme.GradientTitle
import com.example.memorizer.ui.theme.PurpleLight
import com.example.memorizer.ui.theme.RoseLight
import com.example.memorizer.ui.theme.SolidButton
import com.example.memorizer.ui.theme.StatTile
import com.example.memorizer.ui.theme.Success
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.viewmodel.StudyViewModel

/** Крупная карточка с вопросом или ответом, оформленная в виде флип-карточки. */
@Composable
private fun FlashcardBox(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 200.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xCC1E1B4B), Color(0xF216182E))
                )
            )
            .border(1.dp, Color(0x59A855F7), shape)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        content()
    }
}

/**
 * Отображает экран учебного занятия с карточками, проверкой ответов и итогами.
 *
 * @param deckName название колоды, используемое для отображения заголовка занятия;
 * @param deckId идентификатор колоды для запуска занятия или null для общего режима;
 * @param viewModel модель представления, управляющая состоянием и действиями занятия;
 * @param onFinish обработчик завершения занятия и возврата с экрана.
 */
@Composable
fun StudyScreen(
    deckName: String,
    deckId: Long?,
    viewModel: StudyViewModel,
    onFinish: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val card = state.currentCard

    var answerVisible by remember { mutableStateOf(false) }
    var typedInput by remember { mutableStateOf("") }

    LaunchedEffect(deckId) {
        viewModel.startStudy(deckId)
    }

    LaunchedEffect(card?.cardId) {
        answerVisible = false
        typedInput = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        // Загрузка
        if (state.isLoading) {
            CircularProgressIndicator()
            Text("Загрузка...", color = TextMuted)
            return@Column
        }

        // Завершение занятия
        val summary = state.summary
        if (summary != null) {
            GradientTitle("Занятие завершено!")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile("Карточек", summary.answered.toString(), Cyan, Modifier.weight(1f))
                StatTile("Верных", summary.correct.toString(), Success, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile("Опыт, XP", "+${summary.xpEarned}", PurpleLight, Modifier.weight(1f))
                StatTile("Серия, дн.", summary.streak.toString(), Color(0xFFF59E0B), Modifier.weight(1f))
            }

            if (summary.newAchievements.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Новые достижения", style = MaterialTheme.typography.titleMedium)
                        summary.newAchievements.forEach {
                            Text("🏆 $it")
                        }
                    }
                }
            }

            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text("Вернуться")
            }

            return@Column
        }

        // Ошибка или отсутствие карточек
        if (card == null) {
            Text(
                text = state.error ?: "Нет доступных карточек",
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )

            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text("Вернуться")
            }

            return@Column
        }

        // Заголовок и прогресс
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = card.deckTitle.ifBlank { deckName },
                    style = MaterialTheme.typography.titleMedium
                )
                Text("${card.number} / ${card.total}", color = TextMuted)
            }

            LinearProgressIndicator(
                progress = { (card.number - 1).coerceAtLeast(0) / card.total.coerceAtLeast(1).toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50)),
                color = PurpleLight,
                trackColor = Color(0x33FFFFFF)
            )
        }

        // Вопрос (и ответ после раскрытия)
        FlashcardBox {
            Text(
                text = card.question,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )

            if (!card.typed && (answerVisible || state.answerResult != null)) {
                Text(
                    text = card.answer ?: "",
                    modifier = Modifier.padding(top = 20.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = Cyan,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (card.typed) {
            // Карточка с вводом ответа
            OutlinedTextField(
                value = typedInput,
                onValueChange = { typedInput = it },
                label = { Text("Введите ответ") },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.answerResult == null
            )

            if (state.answerResult == null) {
                Button(
                    onClick = {
                        viewModel.submitAnswer(
                            cardId = card.cardId,
                            grade = null,
                            input = typedInput
                        )
                    },
                    enabled = typedInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Проверить ответ")
                }
            }
        } else {
            // Обычная карточка
            if (!answerVisible && state.answerResult == null) {
                Button(
                    onClick = { answerVisible = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Показать ответ")
                }
            }

            // Оценка ответа, цвета как на сайте
            if (answerVisible && state.answerResult == null) {
                Text(
                    "Насколько хорошо вы помните ответ?",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SolidButton(
                        onClick = { viewModel.submitAnswer(card.cardId, "FORGOT") },
                        color = GradeForgot,
                        modifier = Modifier.weight(1f)
                    ) { Text("Забыл") }

                    SolidButton(
                        onClick = { viewModel.submitAnswer(card.cardId, "HARD") },
                        color = GradeHard,
                        modifier = Modifier.weight(1f)
                    ) { Text("Сложно") }

                    SolidButton(
                        onClick = { viewModel.submitAnswer(card.cardId, "REMEMBERED") },
                        color = GradeRemembered,
                        modifier = Modifier.weight(1f)
                    ) { Text("Помню") }
                }
            }
        }

        // Результат проверки
        state.answerResult?.let { result ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (result.correct) Color(0x33059669) else Color(0x33E11D48)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (result.correct) "Правильно!" else "Неправильно",
                        color = if (result.correct) Success else RoseLight,
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (card.typed) {
                        Text("Правильный ответ: ${result.correctAnswer}")
                    }

                    Text(
                        "Следующее повторение: ${result.nextIntervalText}",
                        color = TextMuted
                    )
                }
            }

            Button(
                onClick = { viewModel.loadNextCard() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Следующая карточка")
            }
        }

        TextButton(onClick = { viewModel.finishStudy() }) {
            Text("Завершить занятие")
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        }
    }
}