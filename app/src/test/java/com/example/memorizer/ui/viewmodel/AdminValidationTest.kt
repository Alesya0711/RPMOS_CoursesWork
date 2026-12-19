package com.example.memorizer.ui.viewmodel

import com.example.memorizer.data.remote.model.AdminUserView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdminValidationTest {

    // ---------- Название типа карточки

    @Test
    fun cardTypeName_rules() {
        assertNull(AdminValidation.cardTypeName("Определение"))
        assertNull(AdminValidation.cardTypeName("а".repeat(30)))
        assertEquals("Введите название типа", AdminValidation.cardTypeName("   "))
        assertEquals("Название не длиннее 30 символов", AdminValidation.cardTypeName("а".repeat(31)))
    }

    // ---------- Пароль

    @Test
    fun password_lengthBoundariesMatchServer() {
        assertEquals("Введите новый пароль", AdminValidation.password(""))
        assertEquals(
            "Пароль должен содержать от 6 до 72 символов",
            AdminValidation.password("12345")
        )
        assertNull(AdminValidation.password("123456"))
        assertNull(AdminValidation.password("а".repeat(72)))
        assertEquals(
            "Пароль должен содержать от 6 до 72 символов",
            AdminValidation.password("а".repeat(73))
        )
    }

    // ---------- Достижение

    private fun achievement(
        title: String = "Марафон",
        threshold: String = "30",
        condition: String? = "STREAK",
        icon: String = ""
    ) = AdminValidation.achievement(title, threshold, condition, icon)

    @Test
    fun achievement_validData_hasNoError() {
        assertNull(achievement())
        assertNull(achievement(icon = "https://example.com/icon.png"))
    }

    @Test
    fun achievement_titleRules() {
        assertEquals("Введите название", achievement(title = " "))
        assertEquals("Название не длиннее 100 символов", achievement(title = "а".repeat(101)))
        assertNull(achievement(title = "а".repeat(100)))
    }

    @Test
    fun achievement_conditionIsRequired() {
        assertEquals("Выберите условие", achievement(condition = null))
    }

    @Test
    fun achievement_thresholdRules() {
        assertEquals("Укажите порог", achievement(threshold = ""))
        assertEquals("Укажите порог", achievement(threshold = "abc"))
        assertEquals("Порог не меньше 1", achievement(threshold = "0"))
        assertNull(achievement(threshold = "1"))
        assertNull(achievement(threshold = " 15 "))
    }

    @Test
    fun achievement_iconUrlLength() {
        assertEquals(
            "Ссылка не длиннее 255 символов",
            achievement(icon = "h".repeat(256))
        )
        assertNull(achievement(icon = "h".repeat(255)))
    }

    // ---------- Поиск пользователей

    private fun user(id: Long, name: String, email: String) = AdminUserView(
        id = id, username = name, email = email, role = "ROLE_USER", admin = false,
        active = true, xpPoints = 0, streak = 0, lastActivity = null
    )

    private val users = listOf(
        user(1, "Anna", "anna@example.com"),
        user(2, "boris", "Boris.K@mail.ru"),
        user(3, "clara", "")
    )

    @Test
    fun filterUsers_emptyQueryReturnsEveryone() {
        assertEquals(users, AdminValidation.filterUsers(users, ""))
        assertEquals(users, AdminValidation.filterUsers(users, "   "))
    }

    @Test
    fun filterUsers_matchesUsernameIgnoringCase() {
        assertEquals(listOf(users[0]), AdminValidation.filterUsers(users, "ANN"))
    }

    @Test
    fun filterUsers_matchesEmail() {
        assertEquals(listOf(users[1]), AdminValidation.filterUsers(users, "mail.ru"))
    }

    @Test
    fun filterUsers_noMatchesGivesEmptyList() {
        assertEquals(emptyList<AdminUserView>(), AdminValidation.filterUsers(users, "zzz"))
    }
}
