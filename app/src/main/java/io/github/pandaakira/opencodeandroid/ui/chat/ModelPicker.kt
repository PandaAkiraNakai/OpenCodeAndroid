package io.github.pandaakira.opencodeandroid.ui.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.pandaakira.opencodeandroid.data.models.ProviderInfo
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeShapes

@Composable
fun ModelPicker(
    providers: List<ProviderInfo>,
    connectedProviders: List<String>,
    selectedModel: String,
    onModelSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalOpenCodeColors.current
    val shapes = LocalOpenCodeShapes.current
    var showDialog by remember { mutableStateOf(false) }

    val currentModelDisplay = remember(selectedModel, providers) {
        when {
            providers.isEmpty() -> "Cargando modelos..."
            selectedModel.isBlank() -> "Default"
            else -> {
                val parts = selectedModel.split("/")
                if (parts.size == 2) {
                    val provider = providers.find { it.id == parts[0] }
                    val model = provider?.models?.get(parts[1])
                    "${provider?.name ?: parts[0]} - ${model?.name ?: parts[1]}"
                } else {
                    selectedModel
                }
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showDialog = true },
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(shapes.cornerSmall.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.SmartToy,
                contentDescription = null,
                tint = colors.cyan,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Modelo",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceMuted,
                )
                Text(
                    text = currentModelDisplay,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                )
            }
        }
    }

    if (showDialog) {
        ModelPickerDialog(
            providers = providers,
            connectedProviders = connectedProviders,
            selectedModel = selectedModel,
            onModelSelected = { model ->
                onModelSelected(model)
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }
}

@Composable
private fun ModelPickerDialog(
    providers: List<ProviderInfo>,
    connectedProviders: List<String>,
    selectedModel: String,
    onModelSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    val shapes = LocalOpenCodeShapes.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Seleccionar modelo",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    ModelItem(
                        text = "Default (servidor decide)",
                        isSelected = selectedModel.isBlank(),
                        onClick = { onModelSelected("") },
                    )
                }

                providers.filter { it.id in connectedProviders || connectedProviders.isEmpty() }
                    .forEach { provider ->
                        item {
                            Text(
                                text = provider.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.cyan,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }

                        items(provider.models.entries.toList()) { (modelKey, model) ->
                            val modelId = "${provider.id}/$modelKey"
                            ModelItem(
                                text = model.name ?: modelKey,
                                isSelected = selectedModel == modelId,
                                onClick = { onModelSelected(modelId) },
                            )
                        }
                    }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = colors.onSurfaceMuted)
            }
        },
        containerColor = colors.surface,
        shape = RoundedCornerShape(shapes.corner.dp),
    )
}

@Composable
private fun ModelItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    val shapes = LocalOpenCodeShapes.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) colors.cyan.copy(alpha = 0.1f) else colors.surfaceHigh,
        ),
        shape = RoundedCornerShape(shapes.cornerSmall.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) colors.cyan else colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Seleccionado",
                    tint = colors.cyan,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
