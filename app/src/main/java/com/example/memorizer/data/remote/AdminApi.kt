package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.AchievementAdminView
import com.example.memorizer.data.remote.model.AchievementForm
import com.example.memorizer.data.remote.model.ActivityReport
import com.example.memorizer.data.remote.model.AdminUserView
import com.example.memorizer.data.remote.model.CardTypeForm
import com.example.memorizer.data.remote.model.CardTypeView
import com.example.memorizer.data.remote.model.ConditionOption
import com.example.memorizer.data.remote.model.PasswordRequest
import com.example.memorizer.data.remote.model.ReminderStatus
import com.example.memorizer.data.remote.model.RemindersRunResult
import com.example.memorizer.data.remote.model.RoleRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

/**
 * Интерфейс API административной панели приложения.
 *
 * Содержит методы для взаимодействия с серверной частью системы
 * и выполнения административных операций:
 * - управление пользователями и их ролями;
 * - блокировка и разблокировка учётных записей;
 * - сброс паролей пользователей;
 * - управление типами карточек;
 * - создание, редактирование и удаление достижений;
 * - получение отчётов об активности пользователей;
 * - экспорт отчётов в форматах PDF и XLSX;
 * - управление отправкой напоминаний.
 *
 * Все запросы выполняются посредством библиотеки Retrofit.
 * Доступ к административным операциям предоставляется сервером
 * только пользователям с ролью ADMIN.
 *
 * @see AdminUserView
 * @see CardTypeView
 * @see AchievementAdminView
 * @see ActivityReport
 */
interface AdminApi {

    // ==================== Пользователи ====================

    /**
     * Получает список пользователей системы.
     *
     * @return HTTP-ответ со списком пользователей и их административной информацией.
     */
    @GET("api/admin/users")
    suspend fun getUsers(): Response<List<AdminUserView>>

    /**
     * Блокирует учётную запись пользователя.
     *
     * После выполнения операции пользователь теряет возможность
     * использовать свою учётную запись в соответствии с правилами сервера.
     *
     * @param id уникальный идентификатор пользователя.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @POST("api/admin/users/{id}/block")
    suspend fun blockUser(@Path("id") id: Long): Response<Unit>

    /**
     * Снимает блокировку с учётной записи пользователя.
     *
     * @param id уникальный идентификатор пользователя.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @POST("api/admin/users/{id}/unblock")
    suspend fun unblockUser(@Path("id") id: Long): Response<Unit>

    /**
     * Изменяет роль пользователя в системе.
     *
     * Данные о новой роли передаются в теле HTTP-запроса.
     *
     * @param id уникальный идентификатор пользователя.
     * @param body объект с информацией о назначаемой роли.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @POST("api/admin/users/{id}/role")
    suspend fun changeRole(
        @Path("id") id: Long,
        @Body body: RoleRequest
    ): Response<Unit>

    /**
     * Выполняет сброс пароля пользователя.
     *
     * Новый пароль передаётся серверу в теле HTTP-запроса.
     *
     * @param id уникальный идентификатор пользователя.
     * @param body объект с данными нового пароля.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @POST("api/admin/users/{id}/reset-password")
    suspend fun resetPassword(
        @Path("id") id: Long,
        @Body body: PasswordRequest
    ): Response<Unit>

    // ==================== Типы карточек ====================

    /**
     * Получает список доступных типов учебных карточек.
     *
     * @return HTTP-ответ со списком типов карточек.
     */
    @GET("api/admin/card-types")
    suspend fun getCardTypes(): Response<List<CardTypeView>>

    /**
     * Создаёт новый тип учебных карточек.
     *
     * @param form объект с данными создаваемого типа карточек.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @POST("api/admin/card-types")
    suspend fun createCardType(
        @Body form: CardTypeForm
    ): Response<Unit>

    /**
     * Изменяет название существующего типа карточек.
     *
     * @param id уникальный идентификатор типа карточек.
     * @param form объект с обновлёнными данными типа карточек.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @PUT("api/admin/card-types/{id}")
    suspend fun renameCardType(
        @Path("id") id: Long,
        @Body form: CardTypeForm
    ): Response<Unit>

    /**
     * Удаляет тип карточек из системы.
     *
     * @param id уникальный идентификатор удаляемого типа карточек.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @DELETE("api/admin/card-types/{id}")
    suspend fun deleteCardType(
        @Path("id") id: Long
    ): Response<Unit>

    // ==================== Достижения ====================

    /**
     * Получает список достижений с административной информацией.
     *
     * @return HTTP-ответ со списком достижений.
     */
    @GET("api/admin/achievements")
    suspend fun getAchievements(): Response<List<AchievementAdminView>>

    /**
     * Получает список условий, доступных для настройки достижений.
     *
     * @return HTTP-ответ со списком вариантов условий.
     */
    @GET("api/admin/achievements/conditions")
    suspend fun getConditions(): Response<List<ConditionOption>>

    /**
     * Создаёт новое достижение.
     *
     * @param form объект с названием, описанием и условиями получения достижения.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @POST("api/admin/achievements")
    suspend fun createAchievement(
        @Body form: AchievementForm
    ): Response<Unit>

    /**
     * Обновляет информацию о существующем достижении.
     *
     * @param id уникальный идентификатор достижения.
     * @param form объект с обновлёнными параметрами достижения.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @PUT("api/admin/achievements/{id}")
    suspend fun updateAchievement(
        @Path("id") id: Long,
        @Body form: AchievementForm
    ): Response<Unit>

    /**
     * Удаляет достижение из системы.
     *
     * @param id уникальный идентификатор удаляемого достижения.
     * @return HTTP-ответ с результатом выполнения операции.
     */
    @DELETE("api/admin/achievements/{id}")
    suspend fun deleteAchievement(
        @Path("id") id: Long
    ): Response<Unit>

    // ==================== Отчёты об активности ====================

    /**
     * Получает отчёт об активности пользователей за указанный период.
     *
     * Границы периода передаются в виде параметров URL.
     *
     * @param from начальная дата отчётного периода.
     * @param to конечная дата отчётного периода.
     * @return HTTP-ответ с данными отчёта об активности.
     */
    @GET("api/admin/reports")
    suspend fun getReport(
        @Query("from") from: String?,
        @Query("to") to: String?
    ): Response<ActivityReport>

    /**
     * Экспортирует отчёт об активности пользователей в формате PDF.
     *
     * Используется потоковая передача ответа, позволяющая обрабатывать
     * файл без предварительной загрузки всего содержимого в память.
     * Адрес запроса соответствует маршруту экспорта веб-версии приложения.
     *
     * @param from начальная дата отчётного периода.
     * @param to конечная дата отчётного периода.
     * @return HTTP-ответ с содержимым PDF-файла.
     */
    @Streaming
    @GET("admin/reports/export/pdf")
    suspend fun exportReportPdf(
        @Query("from") from: String?,
        @Query("to") to: String?
    ): Response<ResponseBody>

    /**
     * Экспортирует отчёт об активности пользователей в формате XLSX.
     *
     * Потоковая передача используется для обработки файла отчёта.
     * Запрос выполняется по маршруту, используемому веб-версией приложения.
     *
     * @param from начальная дата отчётного периода.
     * @param to конечная дата отчётного периода.
     * @return HTTP-ответ с содержимым Excel-файла.
     */
    @Streaming
    @GET("admin/reports/export/xlsx")
    suspend fun exportReportExcel(
        @Query("from") from: String?,
        @Query("to") to: String?
    ): Response<ResponseBody>

    // ==================== Напоминания ====================

    /**
     * Получает текущее состояние подсистемы напоминаний.
     *
     * @return HTTP-ответ с информацией о состоянии напоминаний.
     */
    @GET("api/admin/reminders")
    suspend fun getReminderStatus(): Response<ReminderStatus>

    /**
     * Запускает выполнение рассылки напоминаний пользователям.
     *
     * @return HTTP-ответ с результатами выполнения рассылки.
     */
    @POST("api/admin/reminders/run")
    suspend fun runReminders(): Response<RemindersRunResult>
}