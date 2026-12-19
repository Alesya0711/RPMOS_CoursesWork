package com.example.memorizer.data.repository

import android.content.Context
import com.example.memorizer.data.remote.RetrofitClient
import com.example.memorizer.data.remote.errorMessage
import com.example.memorizer.data.remote.model.AchievementAdminView
import com.example.memorizer.data.remote.model.AchievementForm
import com.example.memorizer.data.remote.model.ActivityReport
import com.example.memorizer.data.remote.model.AdminUserView
import com.example.memorizer.data.remote.model.CardTypeForm
import com.example.memorizer.data.remote.model.CardTypeView
import com.example.memorizer.data.remote.model.ConditionOption
import com.example.memorizer.data.remote.model.PasswordRequest
import com.example.memorizer.data.remote.model.ReminderStatus
import com.example.memorizer.data.remote.model.RoleRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.File

/**
 * Репозиторий административной панели.
 * Обеспечивает управление пользователями, карточками, достижениями,
 * отчётами и напоминаниями. Кэширование не используется.
 */
class AdminRepository(context: Context) {

    private val api = RetrofitClient.createAdminApi(context)

    /**
     * Проверяет успешность HTTP-ответа.
     *
     * @param default сообщение об ошибке по умолчанию.
     * @return проверенный HTTP-ответ.
     */
    private fun <T> Response<T>.checked(default: String): Response<T> {
        if (!isSuccessful) {
            throw Exception(errorMessage(default))
        }
        return this
    }

    // ---- Пользователи

    /**
     * Загружает список пользователей.
     *
     * @return список пользователей.
     */
    suspend fun users(): List<AdminUserView> =
        api.getUsers().checked("Не удалось загрузить пользователей").body().orEmpty()

    /**
     * Изменяет статус учётной записи пользователя.
     *
     * @param id идентификатор пользователя.
     * @param active признак активности учётной записи.
     */
    suspend fun setUserActive(id: Long, active: Boolean) {
        val response = if (active) api.unblockUser(id) else api.blockUser(id)
        response.checked("Не удалось изменить статус пользователя")
    }

    /**
     * Изменяет роль пользователя.
     *
     * @param id идентификатор пользователя.
     * @param role новая роль.
     */
    suspend fun changeRole(id: Long, role: String) {
        api.changeRole(id, RoleRequest(role)).checked("Не удалось изменить роль")
    }

    /**
     * Сбрасывает пароль пользователя.
     *
     * @param id идентификатор пользователя.
     * @param password новый пароль.
     */
    suspend fun resetPassword(id: Long, password: String) {
        api.resetPassword(id, PasswordRequest(password)).checked("Не удалось сменить пароль")
    }

    // ---- Типы карточек

    /**
     * Загружает список типов карточек.
     *
     * @return список типов карточек.
     */
    suspend fun cardTypes(): List<CardTypeView> =
        api.getCardTypes().checked("Не удалось загрузить типы карточек").body().orEmpty()

    /**
     * Создаёт новый тип карточек.
     *
     * @param name название типа.
     */
    suspend fun createCardType(name: String) {
        api.createCardType(CardTypeForm(name)).checked("Не удалось добавить тип")
    }

    /**
     * Изменяет название типа карточек.
     *
     * @param id идентификатор типа.
     * @param name новое название.
     */
    suspend fun renameCardType(id: Long, name: String) {
        api.renameCardType(id, CardTypeForm(name)).checked("Не удалось сохранить тип")
    }

    /**
     * Удаляет тип карточек.
     *
     * @param id идентификатор типа.
     */
    suspend fun deleteCardType(id: Long) {
        api.deleteCardType(id).checked("Не удалось удалить тип")
    }

    // ---- Достижения

    /**
     * Загружает список достижений.
     *
     * @return список достижений.
     */
    suspend fun achievements(): List<AchievementAdminView> =
        api.getAchievements().checked("Не удалось загрузить достижения").body().orEmpty()

    /**
     * Загружает доступные условия получения достижений.
     *
     * @return список условий.
     */
    suspend fun conditions(): List<ConditionOption> =
        api.getConditions().checked("Не удалось загрузить условия").body().orEmpty()

    /**
     * Создаёт новое достижение.
     *
     * @param form данные достижения.
     */
    suspend fun createAchievement(form: AchievementForm) {
        api.createAchievement(form).checked("Не удалось добавить достижение")
    }

    /**
     * Обновляет существующее достижение.
     *
     * @param id идентификатор достижения.
     * @param form обновлённые данные.
     */
    suspend fun updateAchievement(id: Long, form: AchievementForm) {
        api.updateAchievement(id, form).checked("Не удалось сохранить достижение")
    }

    /**
     * Удаляет достижение.
     *
     * @param id идентификатор достижения.
     */
    suspend fun deleteAchievement(id: Long) {
        api.deleteAchievement(id).checked("Не удалось удалить достижение")
    }

    // ---- Отчёт об активности

    /**
     * Получает отчёт об активности пользователей за период.
     *
     * @param from начальная дата периода.
     * @param to конечная дата периода.
     * @return данные отчёта.
     */
    suspend fun report(from: String?, to: String?): ActivityReport =
        api.getReport(from, to).checked("Не удалось загрузить отчёт").body()
            ?: throw Exception("Сервер не вернул отчёт")

    /** Скачивает отчёт об активности пользователей за период в формате PDF или Excel. */
    suspend fun downloadReport(
        format: ReportFormat,
        from: String,
        to: String,
        directory: File
    ): File = withContext(Dispatchers.IO) {
        val response = when (format) {
            ReportFormat.PDF -> api.exportReportPdf(from, to)
            ReportFormat.EXCEL -> api.exportReportExcel(from, to)
        }.checked("Не удалось получить отчёт")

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
        val file = File(directory, "activity_${from}_${to}.${format.extension}")

        body.byteStream().use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }

        file
    }

    // ---- Напоминания

    /**
     * Получает текущее состояние рассылки напоминаний.
     *
     * @return состояние рассылки.
     */
    suspend fun reminderStatus(): ReminderStatus =
        api.getReminderStatus().checked("Не удалось загрузить состояние рассылки").body()
            ?: throw Exception("Сервер не вернул состояние рассылки")

    /** Ручной запуск рассылки; возвращает число отправленных писем. */
    suspend fun runReminders(): Int =
        api.runReminders().checked("Не удалось запустить рассылку").body()?.sent ?: 0
}