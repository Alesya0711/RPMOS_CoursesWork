package com.example.memorizer.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.memorizer.ui.theme.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.memorizer.ui.theme.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.memorizer.ui.theme.GradientTitle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.memorizer.data.remote.model.DailyStat
import com.example.memorizer.data.remote.model.DeckStat
import com.example.memorizer.data.remote.model.JournalRow
import com.example.memorizer.data.repository.ReportFormat
import com.example.memorizer.ui.viewmodel.StatsPeriod
import com.example.memorizer.ui.viewmodel.StatsViewModel
import java.io.File

/**
 * Отображает статистику обучения пользователя за выбранный период.
 *
 * Экран содержит основные показатели, график активности, статистику по колодам,
 * журнал ответов и функции экспорта отчёта в PDF и Excel.
 *
 * @param viewModel модель представления, предоставляющая статистику и управляющая фильтрами и экспортом.
 */
@Composable
fun StatsScreen(viewModel: StatsViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    val report = state.report

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GradientTitle("Статистика")

        // Период
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatsPeriod.values().forEach { period ->
                FilterChip(
                    selected = state.period == period,
                    onClick = { viewModel.setPeriod(period) },
                    label = { Text(period.label) }
                )
            }
        }

        // Фильтры по колоде и тегу
        if (report != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterDropdown(
                    label = "Колода",
                    selectedText = report.deckOptions.firstOrNull { it.id == state.deckId }?.title
                        ?: "Все",
                    options = listOf<Pair<Long?, String>>(null to "Все колоды") +
                            report.deckOptions.map { it.id to it.title },
                    onSelect = { viewModel.setDeck(it) },
                    modifier = Modifier.weight(1f)
                )

                FilterDropdown(
                    label = "Тег",
                    selectedText = state.tag ?: "Все",
                    options = listOf<Pair<String?, String>>(null to "Все теги") +
                            report.tagOptions.map { it to it },
                    onSelect = { viewModel.setTag(it) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        if (report != null) {
            Text(
                "Период: ${report.from} — ${report.to}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Основные показатели
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard("Ответов", report.totalReviews.toString(), Modifier.weight(1f))
                MetricCard("Верных", "${report.accuracy}%", Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard("Занятий", report.sessions.toString(), Modifier.weight(1f))
                MetricCard("Активных дней", report.activeDays.toString(), Modifier.weight(1f))
            }

            // Состояние карточек
            Text("Карточки", style = MaterialTheme.typography.titleLarge)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Всего: ${report.cardsTotal}")
                    Text(
                        "Новые: ${report.cardsNew} · В изучении: ${report.cardsLearning} · " +
                                "На повторении: ${report.cardsReview}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    LinearProgressIndicator(
                        progress = { (report.learnedPercent.coerceIn(0, 100)) / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Выучено: ${report.learnedPercent}%",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // График по дням
            Text("Ответы по дням", style = MaterialTheme.typography.titleLarge)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (report.totalReviews == 0L) {
                        Text(
                            "За выбранный период ответов нет.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        DailyChart(report.daily)
                    }
                }
            }

            // По колодам
            if (report.byDeck.isNotEmpty()) {
                Text("По колодам", style = MaterialTheme.typography.titleLarge)
                report.byDeck.forEach { DeckStatRow(it) }
            }

            // Журнал
            if (report.journal.isNotEmpty()) {
                Text("Последние ответы", style = MaterialTheme.typography.titleLarge)
                report.journal
                    .sortedByDescending { it.reviewedAt }
                    .take(5)
                    .forEach { JournalItem(it) }

                if (report.journal.size > 5) {
                    Text(
                        "Показаны последние 5 из ${report.journal.size}. Полный журнал есть в отчёте.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Выгрузка
            Text("Отчёт", style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.export(ReportFormat.PDF, reportsDir(context)) {
                            shareFile(context, it, ReportFormat.PDF.mimeType)
                        }
                    },
                    enabled = !state.isExporting,
                    modifier = Modifier.weight(1f)
                ) { Text("PDF") }

                OutlinedButton(
                    onClick = {
                        viewModel.export(ReportFormat.EXCEL, reportsDir(context)) {
                            shareFile(context, it, ReportFormat.EXCEL.mimeType)
                        }
                    },
                    enabled = !state.isExporting,
                    modifier = Modifier.weight(1f)
                ) { Text("Excel") }
            }

            if (state.isExporting) {
                Text(
                    "Формирование отчёта...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Отображает отдельную карточку с числовым показателем статистики.
 *
 * @param title название показателя.
 * @param value значение показателя.
 * @param modifier модификатор оформления и расположения карточки.
 */
@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Выпадающий список для фильтра: пары «значение — подпись». */
@Composable
private fun <T> FilterDropdown(
    label: String,
    selectedText: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$label: $selectedText", maxLines = 1)
        }

        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (value, title) ->
                DropdownMenuItem(
                    text = { Text(title) },
                    onClick = {
                        open = false
                        onSelect(value)
                    }
                )
            }
        }
    }
}

/** Столбчатый график: верные ответы и ошибки за каждый день периода. */
@Composable
private fun DailyChart(daily: List<DailyStat>) {
    val maxReviews = (daily.maxOfOrNull { it.reviews } ?: 0L).coerceAtLeast(1L).toFloat()
    val correctColor = MaterialTheme.colorScheme.primary
    val wrongColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
    val axisColor = MaterialTheme.colorScheme.outlineVariant

    Text(
        "Максимум за день: ${maxReviews.toLong()}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        if (daily.isEmpty()) return@Canvas

        val slot = size.width / daily.size
        val barWidth = (slot * 0.7f).coerceAtLeast(1f)

        drawLine(
            color = axisColor,
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 1.dp.toPx()
        )

        daily.forEachIndexed { index, day ->
            val x = index * slot + (slot - barWidth) / 2f
            val totalHeight = size.height * day.reviews.toFloat() / maxReviews
            val correctHeight = size.height * day.correct.toFloat() / maxReviews

            // Ошибки рисуются над верными ответами
            drawRect(
                color = wrongColor,
                topLeft = Offset(x, size.height - totalHeight),
                size = Size(barWidth, totalHeight - correctHeight)
            )
            drawRect(
                color = correctColor,
                topLeft = Offset(x, size.height - correctHeight),
                size = Size(barWidth, correctHeight)
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(daily.first().label, style = MaterialTheme.typography.bodySmall)
        Text(daily.last().label, style = MaterialTheme.typography.bodySmall)
    }

    Text(
        "■ верные  ■ ошибки",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/**
 * Отображает статистику ответов по отдельной колоде.
 *
 * @param stat статистические данные колоды, включая количество ответов и точность.
 */
@Composable
private fun DeckStatRow(stat: DeckStat) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(stat.deckTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                "Ответов: ${stat.reviews} · верных: ${stat.correct} (${stat.accuracy}%)",
                style = MaterialTheme.typography.bodySmall
            )
            LinearProgressIndicator(
                progress = { stat.accuracy.coerceIn(0, 100) / 100f },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Отображает одну запись журнала ответов пользователя.
 *
 * @param row данные о карточке, результате ответа и времени выполнения.
 */
@Composable
private fun JournalItem(row: JournalRow) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    // 2026-11-25T10:15:30Z -> 2026-11-25 10:15
                    row.reviewedAt.take(16).replace('T', ' '),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (row.correct) "✓ верно" else "✗ ошибка",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (row.correct) Color(0xFF34D399) else MaterialTheme.colorScheme.error
                )
            }
            Text(row.question, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
            Text(
                row.deckTitle + if (!row.userInput.isNullOrBlank()) " · ответ: ${row.userInput}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

/**
 * Возвращает каталог кэша, предназначенный для сохранения сформированных отчётов.
 *
 * @param context контекст приложения.
 * @return объект File, указывающий на каталог reports.
 */
internal fun reportsDir(context: Context): File = File(context.cacheDir, "reports")

/** Открывает системное меню «Поделиться», откуда отчёт можно открыть или сохранить. */
internal fun shareFile(context: Context, file: File, mimeType: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(Intent.createChooser(intent, "Отчёт"))
}