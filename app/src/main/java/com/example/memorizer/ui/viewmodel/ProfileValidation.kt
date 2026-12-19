package com.example.memorizer.ui.viewmodel

/**
 * Проверяет настройки профиля на устройстве до их отправки на сервер.
 */
object ProfileValidation {

    private val timeRegex = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

    /**
     * Возвращает текст ошибки или null, если данные корректны.
     *
     * @param email адрес электронной почты.
     * @param dailyNewCards количество новых карточек в день в виде строки.
     * @param remindersEnabled признак включённых напоминаний.
     * @param reminderTime время напоминания в формате ЧЧ:ММ.
     * @return текст ошибки при некорректных данных или null при успешной проверке.
     */
    fun validate(
        email: String,
        dailyNewCards: String,
        remindersEnabled: Boolean,
        reminderTime: String
    ): String? {
        val cards = dailyNewCards.trim().toIntOrNull()

        return when {
            email.isBlank() -> "Введите e-mail"
            cards == null -> "Укажите число карточек"
            cards < 1 -> "Не меньше 1 карточки в день"
            cards > 200 -> "Не больше 200 карточек в день"
            remindersEnabled && reminderTime.isNotBlank() &&
                    !timeRegex.matches(reminderTime.trim()) ->
                "Время напоминания укажите в формате ЧЧ:ММ"
            else -> null
        }
    }
}