package com.example.memorizer.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.memorizer.data.remote.RetrofitClient
import java.io.IOException

/**
 * Ежедневная проверка: если есть карточки к повторению, показывает уведомление.
 * После работы сама ставит следующий запуск на завтра в то же время.
 */
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    /**
     * Выполняет проверку количества карточек, доступных для повторения и изучения.
     *
     * При наличии карточек показывает уведомление. После выполнения проверки
     * планирует следующий запуск независимо от результата запроса.
     *
     * @return Результат выполнения фоновой задачи.
     */
    override suspend fun doWork(): Result {
        val context = applicationContext

        // Пользователь мог выключить напоминания после постановки задачи
        if (!ReminderSettings(context).enabled) {
            return Result.success()
        }

        try {
            val response = RetrofitClient.createStudyApi(context).getOverview()

            when {
                // Нет входа в аккаунт — напоминать нечего
                response.code() == 401 -> Unit

                response.isSuccessful -> {
                    val overview = response.body()
                    val due = overview?.dueCount ?: 0L
                    val new = overview?.newCount ?: 0L

                    if (due + new > 0) {
                        ReminderNotifier.show(
                            context,
                            "К повторению: $due, новых карточек: $new. Загляните в приложение."
                        )
                    }
                }

                else -> ReminderNotifier.show(context, GENERIC_TEXT)
            }
        } catch (e: IOException) {
            // Сервер недоступен: показываем общее напоминание
            ReminderNotifier.show(context, GENERIC_TEXT)
        } catch (e: Exception) {
            ReminderNotifier.show(context, GENERIC_TEXT)
        } finally {
            ReminderScheduler.scheduleNext(context)
        }

        return Result.success()
    }

    private companion object {
        /**
         * Общий текст уведомления, отображаемый при недоступности подробной информации.
         */
        const val GENERIC_TEXT = "Самое время повторить карточки и закрепить материал."
    }
}