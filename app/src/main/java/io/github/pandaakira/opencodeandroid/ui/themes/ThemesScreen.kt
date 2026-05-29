package io.github.pandaakira.opencodeandroid.ui.themes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.pandaakira.opencodeandroid.data.Settings
import io.github.pandaakira.opencodeandroid.ui.theme.BuiltInThemes
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeShapes
import io.github.pandaakira.opencodeandroid.ui.theme.ThemeDef
import io.github.pandaakira.opencodeandroid.ui.theme.parseHexColor
import io.github.pandaakira.opencodeandroid.ui.theme.toPalette
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemesScreen(
    settings: Settings,
) {
    val colors = LocalOpenCodeColors.current
    val shapes = LocalOpenCodeShapes.current
    val selectedTheme by settings.selectedTheme.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    val themes = BuiltInThemes.all

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "// temas",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onSurface,
                ),
            )
        },
        containerColor = colors.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(themes) { themeDef ->
                val isSelected = selectedTheme?.name == themeDef.name ||
                    (selectedTheme?.name.isNullOrEmpty() && themeDef.name == "Cyberpunk")

                ThemeCard(
                    themeDef = themeDef,
                    isSelected = isSelected,
                    onClick = {
                        scope.launch {
                            if (themeDef.name == "Cyberpunk") {
                                settings.clearTheme()
                            } else {
                                val json = Json.encodeToString(ThemeDef.serializer(), themeDef)
                                settings.saveTheme(themeDef.name, json)
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ThemeCard(
    themeDef: ThemeDef,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    val themeColors = themeDef.colors.toPalette()
    val cardCorner = themeDef.corner.dp
    val cardBorder = themeDef.border

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else cardBorder.dp,
                color = if (isSelected) colors.cyan else themeColors.onSurfaceMuted.copy(alpha = 0.3f),
                shape = RoundedCornerShape(cardCorner),
            ),
        colors = CardDefaults.cardColors(containerColor = themeColors.surface),
        shape = RoundedCornerShape(cardCorner),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = themeDef.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = themeColors.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = buildString {
                            append(themeDef.font)
                            append(" · ")
                            append(themeDef.iconStyle)
                            append(" · ")
                            append("${themeDef.corner}dp")
                            if (themeDef.backgroundEffect != null) {
                                append(" · ")
                                append(themeDef.backgroundEffect)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = themeColors.onSurfaceMuted,
                    )
                }
                if (isSelected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Seleccionado",
                        tint = themeColors.cyan,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            SwatchRow(themeColors)
        }
    }
}

@Composable
private fun SwatchRow(palette: io.github.pandaakira.opencodeandroid.ui.theme.OpenCodePalette) {
    val swatches = listOf(
        palette.background,
        palette.surface,
        palette.yellow,
        palette.magenta,
        palette.cyan,
        palette.green,
        palette.orange,
        palette.red,
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        swatches.forEach { color ->
            Canvas(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
            ) {
            }
        }
    }
}
