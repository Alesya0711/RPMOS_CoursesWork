package com.example.memorizer.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/** Фон приложения: тёмный с фиолетовыми и бирюзовым свечением, как на сайте. */
@Composable
fun AppBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .drawBehind {
                val radius = size.maxDimension * 0.75f
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0x404F46E5), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = radius
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0x4D9333EA), Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = radius
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0x2606B6D4), Color.Transparent),
                        center = Offset(size.width / 2f, size.height),
                        radius = radius
                    )
                )
            }
    ) {
        // Без этого текст вне Surface остаётся чёрным
        CompositionLocalProvider(LocalContentColor provides TextMain) {
            content()
        }
    }
}

/** Карточка в стиле сайта: стекло, рамка, скругление 18. */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.cardColors(containerColor = CardBg),
    content: @Composable ColumnScope.() -> Unit
) {
    androidx.compose.material3.Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = colors,
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

/** Основная кнопка: градиент индиго → фиолетовый. */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Indigo, Violet, Purple)))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                content()
            }
        }
    }
}

/** Второстепенная кнопка: тёмное стекло с фиолетовой рамкой. */
@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(GhostBg)
            .border(1.dp, GhostBorder, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides Color(0xFFE2E8F0)) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                content()
            }
        }
    }
}

/** Кнопка сплошного цвета (оценки ответа). */
@Composable
fun SolidButton(
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(color)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                content()
            }
        }
    }
}

/** Заголовок экрана с градиентом, как логотип на сайте. */
@Composable
fun GradientTitle(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(
            brush = Brush.linearGradient(
                listOf(Color(0xFFA5B4FC), Color(0xFFC084FC), Color(0xFF38BDF8))
            )
        )
    )
}

/** Значок-«таблетка» с градиентом (XP, серия). */
@Composable
fun GradientPill(text: String, from: Color, to: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(from, to)))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        color = Color.White,
        style = MaterialTheme.typography.labelLarge
    )
}

@Composable
fun StreakBadge(text: String, modifier: Modifier = Modifier) =
    GradientPill(text, Color(0xFFF59E0B), Color(0xFFEF4444), modifier)

@Composable
fun XpBadge(text: String, modifier: Modifier = Modifier) =
    GradientPill(text, Cyan, Color(0xFF3B82F6), modifier)

/** Плитка с крупным числом и подписью. */
@Composable
fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x14FFFFFF))
            .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}
