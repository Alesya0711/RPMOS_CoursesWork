package com.example.memorizer.data.remote.model

/**
 * Информация о достижении пользователя.
 *
 * @property title название достижения
 * @property description описание достижения
 * @property earned признак получения достижения
 * @property earnedAt дата и время получения достижения
 */
data class AchievementView(
    val title: String,
    val description: String?,
    val earned: Boolean,
    val earnedAt: String?
)

/**
 * Данные профиля пользователя.
 *
 * @property username имя пользователя
 * @property email адрес электронной почты
 * @property currentStreak текущая серия дней обучения
 * @property longestStreak максимальная серия дней обучения
 * @property xpPoints количество очков опыта
 * @property achievements список достижений пользователя
 */
data class ProfileView(
    val username: String,
    val email: String,
    val currentStreak: Int,
    val longestStreak: Int,
    val xpPoints: Int,
    val achievements: List<AchievementView>
)

/** Настройки профиля. Время напоминания на сервере хранится в UTC (формат HH:mm). */
data class ProfileForm(
    val email: String,
    val dailyNewCards: Int,
    val remindersEnabled: Boolean,
    val reminderTime: String?
)