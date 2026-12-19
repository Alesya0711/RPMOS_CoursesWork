package com.example.memorizer.data.remote.model

/** Пользователь в списке администратора. */
data class AdminUserView(
    val id: Long,
    val username: String,
    val email: String,
    val role: String,
    val admin: Boolean,
    val active: Boolean,
    val xpPoints: Int,
    val streak: Int,
    val lastActivity: String?
)

/**
 * Запрос на изменение роли пользователя.
 *
 * @property role новая роль пользователя
 */
data class RoleRequest(val role: String)

/**
 * Запрос на изменение пароля пользователя.
 *
 * @property newPassword новый пароль
 */
data class PasswordRequest(val newPassword: String)

/**
 * Данные для создания типа карточки.
 *
 * @property name название типа карточки
 */
data class CardTypeForm(val name: String)

/** Условие получения достижения: значение для сервера и подпись для экрана. */
data class ConditionOption(val value: String, val label: String)

/**
 * Информация о достижении в административной панели.
 *
 * @property id идентификатор достижения
 * @property title название достижения
 * @property description описание достижения
 * @property iconUrl ссылка на иконку
 * @property conditionType тип условия получения
 * @property threshold пороговое значение условия
 * @property earnedCount количество пользователей, получивших достижение
 */
data class AchievementAdminView(
    val id: Long,
    val title: String,
    val description: String?,
    val iconUrl: String?,
    val conditionType: String,
    val threshold: Int,
    val earnedCount: Long
)

/**
 * Данные для создания или изменения достижения.
 *
 * @property title название достижения
 * @property description описание достижения
 * @property iconUrl ссылка на иконку
 * @property conditionType тип условия получения
 * @property threshold пороговое значение условия
 */
data class AchievementForm(
    val title: String,
    val description: String?,
    val iconUrl: String?,
    val conditionType: String,
    val threshold: Int
)

/**
 * Строка отчёта об активности отдельного пользователя.
 *
 * @property username имя пользователя
 * @property email электронная почта
 * @property role роль пользователя
 * @property active статус активности аккаунта
 * @property sessions количество учебных занятий
 * @property reviews количество повторённых карточек
 * @property correct количество правильных ответов
 * @property accuracy точность ответов в процентах
 * @property xpPoints количество очков опыта
 * @property streak текущая серия дней обучения
 * @property lastActivity дата последней активности
 */
data class ActivityRow(
    val username: String,
    val email: String,
    val role: String,
    val active: Boolean,
    val sessions: Long,
    val reviews: Long,
    val correct: Long,
    val accuracy: Int,
    val xpPoints: Int,
    val streak: Int,
    val lastActivity: String?
)

/**
 * Отчёт об активности пользователей за выбранный период.
 *
 * @property from начальная дата отчёта
 * @property to конечная дата отчёта
 * @property rows список показателей активности пользователей
 */
data class ActivityReport(
    val from: String,
    val to: String,
    val rows: List<ActivityRow>
)

/**
 * Информация о состоянии системы напоминаний.
 *
 * @property enabled признак включения напоминаний
 * @property intervalMinutes интервал отправки напоминаний в минутах
 * @property nowUtc текущее время в формате UTC
 */
data class ReminderStatus(
    val enabled: Boolean,
    val intervalMinutes: Long,
    val nowUtc: String
)

/**
 * Результат выполнения рассылки напоминаний.
 *
 * @property sent количество отправленных напоминаний
 */
data class RemindersRunResult(val sent: Int)