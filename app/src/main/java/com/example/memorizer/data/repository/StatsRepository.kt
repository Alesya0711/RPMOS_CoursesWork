package com.example.memorizer.data.repository

import android.content.Context
import com.example.memorizer.data.local.ResponseCache
import com.example.memorizer.data.remote.RetrofitClient
import com.example.memorizer.data.remote.errorMessage
import com.example.memorizer.data.remote.model.StatsReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Форматы файлов для экспорта статистических отчётов.
 *
 * @property extension расширение файла
 * @property mimeType MIME-тип файла
 */
enum class ReportFormat(val extension: String, val mimeType: String) {
    PDF("pdf", "application/pdf"),
    EXCEL("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
}

/**
 * Репозиторий для получения статистики и экспорта отчётов.
 *
 * Выполняет запросы к API, использует кэш для хранения статистики
 * и сохраняет сформированные отчёты в файлы.
 */
class StatsRepository(context: Context) {

    private val api = RetrofitClient.createStatsApi(context)
    private val cache = ResponseCache.get(context)

    /** Ключ копии зависит от длины периода, а не от дат, чтобы вчерашняя копия подходила сегодня. */
    /**
     * Получает статистику за указанный период с учётом выбранных фильтров.
     *
     * @param from начальная дата периода
     * @param to конечная дата периода
     * @param deckId идентификатор колоды для фильтрации
     * @param tag тег для фильтрации
     * @return отчёт со статистическими данными
     */
    suspend fun getStats(
        from: String?,
        to: String?,
        deckId: Long?,
        tag: String?
    ): StatsReport {
        val days = if (from != null && to != null) {
            ChronoUnit.DAYS.between(LocalDate.parse(from), LocalDate.parse(to))
        } else {
            -1L
        }

        return cache.load("stats:$days:$deckId:$tag") { fetchStats(from, to, deckId, tag) }
    }

    /**
     * Загружает статистические данные с сервера.
     *
     * @param from начальная дата периода
     * @param to конечная дата периода
     * @param deckId идентификатор колоды для фильтрации
     * @param tag тег для фильтрации
     * @return отчёт со статистическими данными
     */
    private suspend fun fetchStats(
        from: String?,
        to: String?,
        deckId: Long?,
        tag: String?
    ): StatsReport {
        val response = api.getStats(from, to, deckId, tag)

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось загрузить статистику"))
        }

        return response.body() ?: throw Exception("Сервер не вернул статистику")
    }

    /** Скачивает отчёт за тот же период и с теми же фильтрами, что показаны на экране. */
    /**
     * Загружает отчёт в выбранном формате и сохраняет его в указанную директорию.
     *
     * @param format формат экспортируемого отчёта
     * @param report статистические данные с параметрами периода и фильтрации
     * @param directory директория для сохранения файла
     * @return файл с загруженным отчётом
     */
    suspend fun downloadReport(
        format: ReportFormat,
        report: StatsReport,
        directory: File
    ): File = withContext(Dispatchers.IO) {
        val response = when (format) {
            ReportFormat.PDF -> api.exportPdf(report.from, report.to, report.deckId, report.tag)
            ReportFormat.EXCEL -> api.exportExcel(report.from, report.to, report.deckId, report.tag)
        }

        if (!response.isSuccessful) {
            throw Exception(response.errorMessage("Не удалось получить отчёт"))
        }

        val body = response.body() ?: throw Exception("Сервер не вернул отчёт")

        // Если сессия истекла, сервер отдаёт страницу входа вместо файла
        val type = body.contentType()?.toString().orEmpty()
        val looksRight = when (format) {
            ReportFormat.PDF -> type.contains("pdf")
            ReportFormat.EXCEL -> type.contains("spreadsheet") || type.contains("excel")
        }
        if (!looksRight) {
            throw Exception("Сервер вернул не отчёт. Войдите в приложение заново")
        }

        directory.mkdirs()
        val file = File(directory, "report_${report.from}_${report.to}.${format.extension}")

        body.byteStream().use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }

        file
    }
}