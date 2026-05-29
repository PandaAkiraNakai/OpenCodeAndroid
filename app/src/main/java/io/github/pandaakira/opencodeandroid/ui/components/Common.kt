package io.github.pandaakira.opencodeandroid.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors

@Composable
fun TerminalCard(
    modifier: Modifier = Modifier,
    terminalPrefix: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.onSurfaceMuted.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(8.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (terminalPrefix) {
                Text(
                    text = "// opencode",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceMuted,
                )
                Spacer(Modifier.height(4.dp))
            }
            content()
        }
    }
}

@Composable
fun LoadingOverlay() {
    val colors = LocalOpenCodeColors.current
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = colors.cyan,
                strokeWidth = 3.dp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "procesando...",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceMuted,
            )
        }
    }
}

@Composable
fun ErrorCard(message: String, modifier: Modifier = Modifier) {
    val colors = LocalOpenCodeColors.current
    TerminalCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = colors.red,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = colors.red,
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    val colors = LocalOpenCodeColors.current
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = colors.cyan,
        modifier = modifier.padding(top = 16.dp, bottom = 8.dp),
    )
}

@Composable
fun CodeText(text: String, modifier: Modifier = Modifier) {
    val colors = LocalOpenCodeColors.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
        color = colors.onSurface,
        fontFamily = FontFamily.Monospace,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.background.copy(alpha = 0.6f))
            .padding(10.dp),
    )
}

@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int? = null,
) {
    val colors = LocalOpenCodeColors.current
    val annotated = buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("```", i) -> {
                    val end = text.indexOf("```", i + 3)
                    if (end > i) {
                        val code = text.substring(i + 3, end).trimStart('\n')
                        withStyle(SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = colors.green,
                            background = colors.background,
                        )) {
                            append(code)
                        }
                        i = end + 3
                    } else {
                        append(text[i])
                        i++
                    }
                }
                text.startsWith("`", i) -> {
                    val end = text.indexOf('`', i + 1)
                    if (end > i) {
                        withStyle(SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = colors.yellow,
                            background = colors.background,
                        )) {
                            append(text.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end > i) {
                        withStyle(SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                            append(text.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append(text[i])
                        i++
                    }
                }
                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurface,
        modifier = modifier,
        maxLines = maxLines ?: Int.MAX_VALUE,
    )
}

@Composable
fun ChatBubble(
    text: String,
    isUser: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalOpenCodeColors.current
    val (bgColor, borderColor, prefix) = if (isUser) {
        Triple(colors.surfaceHigh, colors.cyan.copy(alpha = 0.4f), "> ")
    } else {
        Triple(colors.surface, colors.magenta.copy(alpha = 0.3f), "")
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(12.dp, 12.dp, if (isUser) 2.dp else 12.dp, 12.dp))
                .border(1.dp, borderColor, RoundedCornerShape(12.dp, 12.dp, if (isUser) 2.dp else 12.dp, 12.dp))
                .background(bgColor)
                .padding(12.dp)
        ) {
            if (isUser) {
                Row {
                    Text(
                        text = prefix,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.cyan,
                    )
                    MarkdownText(text = text)
                }
            } else {
                MarkdownText(text = text)
            }
        }
    }
}
