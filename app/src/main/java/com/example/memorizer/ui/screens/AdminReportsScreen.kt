package com.example.memorizer.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.remote.model.ActivityRow
import com.example.memorizer.data.repository.ReportFormat
import com.example.memorizer.ui.theme.Card
import com.example.memorizer.ui.theme.Cyan
import com.example.memorizer.ui.theme.OutlinedButton
import com.example.memorizer.ui.theme.PurpleLight
import com.example.memorizer.ui.theme.RoseLight
import com.example.memorizer.ui.theme.StatTile
import com.example.memorizer.ui.theme.Success
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.viewmodel.AdminViewModel
import com.example.memorizer.ui.viewmodel.StatsPeriod
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Отображает экран формирования отчётов об активности пользователей.
 *
 * Позволяет выбирать период отчёта, просматривать статистику пользователей
 * и экспортировать результаты в форматы PDF и Excel.
 *
 * @param viewModel ViewModel для загрузки отчётов и выполнения экспорта.
 */
@Composable
fun AdminReportsScreen(viewModel: AdminViewModel) {
    val state by viewModel.report.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadReport()
    }

    /**
     * Открывает системный диалог выбора даты.
     *
     * @param initial Начальная дата для отображения в календаре.
     * @param onPicked Обработчик выбранной даты.
     */
    fun pickDate(initial: LocalDate, onPicked: (LocalDate) -> Unit) {
        DatePickerDialog(
            context,
            { _, year, month, day -> onPicked(LocalDate.of(year, month + 1, day)) },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        ).show()
    }

    val today = LocalDate.now(ZoneOffset.UTC)
    val report = state.report

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AdminHeader(
            "Отчёты об активности",
            "Активность пользователей за период, выгрузка в Excel и PDF."
        )

        // Быстрый выбор периода
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatsPeriod.values().forEach { period ->
                FilterChip(
                    selected = state.to == today && state.from == today.minusDays(period.days - 1L),
                    onClick = { viewModel.setReportPeriod(period.days) },
                    label = { Text(period.label) }
                )
            }
        }

        // Произвольные даты, как поля «с» и «по» на сайте
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    pickDate(state.from) { viewModel.setReportRange(it, state.to) }
                },
                modifier = Modifier.weight(1f)
            ) { Text("С: ${state.from}") }

            OutlinedButton(
                onClick = {
                    pickDate(state.to) { viewModel.setReportRange(state.from, it) }
                },
                modifier = Modifier.weight(1f)
            ) { Text("По: ${state.to}") }
        }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        if (report != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile("Пользователей", report.rows.size.toString(), Cyan, Modifier.weight(1f))
                StatTile(
                    "Ответов за период",
                    report.rows.sumOf { it.reviews }.toString(),
                    PurpleLight,
                    Modifier.weight(1f)
                )
            }

            Text(
                "Период: ${report.from} — ${report.to}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.exportReport(ReportFormat.PDF, reportsDir(context)) {
                            shareFile(context, it, ReportFormat.PDF.mimeType)
                        }
                    },
                    enabled = !state.isExporting,
                    modifier = Modifier.weight(1f)
                ) { Text("PDF") }

                OutlinedButton(
                    onClick = {
                        viewModel.exportReport(ReportFormat.EXCEL, reportsDir(context)) {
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
                    color = TextMuted
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = report.rows, key = { it.username }) { row ->
                    ActivityCard(row)
                }

                if (report.rows.isEmpty()) {
                    item { Text("За выбранный период данных нет", color = TextMuted) }
                }
            }
        }
    }
}

/**
 * Отображает карточку с информацией об активности отдельного пользователя.
 *
 * Показывает имя пользователя, роль, статус учётной записи, электронную почту,
 * количество занятий и ответов, точность ответов, опыт, серию и дату последней активности.
 *
 * @param row Данные об активности пользователя.
 */
@Composable
private fun ActivityCard(row: ActivityRow) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    row.username,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Pill(roleLabel(row.role), if (row.role == "ROLE_ADMIN") PurpleLight else Cyan)
                if (!row.active) {
                    Pill("Заблокирован", RoseLight)
                }
            }

            Text(
                row.email.ifBlank { "e-mail не указан" },
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Text(
                "Занятий: ${row.sessions} · Ответов: ${row.reviews} · " +
                        "Верных: ${row.correct} (${row.accuracy}%)",
                style = MaterialTheme.typography.bodyMedium,
                color = if (row.reviews > 0) Success else TextMuted
            )

            Text(
                "XP: ${row.xpPoints} · Серия: ${row.streak} · " +
                        "Активность: ${row.lastActivity ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}