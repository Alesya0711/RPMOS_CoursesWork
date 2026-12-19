package com.example.memorizer.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileValidationTest {

    private fun validate(
        email: String = "anna@example.com",
        cards: String = "20",
        reminders: Boolean = false,
        time: String = ""
    ) = ProfileValidation.validate(email, cards, reminders, time)

    @Test
    fun validData_hasNoError() {
        assertNull(validate())
    }

    @Test
    fun blankEmail_isRejected() {
        assertEquals("Введите e-mail", validate(email = "  "))
    }

    @Test
    fun nonNumericCards_isRejected() {
        assertEquals("Укажите число карточек", validate(cards = ""))
        assertEquals("Укажите число карточек", validate(cards = "abc"))
    }

    @Test
    fun cardsBoundaries_matchServerLimits() {
        assertEquals("Не меньше 1 карточки в день", validate(cards = "0"))
        assertNull(validate(cards = "1"))
        assertNull(validate(cards = "200"))
        assertEquals("Не больше 200 карточек в день", validate(cards = "201"))
    }

    @Test
    fun timeIsCheckedOnlyWhenRemindersEnabled() {
        assertNull(validate(reminders = false, time = "99:99"))
        assertEquals(
            "Время напоминания укажите в формате ЧЧ:ММ",
            validate(reminders = true, time = "99:99")
        )
    }

    @Test
    fun blankTimeIsAllowedWithReminders() {
        // Сервер сам подставит время по умолчанию
        assertNull(validate(reminders = true, time = ""))
    }

    @Test
    fun timeFormat_acceptsOnlyHHmm() {
        assertNull(validate(reminders = true, time = "00:00"))
        assertNull(validate(reminders = true, time = "23:59"))
        assertNull(validate(reminders = true, time = " 08:30 "))

        listOf("24:00", "8:30", "12:60", "12-30", "1230").forEach {
            assertEquals(
                "Время должно быть отклонено: $it",
                "Время напоминания укажите в формате ЧЧ:ММ",
                validate(reminders = true, time = it)
            )
        }
    }
}
