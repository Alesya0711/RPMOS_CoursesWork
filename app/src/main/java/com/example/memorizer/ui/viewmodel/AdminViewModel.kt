package com.example.memorizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.memorizer.data.remote.model.AchievementAdminView
import com.example.memorizer.data.remote.model.AchievementForm
import com.example.memorizer.data.remote.model.ActivityReport
import com.example.memorizer.data.remote.model.AdminUserView
import com.example.memorizer.data.remote.model.CardTypeView
import com.example.memorizer.data.remote.model.ConditionOption
import com.example.memorizer.data.remote.model.ReminderStatus
import com.example.memorizer.data.remote.userMessage
import com.example.memorizer.data.repository.AdminRepository
import com.example.memorizer.data.repository.ReportFormat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Состояние раздела управления пользователями.
 *
 * @property users список пользователей.
 * @property isLoading признак выполнения загрузки данных.
 * @property error сообщение об ошибке.
 * @property message информационное сообщение о результате операции.
 */
data class AdminUsersState(
    val users: List<AdminUserView> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

/**
 * Состояние раздела управления типами карточек.
 *
 * @property types список доступных типов карточек.
 * @property isLoading признак выполнения загрузки данных.
 * @property error сообщение об ошибке.
 * @property message информационное сообщение о результате операции.
 */
data class AdminCardTypesState(
    val types: List<CardTypeView> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

/**
 * Состояние раздела управления достижениями.
 *
 * @property achievements список достижений.
 * @property conditions список условий получения достижений.
 * @property isLoading признак выполнения загрузки данных.
 * @property error сообщение об ошибке.
 * @property message информационное сообщение о результате операции.
 */
data class AdminAchievementsState(
    val achievements: List<AchievementAdminView> = emptyList(),
    val conditions: List<ConditionOption> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

/**
 * Состояние раздела отчёта об активности.
 *
 * @property from начальная дата отчётного периода.
 * @property to конечная дата отчётного периода.
 * @property report сформированный отчёт.
 * @property isLoading признак загрузки отчёта.
 * @property isExporting признак выполнения экспорта отчёта.
 * @property error сообщение об ошибке.
 */
data class AdminReportState(
    val from: LocalDate,
    val to: LocalDate,
    val report: ActivityReport? = null,
    val isLoading: Boolean = false,
    val isExporting: Boolean = false,
    val error: String? = null
)

/**
 * Состояние раздела управления напоминаниями.
 *
 * @property status текущий статус рассылки.
 * @property isLoading признак загрузки состояния рассылки.
 * @property isRunning признак выполнения рассылки.
 * @property error сообщение об ошибке.
 * @property message информационное сообщение о результате операции.
 */
data class AdminRemindersState(
    val status: ReminderStatus? = null,
    val isLoading: Boolean = false,
    val isRunning: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

/** Состояние всех разделов панели администратора. Каждый раздел хранится отдельно. */
/**
 * ViewModel панели администратора.
 *
 * Управляет состоянием разделов администрирования, взаимодействует с репозиторием
 * и предоставляет интерфейсу данные через потоки StateFlow.
 *
 * @param application контекст приложения, необходимый для создания репозитория.
 */
class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AdminRepository(application.applicationContext)

    /** Состояние раздела управления пользователями. */
    private val _users = MutableStateFlow(AdminUsersState())
    val users: StateFlow<AdminUsersState> = _users

    /** Состояние раздела управления типами карточек. */
    private val _cardTypes = MutableStateFlow(AdminCardTypesState())
    val cardTypes: StateFlow<AdminCardTypesState> = _cardTypes

    /** Состояние раздела управления достижениями. */
    private val _achievements = MutableStateFlow(AdminAchievementsState())
    val achievements: StateFlow<AdminAchievementsState> = _achievements

    /** Состояние отчёта об активности. */
    private val _report = MutableStateFlow(defaultReportState())
    val report: StateFlow<AdminReportState> = _report

    /** Состояние управления напоминаниями. */
    private val _reminders = MutableStateFlow(AdminRemindersState())
    val reminders: StateFlow<AdminRemindersState> = _reminders

    // ---------------------------------------------------------------- Пользователи

    /**
     * Загружает список пользователей и обновляет состояние раздела.
     * При выполнении запроса устанавливает признак загрузки, а при ошибке сохраняет сообщение.
     */
    fun loadUsers() {
        viewModelScope.launch {
            _users.value = _users.value.copy(isLoading = true, error = null, message = null)

            try {
                _users.value = _users.value.copy(users = repository.users(), isLoading = false)
            } catch (e: Exception) {
                _users.value = _users.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить пользователей")
                )
            }
        }
    }

    /**
     * Выполняет операцию над пользователем и обновляет список после её успешного завершения.
     *
     * @param success сообщение об успешном выполнении операции.
     * @param failure сообщение об ошибке операции.
     * @param action приостанавливаемое действие над пользователем.
     */
    private fun userAction(success: String, failure: String, action: suspend () -> Unit) {
        viewModelScope.launch {
            _users.value = _users.value.copy(error = null, message = null)

            try {
                action()
                _users.value = _users.value.copy(users = repository.users(), message = success)
            } catch (e: Exception) {
                _users.value = _users.value.copy(error = e.userMessage(failure))
            }
        }
    }

    /**
     * Изменяет статус активности пользователя.
     *
     * @param id идентификатор пользователя.
     * @param active новое состояние активности пользователя.
     */
    fun setUserActive(id: Long, active: Boolean) = userAction(
        success = if (active) "Пользователь разблокирован" else "Пользователь заблокирован",
        failure = "Не удалось изменить статус"
    ) { repository.setUserActive(id, active) }

    /**
     * Изменяет роль пользователя.
     *
     * @param id идентификатор пользователя.
     * @param makeAdmin признак назначения роли администратора.
     */
    fun changeUserRole(id: Long, makeAdmin: Boolean) = userAction(
        success = "Роль изменена",
        failure = "Не удалось изменить роль"
    ) { repository.changeRole(id, if (makeAdmin) "ROLE_ADMIN" else "ROLE_USER") }

    /** onResult получает null при успехе или текст ошибки (для показа в диалоге). */
    /**
     * Сбрасывает пароль выбранного пользователя.
     *
     * @param id идентификатор пользователя.
     * @param password новый пароль.
     * @param onResult callback с null при успехе или текстом ошибки.
     */
    fun resetPassword(id: Long, password: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                repository.resetPassword(id, password)
                _users.value = _users.value.copy(error = null, message = "Пароль пользователя изменён")
                onResult(null)
            } catch (e: Exception) {
                onResult(e.userMessage("Не удалось сменить пароль"))
            }
        }
    }

    // ---------------------------------------------------------------- Типы карточек

    /**
     * Загружает список типов карточек и обновляет состояние раздела.
     */
    fun loadCardTypes() {
        viewModelScope.launch {
            _cardTypes.value = _cardTypes.value.copy(isLoading = true, error = null, message = null)

            try {
                _cardTypes.value = _cardTypes.value.copy(
                    types = repository.cardTypes(),
                    isLoading = false
                )
            } catch (e: Exception) {
                _cardTypes.value = _cardTypes.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить типы карточек")
                )
            }
        }
    }

    /** Создаёт тип (id == null) или переименовывает существующий. onResult: null или текст ошибки. */
    /**
     * Создаёт новый тип карточки или изменяет название существующего.
     *
     * @param id идентификатор типа карточки; null означает создание нового типа.
     * @param name название типа карточки.
     * @param onResult callback с null при успехе или текстом ошибки.
     */
    fun saveCardType(id: Long?, name: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                if (id == null) repository.createCardType(name) else repository.renameCardType(id, name)

                _cardTypes.value = _cardTypes.value.copy(
                    types = repository.cardTypes(),
                    error = null,
                    message = if (id == null) "Тип добавлен" else "Изменения сохранены"
                )
                onResult(null)
            } catch (e: Exception) {
                onResult(e.userMessage("Не удалось сохранить тип"))
            }
        }
    }

    /**
     * Удаляет тип карточки и обновляет список после успешного выполнения операции.
     *
     * @param id идентификатор удаляемого типа карточки.
     */
    fun deleteCardType(id: Long) {
        viewModelScope.launch {
            _cardTypes.value = _cardTypes.value.copy(error = null, message = null)

            try {
                repository.deleteCardType(id)
                _cardTypes.value = _cardTypes.value.copy(
                    types = repository.cardTypes(),
                    message = "Тип удалён"
                )
            } catch (e: Exception) {
                _cardTypes.value = _cardTypes.value.copy(error = e.userMessage("Не удалось удалить тип"))
            }
        }
    }

    // ---------------------------------------------------------------- Достижения

    /**
     * Загружает список достижений и доступные условия их получения.
     */
    fun loadAchievements() {
        viewModelScope.launch {
            _achievements.value = _achievements.value.copy(isLoading = true, error = null, message = null)

            try {
                _achievements.value = _achievements.value.copy(
                    achievements = repository.achievements(),
                    conditions = repository.conditions(),
                    isLoading = false
                )
            } catch (e: Exception) {
                _achievements.value = _achievements.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить достижения")
                )
            }
        }
    }

    /** Создаёт достижение (id == null) или обновляет существующее. */
    /**
     * Создаёт новое достижение или обновляет существующее.
     *
     * @param id идентификатор достижения; null означает создание нового.
     * @param form данные формы достижения.
     * @param onResult callback с null при успехе или текстом ошибки.
     */
    fun saveAchievement(id: Long?, form: AchievementForm, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                if (id == null) {
                    repository.createAchievement(form)
                } else {
                    repository.updateAchievement(id, form)
                }

                _achievements.value = _achievements.value.copy(
                    achievements = repository.achievements(),
                    error = null,
                    message = if (id == null) "Достижение добавлено" else "Изменения сохранены"
                )
                onResult(null)
            } catch (e: Exception) {
                onResult(e.userMessage("Не удалось сохранить достижение"))
            }
        }
    }

    /**
     * Удаляет достижение и обновляет список после успешного выполнения операции.
     *
     * @param id идентификатор удаляемого достижения.
     */
    fun deleteAchievement(id: Long) {
        viewModelScope.launch {
            _achievements.value = _achievements.value.copy(error = null, message = null)

            try {
                repository.deleteAchievement(id)
                _achievements.value = _achievements.value.copy(
                    achievements = repository.achievements(),
                    message = "Достижение удалено"
                )
            } catch (e: Exception) {
                _achievements.value = _achievements.value.copy(
                    error = e.userMessage("Не удалось удалить достижение")
                )
            }
        }
    }

    // ---------------------------------------------------------------- Отчёт об активности

    /**
     * Загружает отчёт об активности за выбранный период.
     */
    fun loadReport() {
        val state = _report.value

        viewModelScope.launch {
            _report.value = _report.value.copy(isLoading = true, error = null)

            try {
                val report = repository.report(state.from.toString(), state.to.toString())
                _report.value = _report.value.copy(report = report, isLoading = false)
            } catch (e: Exception) {
                _report.value = _report.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить отчёт")
                )
            }
        }
    }

    /**
     * Устанавливает даты начала и окончания отчётного периода и загружает отчёт.
     *
     * @param from начальная дата периода.
     * @param to конечная дата периода.
     */
    fun setReportRange(from: LocalDate, to: LocalDate) {
        _report.value = _report.value.copy(from = from, to = to)
        loadReport()
    }

    /** Быстрый выбор периода: последние days дней, включая сегодняшний (по UTC, как на сервере). */
    /**
     * Устанавливает отчётный период относительно текущей даты UTC.
     *
     * @param days количество дней в отчётном периоде, включая сегодняшний день.
     */
    fun setReportPeriod(days: Int) {
        val today = LocalDate.now(ZoneOffset.UTC)
        setReportRange(today.minusDays(days - 1L), today)
    }

    /**
     * Экспортирует отчёт в выбранном формате.
     *
     * @param format формат экспортируемого отчёта.
     * @param directory каталог для сохранения файла.
     * @param onReady callback, вызываемый после успешного создания файла.
     */
    fun exportReport(format: ReportFormat, directory: File, onReady: (File) -> Unit) {
        val state = _report.value
        if (state.isExporting) return

        viewModelScope.launch {
            _report.value = _report.value.copy(isExporting = true, error = null)

            try {
                val file = repository.downloadReport(
                    format, state.from.toString(), state.to.toString(), directory
                )
                _report.value = _report.value.copy(isExporting = false)
                onReady(file)
            } catch (e: Exception) {
                _report.value = _report.value.copy(
                    isExporting = false,
                    error = e.userMessage("Не удалось получить отчёт")
                )
            }
        }
    }

    // ---------------------------------------------------------------- Напоминания

    /**
     * Загружает текущее состояние рассылки напоминаний.
     */
    fun loadReminders() {
        viewModelScope.launch {
            _reminders.value = _reminders.value.copy(isLoading = true, error = null)

            try {
                _reminders.value = _reminders.value.copy(
                    status = repository.reminderStatus(),
                    isLoading = false
                )
            } catch (e: Exception) {
                _reminders.value = _reminders.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить состояние рассылки")
                )
            }
        }
    }

    /**
     * Запускает рассылку напоминаний пользователям.
     * Повторный запуск блокируется, пока предыдущая рассылка выполняется.
     */
    fun runReminders() {
        if (_reminders.value.isRunning) return

        viewModelScope.launch {
            _reminders.value = _reminders.value.copy(isRunning = true, error = null, message = null)

            try {
                val sent = repository.runReminders()
                _reminders.value = _reminders.value.copy(
                    isRunning = false,
                    status = repository.reminderStatus(),
                    message = "Рассылка выполнена. Отправлено писем: $sent"
                )
            } catch (e: Exception) {
                _reminders.value = _reminders.value.copy(
                    isRunning = false,
                    error = e.userMessage("Не удалось запустить рассылку")
                )
            }
        }
    }

    /** Сбрасывает данные при выходе из аккаунта. */
    fun reset() {
        _users.value = AdminUsersState()
        _cardTypes.value = AdminCardTypesState()
        _achievements.value = AdminAchievementsState()
        _report.value = defaultReportState()
        _reminders.value = AdminRemindersState()
    }

    private companion object {
        /** По умолчанию отчёт за последние 30 дней. */
        fun defaultReportState(): AdminReportState {
            val today = LocalDate.now(ZoneOffset.UTC)
            return AdminReportState(from = today.minusDays(29), to = today)
        }
    }
}