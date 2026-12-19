package com.example.memorizer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.memorizer.ui.theme.GradientTitle
import com.example.memorizer.ui.theme.Success
import com.example.memorizer.ui.theme.TextMuted

/**
 * Отображает заголовок административного раздела с подзаголовком.
 *
 * @param title Название раздела.
 * @param subtitle Краткое описание раздела.
 */
@Composable
internal fun AdminHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        GradientTitle(title)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
    }
}

/** Сообщение об успехе (зелёным) и об ошибке (красным). */
@Composable
internal fun StatusMessages(message: String?, error: String?) {
    message?.let { Text(it, color = Success) }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

/** Небольшая цветная метка (роль, статус). */
@Composable
internal fun Pill(text: String, color: Color) {
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        color = color,
        style = MaterialTheme.typography.labelMedium
    )
}

/**
 * Преобразует системную роль пользователя в отображаемое название.
 *
 * @param role Код роли пользователя.
 * @return Название роли на русском языке.
 */
internal fun roleLabel(role: String): String =
    if (role == "ROLE_ADMIN") "Администратор" else "Пользователь"

/** Диалог с одним полем ввода (название типа, новый пароль). */
@Composable
internal fun TextInputDialog(
    title: String,
    label: String,
    initial: String,
    confirmText: String,
    error: String?,
    busy: Boolean,
    maxLength: Int,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    password: Boolean = false
) {
    var value by remember { mutableStateOf(initial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.take(maxLength) },
                    label = { Text(label) },
                    singleLine = true,
                    visualTransformation = if (password) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (password) KeyboardType.Password else KeyboardType.Text
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(value) },
                enabled = value.isNotBlank() && !busy
            ) { Text(confirmText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}