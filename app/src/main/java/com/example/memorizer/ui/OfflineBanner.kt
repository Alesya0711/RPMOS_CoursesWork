package com.example.memorizer.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memorizer.data.local.ConnectionState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Полоса сверху экрана, пока на экране сохранённые данные вместо свежих. */
@Composable
fun OfflineBanner() {
    val status by ConnectionState.status.collectAsState()

    if (!status.offline) return

    val savedAt = status.cachedAt?.let {
        SimpleDateFormat("dd.MM HH:mm", Locale("ru")).format(Date(it))
    }

    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Нет связи с сервером. Показаны сохранённые данные" +
                    (if (savedAt != null) " от $savedAt" else "") + ".",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}
