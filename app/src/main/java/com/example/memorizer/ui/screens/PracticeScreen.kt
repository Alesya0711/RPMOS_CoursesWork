package com.example.memorizer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.memorizer.ui.theme.Button
import com.example.memorizer.ui.theme.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.memorizer.ui.theme.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.memorizer.ui.theme.GradientTitle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.remote.model.CardView

/**
 * Состояние тренировки: порядок карточек, номер текущей и число отмеченных как «знаю».
 *
 * @property order список карточек в порядке их предъявления;
 * @property index индекс текущей карточки;
 * @property known количество карточек, отмеченных как известные.
 */
data class PracticeState(
    val order: List<CardView>,
    val index: Int = 0,
    val known: Int = 0
) {
    /** Общее количество карточек в тренировке. */
    val total: Int get() = order.size

    /** Признак завершения текущего круга тренировки. */
    val finished: Boolean get() = index >= order.size

    /** Текущая карточка или null, если круг завершён. */
    val current: CardView? get() = order.getOrNull(index)

    /**
     * Фиксирует ответ на текущую карточку и переходит к следующей.
     *
     * @param knew true, если пользователь знает ответ, иначе false.
     * @return обновлённое состояние тренировки.
     */
    fun answer(knew: Boolean): PracticeState =
        if (finished) this else copy(index = index + 1, known = known + if (knew) 1 else 0)

    /** Новый круг: карточки перемешиваются заново, счёт обнуляется. */
    fun restart(): PracticeState = PracticeState(order.shuffled())
}

/**
 * Тренировка по карточкам колоды без сохранения прогресса. Работает на данных, уже загруженных
 * в приложение (в том числе из сохранённой копии без интернета). Сервер о ней ничего не знает:
 * интервалы повторения, XP и серия не меняются.
 *
 * @param deckName название колоды, отображаемое в заголовке экрана;
 * @param cards список карточек, используемых в тренировке;
 * @param onFinish обработчик завершения тренировки и возврата с экрана.
 */
@Composable
fun PracticeScreen(
    deckName: String,
    cards: List<CardView>,
    onFinish: () -> Unit
) {
    // Системная кнопка «назад» закрывает тренировку
    BackHandler(onBack = onFinish)

    var state by remember(cards) { mutableStateOf(PracticeState(cards.shuffled())) }
    var revealed by remember(cards) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GradientTitle(deckName, style = MaterialTheme.typography.headlineSmall)

        Text(
            "Тренировка без сохранения прогресса. Работает и без интернета.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val card = state.current

        if (card == null) {
            // Итоги круга
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Круг завершён", style = MaterialTheme.typography.titleLarge)
                    Text("Знаю: ${state.known} из ${state.total}")
                    Text(
                        "Прогресс не сохранён. Для учёта интервалов повторения, XP и серии " +
                                "используйте обычное обучение при наличии связи.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = {
                    state = state.restart()
                    revealed = false
                },
                enabled = state.total > 0,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Ещё один круг") }

            OutlinedButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text("Закончить")
            }
        } else {
            Text("Карточка ${state.index + 1} из ${state.total}")

            LinearProgressIndicator(
                progress = { state.index / state.total.toFloat() },
                modifier = Modifier.fillMaxWidth()
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Вопрос",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(card.question, style = MaterialTheme.typography.titleLarge)

                    if (revealed) {
                        Text(
                            "Ответ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(card.answer, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (!revealed) {
                Button(
                    onClick = { revealed = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Показать ответ") }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            state = state.answer(false)
                            revealed = false
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Не знаю") }

                    Button(
                        onClick = {
                            state = state.answer(true)
                            revealed = false
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Знаю") }
                }
            }
        }

        if (cards.isEmpty()) {
            Text(
                "В колоде нет карточек для тренировки.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}