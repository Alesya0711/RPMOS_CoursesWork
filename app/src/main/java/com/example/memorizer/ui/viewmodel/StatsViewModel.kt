package com.example.memorizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.memorizer.data.remote.userMessage
import com.example.memorizer.data.remote.model.StatsReport
import com.example.memorizer.data.repository.ReportFormat
import com.example.memorizer.data.repository.StatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.ZoneOffset

/** Быстрый выбор периода. Сервер ограничивает период 366 днями. */
enum class StatsPeriod(val days: Int, val label: String) {
    WEEK(7, "7 дн."),
    MONTH(30, "30 дн."),
    QUARTER(90, "90 дн."),
    YEAR(365, "Год")
}

/**
 * Состояние пользовательского интерфейса для отображения статистики.
 *
 * @property report загруженный отчёт со статистическими данными.
 * @property period выбранный период статистики.
 * @property deckId идентификатор колоды для фильтрации или null, если фильтр не задан.
 * @property tag тег для фильтрации или null, если фильтр не задан.
 * @property isLoading признак загрузки статистики.
 * @property isExporting признак формирования и скачивания отчёта.
 * @property error сообщение об ошибке.
 */
data class StatsUiState(
    val report: StatsReport? = null,
    val period: StatsPeriod = StatsPeriod.MONTH,
    val deckId: Long? = null,
    val tag: String? = null,
    val isLoading: Boolean = false,
    val isExporting: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel для загрузки, фильтрации и экспорта статистики обучения.
 *
 * @param application экземпляр приложения для инициализации репозитория.
 */
class StatsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StatsRepository(application.applicationContext)

    /** Внутреннее изменяемое состояние экрана статистики. */
    private val _uiState = MutableStateFlow(StatsUiState())

    /** Состояние экрана статистики, доступное для наблюдения. */
    val uiState: StateFlow<StatsUiState> = _uiState

    /**
     * Загружает статистический отчёт с учётом выбранного периода и фильтров.
     *
     * Границы периода рассчитываются по UTC.
     */
    fun load() {
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Сервер считает дни по UTC, поэтому границы периода берём тоже в UTC
                val to = LocalDate.now(ZoneOffset.UTC)
                val from = to.minusDays(state.period.days - 1L)

                val report = repository.getStats(
                    from = from.toString(),
                    to = to.toString(),
                    deckId = state.deckId,
                    tag = state.tag
                )

                _uiState.value = _uiState.value.copy(report = report, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить статистику")
                )
            }
        }
    }

    /**
     * Устанавливает период отображения статистики и загружает обновлённый отчёт.
     *
     * @param period выбранный период.
     */
    fun setPeriod(period: StatsPeriod) {
        _uiState.value = _uiState.value.copy(period = period)
        load()
    }

    /**
     * Устанавливает фильтр по учебной колоде и обновляет статистику.
     *
     * @param deckId идентификатор колоды или null для сброса фильтра.
     */
    fun setDeck(deckId: Long?) {
        _uiState.value = _uiState.value.copy(deckId = deckId)
        load()
    }

    /**
     * Устанавливает фильтр по тегу и обновляет статистику.
     *
     * @param tag название тега или null для сброса фильтра.
     */
    fun setTag(tag: String?) {
        _uiState.value = _uiState.value.copy(tag = tag)
        load()
    }

    /** Скачивает отчёт и передаёт файл в onReady, чтобы экран мог им поделиться. */
    fun export(format: ReportFormat, directory: File, onReady: (File) -> Unit) {
        val report = _uiState.value.report ?: return
        if (_uiState.value.isExporting) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isExporting = true, error = null)

            try {
                val file = repository.downloadReport(format, report, directory)
                _uiState.value = _uiState.value.copy(isExporting = false)
                onReady(file)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isExporting = false,
                    error = e.userMessage("Не удалось получить отчёт")
                )
            }
        }
    }

    /** Сбрасывает данные при выходе из аккаунта. */
    fun reset() {
        _uiState.value = StatsUiState()
    }
}