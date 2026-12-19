package com.example.memorizer.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Планирует ежедневное напоминание через WorkManager. Каждый запуск ставит следующий на завтра,
 * поэтому время подстраивается под переход на летнее время и смену часового пояса.
 * Срабатывание не точное: система может сдвинуть его на несколько минут (режим экономии энергии).
 */
object ReminderScheduler {

    private const val WORK_NAME = "study_reminder"

    /** При запуске приложения: поставить задачу, если её ещё нет. */
    fun ensureScheduled(context: Context) =
        schedule(context, ExistingWorkPolicy.KEEP)

    /** После смены времени или включения: заменить существующую задачу. */
    fun reschedule(context: Context) =
        schedule(context, ExistingWorkPolicy.REPLACE)

    /** Вызывается самим worker: дописывает следующий запуск после текущего. */
    fun scheduleNext(context: Context) =
        schedule(context, ExistingWorkPolicy.APPEND_OR_REPLACE)

    /**
     * Отменяет запланированное уникальное задание напоминания.
     *
     * @param context контекст приложения, используемый для получения WorkManager.
     */
    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
    }

    /**
     * Сколько миллисекунд осталось до ближайшего срабатывания в hour:minute по времени now.
     * Если сегодня это время уже прошло (или наступило ровно сейчас), берётся завтрашний день.
     */
    internal fun delayUntilNext(now: ZonedDateTime, hour: Int, minute: Int): Long {
        var next = now
            .withHour(hour)
            .withMinute(minute)
            .withSecond(0)
            .withNano(0)

        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }

        return Duration.between(now, next).toMillis()
    }

    /**
     * Создаёт и регистрирует отложенное задание напоминания через WorkManager.
     *
     * Проверяет настройки напоминаний и отменяет задание, если напоминания отключены.
     * Политика регистрации определяет, как поступить с уже существующим заданием.
     *
     * @param context контекст приложения.
     * @param policy политика обработки существующего уникального задания.
     */
    private fun schedule(context: Context, policy: ExistingWorkPolicy) {
        val appContext = context.applicationContext
        val settings = ReminderSettings(appContext)

        if (!settings.enabled) {
            cancel(appContext)
            return
        }

        val delayMillis = delayUntilNext(ZonedDateTime.now(), settings.hour, settings.minute)

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(appContext)
            .enqueueUniqueWork(WORK_NAME, policy, request)
    }
}