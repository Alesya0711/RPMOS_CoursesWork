package com.example.memorizer.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import com.example.memorizer.ui.theme.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.memorizer.reminder.ReminderNotifier
import com.example.memorizer.reminder.ReminderScheduler
import com.example.memorizer.reminder.ReminderSettings

/** Настройка ежедневного уведомления на телефоне. Хранится на устройстве, сервер не затрагивает. */
/**
 * Отображает настройки локальных напоминаний о необходимости повторения карточек.
 *
 * Позволяет включать и отключать уведомления, выбирать время их отправки,
 * запрашивать разрешение на показ уведомлений и проверять их отображение.
 */
@Composable
fun PhoneReminderSection() {
    val context = LocalContext.current
    val settings = remember { ReminderSettings(context) }

    var enabled by remember { mutableStateOf(settings.enabled) }
    var timeText by remember { mutableStateOf(settings.timeText()) }
    var message by remember { mutableStateOf<String?>(null) }

    fun enable() {
        settings.enabled = true
        enabled = true
        message = null
        ReminderScheduler.reschedule(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            enable()
        } else {
            message = "Без разрешения уведомления не появятся. Разрешите их в настройках телефона."
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Напоминания на телефоне", style = MaterialTheme.typography.titleLarge)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Ежедневное уведомление")
            Switch(
                checked = enabled,
                onCheckedChange = { on ->
                    if (on) {
                        val needPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED

                        if (needPermission) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            enable()
                        }
                    } else {
                        settings.enabled = false
                        enabled = false
                        message = null
                        ReminderScheduler.cancel(context)
                    }
                }
            )
        }

        if (enabled) {
            OutlinedButton(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            settings.hour = hour
                            settings.minute = minute
                            timeText = settings.timeText()
                            ReminderScheduler.reschedule(context)
                        },
                        settings.hour,
                        settings.minute,
                        true
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Время напоминания: $timeText")
            }

            Text(
                "Время по часам телефона. Уведомление приходит, только если есть карточки к повторению.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TextButton(
                onClick = {
                    if (ReminderNotifier.canNotify(context)) {
                        ReminderNotifier.show(
                            context,
                            "Так будет выглядеть ежедневное напоминание."
                        )
                    } else {
                        message = "Уведомления запрещены в настройках телефона."
                    }
                }
            ) {
                Text("Показать тестовое уведомление")
            }
        }

        message?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}