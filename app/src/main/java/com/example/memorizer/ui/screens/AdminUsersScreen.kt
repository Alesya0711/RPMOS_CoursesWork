package com.example.memorizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.remote.model.AdminUserView
import com.example.memorizer.ui.theme.Card
import com.example.memorizer.ui.theme.Cyan
import com.example.memorizer.ui.theme.OutlinedButton
import com.example.memorizer.ui.theme.PurpleLight
import com.example.memorizer.ui.theme.RoseLight
import com.example.memorizer.ui.theme.Success
import com.example.memorizer.ui.theme.TextMuted
import com.example.memorizer.ui.viewmodel.AdminValidation
import com.example.memorizer.ui.viewmodel.AdminViewModel

/**
 * Экран управления учётными записями пользователей.
 *
 * Позволяет администратору просматривать и искать пользователей,
 * блокировать и разблокировать учётные записи, изменять роли
 * и сбрасывать пароли.
 *
 * @param viewModel модель представления для выполнения операций с пользователями.
 * @param currentUsername логин текущего администратора.
 */
@Composable
fun AdminUsersScreen(
    viewModel: AdminViewModel,
    currentUsername: String
) {
    val state by viewModel.users.collectAsState()

    var query by remember { mutableStateOf("") }
    var userToBlock by remember { mutableStateOf<AdminUserView?>(null) }
    var userToChangeRole by remember { mutableStateOf<AdminUserView?>(null) }
    var userForPassword by remember { mutableStateOf<AdminUserView?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var passwordBusy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    val visible = AdminValidation.filterUsers(state.users, query)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AdminHeader("Пользователи", "Блокировка и разблокировка учётных записей, смена ролей.")

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Поиск по логину или e-mail") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Всего: ${state.users.size} · Заблокировано: ${state.users.count { !it.active }}",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        StatusMessages(state.message, state.error)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = visible, key = { it.id }) { user ->
                UserCard(
                    user = user,
                    isSelf = user.username == currentUsername,
                    onToggleActive = {
                        if (user.active) {
                            userToBlock = user
                        } else {
                            viewModel.setUserActive(user.id, true)
                        }
                    },
                    onChangeRole = { userToChangeRole = user },
                    onResetPassword = {
                        passwordError = null
                        passwordBusy = false
                        userForPassword = user
                    }
                )
            }

            if (visible.isEmpty() && !state.isLoading) {
                item {
                    Text("Пользователи не найдены", color = TextMuted)
                }
            }
        }
    }

    userToBlock?.let { user ->
        ConfirmDialog(
            title = "Заблокировать пользователя?",
            text = "«${user.username}» не сможет войти в систему, пока вы не разблокируете учётную запись.",
            confirmText = "Заблокировать",
            onConfirm = {
                viewModel.setUserActive(user.id, false)
                userToBlock = null
            },
            onDismiss = { userToBlock = null }
        )
    }

    userToChangeRole?.let { user ->
        ConfirmDialog(
            title = "Изменить роль?",
            text = if (user.admin) {
                "У «${user.username}» будут отозваны права администратора."
            } else {
                "«${user.username}» станет администратором и получит доступ к панели управления."
            },
            confirmText = if (user.admin) "Сделать пользователем" else "Сделать администратором",
            onConfirm = {
                viewModel.changeUserRole(user.id, makeAdmin = !user.admin)
                userToChangeRole = null
            },
            onDismiss = { userToChangeRole = null }
        )
    }

    userForPassword?.let { user ->
        TextInputDialog(
            title = "Новый пароль для «${user.username}»",
            label = "Новый пароль (6–72 символа)",
            initial = "",
            confirmText = "Сменить",
            error = passwordError,
            busy = passwordBusy,
            maxLength = 72,
            password = true,
            onDismiss = { userForPassword = null },
            onConfirm = { password ->
                val problem = AdminValidation.password(password)

                if (problem != null) {
                    passwordError = problem
                } else {
                    passwordBusy = true
                    passwordError = null
                    viewModel.resetPassword(user.id, password) { error ->
                        passwordBusy = false
                        if (error == null) {
                            userForPassword = null
                        } else {
                            passwordError = error
                        }
                    }
                }
            }
        )
    }
}

/**
 * Отображает карточку пользователя с основной информацией и доступными действиями.
 *
 * Для текущего администратора операции блокировки и изменения роли скрываются.
 *
 * @param user данные отображаемого пользователя.
 * @param isSelf признак того, что карточка принадлежит текущему администратору.
 * @param onToggleActive обработчик блокировки или разблокировки учётной записи.
 * @param onChangeRole обработчик изменения роли пользователя.
 * @param onResetPassword обработчик открытия формы смены пароля.
 */
@Composable
private fun UserCard(
    user: AdminUserView,
    isSelf: Boolean,
    onToggleActive: () -> Unit,
    onChangeRole: () -> Unit,
    onResetPassword: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    user.username + if (isSelf) " (вы)" else "",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Pill(roleLabel(user.role), if (user.admin) PurpleLight else Cyan)
                Pill(
                    if (user.active) "Активен" else "Заблокирован",
                    if (user.active) Success else RoseLight
                )
            }

            Text(
                user.email.ifBlank { "e-mail не указан" },
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Text(
                "XP: ${user.xpPoints} · Серия: ${user.streak} · " +
                        "Активность: ${user.lastActivity ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            // Себя заблокировать или лишить прав нельзя: сервер это запрещает
            if (!isSelf) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleActive,
                        modifier = Modifier.weight(1f)
                    ) { Text(if (user.active) "Блокировать" else "Разблокировать") }

                    OutlinedButton(
                        onClick = onChangeRole,
                        modifier = Modifier.weight(1f)
                    ) { Text(if (user.admin) "Снять права" else "Сделать админом") }
                }
            }

            OutlinedButton(
                onClick = onResetPassword,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Сменить пароль") }
        }
    }
}