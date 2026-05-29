package io.github.pandaakira.opencodeandroid.ui.files

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.pandaakira.opencodeandroid.data.OpenCodeApi
import io.github.pandaakira.opencodeandroid.data.models.FileNode
import io.github.pandaakira.opencodeandroid.ui.components.CodeText
import io.github.pandaakira.opencodeandroid.ui.components.ErrorCard
import io.github.pandaakira.opencodeandroid.ui.components.LoadingOverlay
import io.github.pandaakira.opencodeandroid.ui.components.TerminalCard
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen(
    api: OpenCodeApi?,
    onUnauthorized: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    var currentPath by remember { mutableStateOf("/") }
    val pathStack = remember { mutableStateListOf<String>() }
    var entries by remember { mutableStateOf<List<FileNode>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<String>>(emptyList()) }
    var showFileContent by remember { mutableStateOf<String?>(null) }
    var fileContent by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun loadDir(path: String) {
        if (api == null) return
        scope.launch {
            loading = true
            error = null
            api.listFiles(path).fold(
                onSuccess = { nodes ->
                    entries = (nodes ?: emptyList()).sortedBy { it.type != "directory" }
                },
                onFailure = { e ->
                    error = e.message ?: "Error al leer directorio"
                    if (e.message?.contains("401") == true || e.message?.contains("403") == true) {
                        onUnauthorized()
                    }
                },
            )
            loading = false
        }
    }

    fun navigateTo(path: String) {
        pathStack.add(currentPath)
        currentPath = path
        loadDir(path)
    }

    fun navigateUp() {
        if (pathStack.isNotEmpty()) {
            currentPath = pathStack.removeLast()
            loadDir(currentPath)
        }
    }

    LaunchedEffect(api) {
        loadDir(currentPath)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "// archivos",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Buscar",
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
        containerColor = colors.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (api == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Configura el servidor en Ajustes",
                        color = colors.onSurfaceMuted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                return@Column
            }

            if (showSearch) {
                TextField(
                    value = searchQuery,
                    onValueChange = { q ->
                        searchQuery = q
                        if (q.length >= 2) {
                            scope.launch {
                                api.findFiles(q, limit = 20).fold(
                                    onSuccess = { searchResults = it },
                                    onFailure = { },
                                )
                            }
                        }
                    },
                    placeholder = { Text("Buscar archivos...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        cursorColor = colors.cyan,
                        focusedIndicatorColor = colors.cyan,
                    ),
                    singleLine = true,
                )

                if (searchResults.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .animateContentSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        items(searchResults) { path ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showSearch = false
                                        searchResults = emptyList()
                                        searchQuery = ""
                                        val parent = path.substringBeforeLast("/", "/")
                                        currentPath = parent
                                        pathStack.clear()
                                        loadDir(parent)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.FileOpen,
                                    contentDescription = null,
                                    tint = colors.green,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    path,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            BreadcrumbBar(
                path = currentPath,
                onNavigate = { path ->
                    pathStack.clear()
                    currentPath = path
                    loadDir(path)
                },
                canGoUp = pathStack.isNotEmpty(),
                onGoUp = { navigateUp() },
            )

            when {
                loading -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { LoadingOverlay() }
                error != null -> Box(Modifier.weight(1f)) { ErrorCard(error!!, modifier = Modifier.padding(12.dp)) }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(entries, key = { "${currentPath}/${it.name}" }) { node ->
                            FileEntry(
                                node = node,
                                onClick = {
                                    if (node.type == "directory") {
                                        navigateTo("$currentPath${if (currentPath.endsWith("/")) "" else "/"}${node.name}")
                                    } else {
                                        scope.launch {
                                            val fullPath = "$currentPath${if (currentPath.endsWith("/")) "" else "/"}${node.name}"
                                            api.readFile(fullPath).fold(
                                                onSuccess = {
                                                    showFileContent = node.name
                                                    fileContent = it.content
                                                },
                                                onFailure = { error = it.message },
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFileContent != null) {
        AlertDialog(
            onDismissRequest = { showFileContent = null },
            title = {
                Text(
                    showFileContent!!,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.cyan,
                )
            },
            text = {
                CodeText(
                    text = fileContent.take(8000),
                    modifier = Modifier.fillMaxWidth().height(400.dp),
                )
            },
            confirmButton = {
                TextButton(onClick = { showFileContent = null }) {
                    Text("Cerrar", color = colors.cyan)
                }
            },
            containerColor = colors.surface,
        )
    }
}

@Composable
private fun BreadcrumbBar(
    path: String,
    onNavigate: (String) -> Unit,
    canGoUp: Boolean,
    onGoUp: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (canGoUp) {
            Text(
                text = "..",
                style = MaterialTheme.typography.labelMedium,
                color = colors.cyan,
                modifier = Modifier.clickable(onClick = onGoUp),
            )
            Text(
                " / ",
                color = colors.onSurfaceMuted,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        val parts = path.split("/").filter { it.isNotEmpty() }
        var accumulated = ""
        parts.forEachIndexed { index, part ->
            accumulated += "/$part"
            Text(
                text = part,
                style = MaterialTheme.typography.labelMedium,
                color = if (index == parts.lastIndex) colors.onSurface else colors.cyan,
                modifier = if (index < parts.lastIndex) Modifier.clickable { onNavigate(accumulated) } else Modifier,
            )
            if (index < parts.lastIndex) {
                Text(
                    " / ",
                    color = colors.onSurfaceMuted,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileEntry(
    node: FileNode,
    onClick: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    val isDir = node.type == "directory"
    val icon = fileIcon(node.name, isDir)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (isDir) colors.yellow else colors.onSurfaceMuted,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = node.name + if (isDir) "/" else "",
            style = MaterialTheme.typography.labelMedium,
            color = if (isDir) colors.yellow else colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (node.size != null && !isDir) {
            Text(
                formatSize(node.size),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceMuted,
            )
        }
    }
}

private fun fileIcon(name: String, isDir: Boolean): ImageVector {
    if (isDir) return Icons.Default.Folder
    val ext = name.substringAfterLast('.', "").lowercase()
    return when (ext) {
        in listOf("kt", "java", "py", "js", "ts", "tsx", "jsx", "rs", "go", "c", "cpp", "h", "swift", "rb", "php", "sql", "sh", "bash", "zsh") -> Icons.Default.Code
        in listOf("txt", "md", "json", "xml", "yaml", "yml", "toml", "cfg", "ini", "csv", "log") -> Icons.Default.TextSnippet
        in listOf("png", "jpg", "jpeg", "gif", "svg", "webp", "bmp") -> Icons.Default.Image
        in listOf("mp4", "mkv", "avi", "mov", "webm") -> Icons.Default.Movie
        in listOf("mp3", "wav", "flac", "ogg", "m4a") -> Icons.Default.MusicNote
        "pdf" -> Icons.Default.PictureAsPdf
        else -> Icons.Default.InsertDriveFile
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
    else -> "${bytes / (1024 * 1024 * 1024)} GB"
}
