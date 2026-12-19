package com.example.memorizer.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

class ReminderScheduleTest {

    private val zone = ZoneId.of("Europe/Vilnius")

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0) =
        ZonedDateTime.of(year, month, day, hour, minute, second, 0, zone)

    @Test
    fun laterToday_waitsUntilToday() {
        val delay = ReminderScheduler.delayUntilNext(at(2026, 11, 26, 10, 0), 19, 30)

        assertEquals(TimeUnit.MINUTES.toMillis(9 * 60 + 30), delay)
    }

    @Test
    fun alreadyPassedToday_waitsUntilTomorrow() {
        val delay = ReminderScheduler.delayUntilNext(at(2026, 11, 26, 20, 0), 19, 0)

        assertEquals(TimeUnit.HOURS.toMillis(23), delay)
    }

    @Test
    fun exactlyNow_goesToTomorrow() {
        val delay = ReminderScheduler.delayUntilNext(at(2026, 11, 26, 19, 0), 19, 0)

        assertEquals(TimeUnit.HOURS.toMillis(24), delay)
    }

    @Test
    fun secondsAreIgnoredInTargetTime() {
        // Сейчас 18:59:30, напоминание в 19:00 — через 30 секунд
        val delay = ReminderScheduler.delayUntilNext(at(2026, 11, 26, 18, 59, 30), 19, 0)

        assertEquals(TimeUnit.SECONDS.toMillis(30), delay)
    }

    @Test
    fun acrossMidnight_worksForEarlyMorningTime() {
        val delay = ReminderScheduler.delayUntilNext(at(2026, 11, 26, 23, 0), 7, 15)

        assertEquals(TimeUnit.MINUTES.toMillis(8 * 60 + 15), delay)
    }

    @Test
    fun daylightSavingChange_isCountedInRealTime() {
        // В Вильнюсе часы переводят 29 марта 2026 в 03:00 на 04:00: ночь на 1 час короче
        val delay = ReminderScheduler.delayUntilNext(at(2026, 3, 28, 23, 0), 7, 0)

        assertEquals(TimeUnit.HOURS.toMillis(7), delay)
    }
}
