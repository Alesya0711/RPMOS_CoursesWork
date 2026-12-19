package com.example.memorizer.reminder

import android.content.Context

/**
 * Локальные настройки напоминаний на телефоне. Они не связаны с настройками e-mail-напоминаний
 * на сервере, поэтому изменения здесь не влияют на сайт. Время хранится по часам телефона.
 */
class ReminderSettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("reminder_prefs", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) = prefs.edit().putBoolean("enabled", value).apply()

    var hour: Int
        get() = prefs.getInt("hour", 19)
        set(value) = prefs.edit().putInt("hour", value).apply()

    var minute: Int
        get() = prefs.getInt("minute", 0)
        set(value) = prefs.edit().putInt("minute", value).apply()

    /**
     * Возвращает время напоминания в формате ЧЧ:ММ.
     *
     * @return Время, сформированное на основе сохранённых значений часа и минуты.
     */
    fun timeText(): String = "%02d:%02d".format(hour, minute)
}