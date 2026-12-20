package com.example.memorizer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.memorizer.ui.theme.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.memorizer.ui.theme.GradientTitle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/**
 * Отображает экран входа в аккаунт.
 *
 * Предоставляет поля для ввода имени пользователя и пароля,
 * отображает состояние загрузки и сообщение об ошибке.
 *
 * @param isLoading признак выполнения запроса авторизации.
 * @param message сообщение об ошибке или другой результат авторизации.
 * @param onLogin обработчик отправки имени пользователя и пароля.
 * @param onOpenRegister обработчик перехода к экрану регистрации.
 */
@Composable
fun LoginScreen(
    isLoading: Boolean,
    message: String?,
    onLogin: (String, String) -> Unit,
    onOpenRegister: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    AuthColumn(title = "Вход в аккаунт") {
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Имя пользователя") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (message != null) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = { onLogin(username.trim(), password) },
            modifier = Modifier.fillMaxWidth(),
            enabled = username.isNotBlank() &&
                    password.isNotBlank() &&
                    !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text("Войти")
            }
        }

        TextButton(
            onClick = onOpenRegister,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Создать аккаунт")
        }
    }
}

/**
 * Отображает экран регистрации нового пользователя.
 *
 * Предоставляет поля для ввода имени пользователя, электронной почты,
 * пароля и его подтверждения. Отображает состояние загрузки и сообщения
 * о результатах регистрации.
 *
 * @param isLoading признак выполнения запроса регистрации.
 * @param message сообщение об ошибке или другой результат регистрации.
 * @param onRegister обработчик отправки данных нового пользователя.
 * @param onBackToLogin обработчик возврата к экрану входа.
 */

@Composable
fun RegisterScreen(
    isLoading: Boolean,
    message: String?,
    onRegister: (String, String, String, String) -> Unit,
    onBackToLogin: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var validationMessage by rememberSaveable { mutableStateOf<String?>(null) }

    AuthColumn(title = "Создание аккаунта") {
        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                validationMessage = null
            },
            label = { Text("Имя пользователя") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                validationMessage = null
            },
            label = { Text("Электронная почта") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                validationMessage = null
            },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                validationMessage = null
            },
            label = { Text("Повторите пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        val displayedMessage = validationMessage ?: message

        if (displayedMessage != null) {
            Text(
                text = displayedMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                validationMessage = when {
                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim()).matches() ->
                        "Введите корректный адрес электронной почты"

                    password != confirmPassword ->
                        "Пароли не совпадают"

                    else -> null
                }

                if (validationMessage == null) {
                    onRegister(
                        username.trim(),
                        email.trim(),
                        password,
                        confirmPassword
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = username.isNotBlank() &&
                    email.isNotBlank() &&
                    password.isNotBlank() &&
                    confirmPassword.isNotBlank() &&
                    !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text("Зарегистрироваться")
            }
        }

        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Вернуться ко входу")
        }
    }
}


/**
 * Создаёт общую прокручиваемую колонку для экранов авторизации.
 *
 * Содержит значок приложения, заголовок с градиентным оформлением
 * и переданное содержимое формы. Учитывает появление экранной клавиатуры.
 *
 * @param title заголовок формы.
 * @param content содержимое экрана, размещаемое внутри колонки.
 */
@Composable
private fun AuthColumn(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
    ) {
        // Значок приложения в рамке, как на странице входа сайта
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0x2E7C3AED))
                .border(1.dp, Color(0x59A855F7), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("🧠", style = MaterialTheme.typography.headlineMedium)
        }

        GradientTitle(title)
        Spacer(Modifier.height(4.dp))
        content()
    }
}