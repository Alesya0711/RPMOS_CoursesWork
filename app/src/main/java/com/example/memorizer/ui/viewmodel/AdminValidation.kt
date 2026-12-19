package com.example.memorizer.ui.viewmodel

import com.example.memorizer.data.remote.model.AdminUserView

/**
 * Проверки форм панели администратора на устройстве.
 *
 * Правила валидации повторяют соответствующие ограничения сервера.
 */
object AdminValidation {

    /**
     * Проверяет название типа карточки.
     *
     * @param name введённое название типа карточки.
     * @return сообщение об ошибке или null, если проверка пройдена.
     */
    fun cardTypeName(name: String): String? = when {
        name.isBlank() -> "Введите название"
        name.trim().length > 30 -> "Название не длиннее 30 символов"
        else -> null
    }

    /**
     * Проверяет новый пароль пользователя.
     *
     * @param password введённый пароль.
     * @return сообщение об ошибке или null, если проверка пройдена.
     */
    fun password(password: String): String? = when {
        password.isBlank() -> "Введите новый пароль"
        password.length < 6 || password.length > 72 -> "Пароль должен содержать от 6 до 72 символов"
        else -> null
    }

    /**
     * Проверяет данные формы создания или редактирования достижения.
     *
     * @param title название достижения.
     * @param threshold строковое представление порогового значения.
     * @param condition условие получения достижения.
     * @param iconUrl ссылка на изображение достижения.
     * @return сообщение об ошибке или null, если проверка пройдена.
     */
    fun achievement(title: String, threshold: String, condition: String?, iconUrl: String): String? {
        val number = threshold.trim().toIntOrNull()

        return when {
            title.isBlank() -> "Введите название"
            title.trim().length > 100 -> "Название не длиннее 100 символов"
            condition == null -> "Выберите условие"
            number == null -> "Укажите порог"
            number < 1 -> "Порог не меньше 1"
            iconUrl.trim().length > 255 -> "Ссылка не длиннее 255 символов"
            else -> null
        }
    }

    /** Поиск по логину и e-mail без учёта регистра. Пустой запрос возвращает всех. */
    /**
     * Фильтрует список пользователей по логину или адресу электронной почты.
     *
     * @param users список пользователей для фильтрации.
     * @param query поисковый запрос.
     * @return отфильтрованный список пользователей.
     */
    fun filterUsers(users: List<AdminUserView>, query: String): List<AdminUserView> {
        val text = query.trim()
        if (text.isEmpty()) return users

        return users.filter {
            it.username.contains(text, ignoreCase = true) || it.email.contains(text, ignoreCase = true)
        }
    }
}