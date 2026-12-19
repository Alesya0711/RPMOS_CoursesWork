package com.example.memorizer.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.memorizer.MainActivity

/**
 * Управляет отображением системных уведомлений с напоминаниями о повторении учебных карточек.
 *
 * Создаёт канал уведомлений, проверяет возможность отправки уведомлений
 * и открывает приложение при нажатии на уведомление.
 */
object ReminderNotifier {

    private const val CHANNEL_ID = "study_reminders"
    private const val NOTIFICATION_ID = 1001

    /** false, если уведомления запрещены (в том числе отсутствует разрешение на Android 13+). */
    fun canNotify(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    /**
     * Создаёт и отображает системное уведомление с напоминанием о повторении.
     *
     * Перед отображением проверяет разрешение на отправку уведомлений
     * и при необходимости создаёт канал уведомлений.
     *
     * @param context контекст приложения, необходимый для работы с системными службами.
     * @param text текст напоминания, отображаемый в уведомлении.
     */
    fun show(context: Context, text: String) {
        if (!canNotify(context)) return

        createChannel(context)

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Пора повторять!")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // разрешение отозвали между проверкой и показом — уведомление просто не покажется
        }
    }

    /**
     * Создаёт канал системных уведомлений для напоминаний о повторении.
     *
     * @param context контекст приложения, используемый для получения NotificationManager.
     */
    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Напоминания о повторении",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Ежедневное напоминание повторить карточки"
        }

        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }
}