package io.github.pandaakira.opencodeandroid.ui.sessions

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.pandaakira.opencodeandroid.data.OpenCodeApi
import io.github.pandaakira.opencodeandroid.data.models.Session
import io.github.pandaakira.opencodeandroid.ui.components.ErrorCard
import io.github.pandaakira.opencodeandroid.ui.components.LoadingOverlay
import io.github.pandaakira.opencodeandroid.ui.components.TerminalCard
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(
    api: OpenCodeApi?,
    onSessionClick: (String, String) -> Unit,
    onUnauthorized: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    var sessions by remember { mutableStateOf<List<Session>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var refreshing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun loadSessions(isRefresh: Boolean = false) {
        scope.launch {
            if (isRefresh) refreshing = true else loading = true
            error = null
            val apiClient = api ?: run {
                error = "No hay servidor configurado"
                loading = false
                refreshing = false
                return@launch
            }
            apiClient.sessions().fold(
                onSuccess = { sessions = it },
                onFailure = { e ->
                    error = e.message ?: "Error al cargar sesiones"
                    if (e.message?.contains("401") == true || e.message?.contains("403") == true) {
                        onUnauthorized()
                    }
                }
            )
            loading = false
            refreshing = false
        }
    }

    LaunchedEffect(api) {
        loadSessions()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "// sesiones",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    IconButton(onClick = { loadSessions(true) }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refrescar",
                            tint = colors.cyan,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onSurface,
                ),
            )
        },
        floatingActionButton = {
            if (api != null) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = colors.cyan,
                    contentColor = colors.background,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nueva sesion")
                }
            }
        },
        containerColor = colors.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                api == null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ChatBubbleOutline,
                                contentDescription = null,
                                tint = colors.onSurfaceMuted,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Configura el servidor en Ajustes",
                                color = colors.onSurfaceMuted,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                loading -> LoadingOverlay()
                else -> {
                    PullToRefreshBox(
                        isRefreshing = refreshing,
                        onRefresh = { loadSessions(true) },
                    ) {
                        if (sessions.isEmpty() && error == null) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    "Sin sesiones. Toca + para crear una.",
                                    color = colors.onSurfaceMuted,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.animateContentSize(),
                            ) {
                                if (error != null) {
                                    item {
                                        ErrorCard(error!!)
                                    }
                                }
                                items(sessions, key = { it.id }) { session ->
                                    SessionCard(
                                        session = session,
                                        onClick = { onSessionClick(session.id, session.title ?: "Sesion") },
                                        onDelete = {
                                            scope.launch {
                                                api?.deleteSession(session.id)?.fold(
                                                    onSuccess = {
                                                        loadSessions()
                                                    },
                                                    onFailure = { e ->
                                                        error = e.message ?: "Error al eliminar sesion"
                                                    }
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateSessionDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title ->
                scope.launch {
                    api?.createSession(title = title.ifBlank { null })?.fold(
                        onSuccess = {
                            showCreateDialog = false
                            loadSessions()
                        },
                        onFailure = { e -> error = e.message },
                    )
                }
            },
        )
    }
}

@Composable
private fun SessionCard(
    session: Session,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val title = session.title ?: "Sesion sin titulo"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "// $title",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.cyan,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "id: ${session.id.take(12)}...",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceMuted,
                )
            }
            IconButton(onClick = { showDeleteConfirm = true }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = colors.red.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Eliminar sesion") },
            text = { Text("Vas a eliminar \"$title\" y todo su historial.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text("Eliminar", color = colors.red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar")
                }
            },
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceMuted,
        )
    }
}

@Composable
private fun CreateSessionDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    var title by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva sesion") },
        text = {
            Column {
                Text(
                    "Dale un nombre (opcional):",
                    color = colors.onSurfaceMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("ej: bug del login") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = colors.background,
                        unfocusedContainerColor = colors.background,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        cursorColor = colors.cyan,
                        focusedIndicatorColor = colors.cyan,
                    ),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(title) }) {
                Text("Crear", color = colors.cyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = colors.surface,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurfaceMuted,
    )
}
