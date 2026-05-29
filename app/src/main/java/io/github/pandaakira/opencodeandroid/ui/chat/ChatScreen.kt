package io.github.pandaakira.opencodeandroid.ui.chat

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.pandaakira.opencodeandroid.data.AttachmentInput
import io.github.pandaakira.opencodeandroid.data.Attachments
import io.github.pandaakira.opencodeandroid.data.OpenCodeApi
import io.github.pandaakira.opencodeandroid.data.models.MessageEntry
import io.github.pandaakira.opencodeandroid.data.models.Part
import io.github.pandaakira.opencodeandroid.data.models.ProviderInfo
import io.github.pandaakira.opencodeandroid.ui.components.ChatBubble
import io.github.pandaakira.opencodeandroid.ui.components.TerminalCard
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Adjunto asociado a un mensaje (enviado o recibido). url puede ser data: o ruta del server. */
data class MsgAttachment(
    val mime: String,
    val filename: String,
    val url: String,
) {
    val isImage: Boolean get() = mime.startsWith("image/")
}

data class ChatMessage(
    val entry: MessageEntry?,
    val text: String = "",
    val isUser: Boolean,
    val isTool: Boolean = false,
    val isPending: Boolean = false,
    val error: String? = null,
    val attachments: List<MsgAttachment> = emptyList(),
)

private fun List<Part>.toAttachments(): List<MsgAttachment> =
    filter { it.type == "file" && !it.url.isNullOrBlank() }
        .map { MsgAttachment(it.mime ?: "application/octet-stream", it.filename ?: "archivo", it.url!!) }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    api: OpenCodeApi,
    sessionId: String,
    sessionTitle: String,
    providers: List<ProviderInfo> = emptyList(),
    connectedProviders: List<String> = emptyList(),
    selectedModel: String = "",
    onModelSelected: (String) -> Unit = {},
    onBack: () -> Unit,
    onUnauthorized: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    val context = LocalContext.current
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var sseJob by remember { mutableStateOf<Job?>(null) }

    // Adjuntos pendientes de enviar (ya codificados como data URL).
    val pendingAttachments = remember { mutableStateListOf<AttachmentInput>() }
    var encoding by remember { mutableStateOf(false) }

    fun addAttachmentFromUri(uri: android.net.Uri?) {
        if (uri == null) return
        scope.launch {
            encoding = true
            val att = withContext(Dispatchers.IO) {
                runCatching { Attachments.fromUri(context, uri) }.getOrNull()
            }
            encoding = false
            if (att != null) pendingAttachments.add(att)
            else Toast.makeText(context, "No se pudo leer el archivo", Toast.LENGTH_SHORT).show()
        }
    }

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri -> addAttachmentFromUri(uri) }
    val pickFile = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri -> addAttachmentFromUri(uri) }

    // Dictado por voz: el reconocimiento ocurre en el dispositivo y devuelve texto.
    // El audio nunca se envia al servidor, asi que no gasta tokens.
    val dictate = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
            }
        }
    }

    fun startDictation() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, java.util.Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla ahora...")
        }
        try {
            dictate.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Este dispositivo no tiene reconocimiento de voz", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(sessionId) {
        sseJob = scope.launch {
            api.events()
                .catch { }
                .collect { event ->
                    when (event.event) {
                        "message.delta", "text.delta", "delta" -> {
                            val lastMsg = messages.lastOrNull()
                            if (lastMsg != null && lastMsg.isPending) {
                                val idx = messages.lastIndex
                                val newText = lastMsg.text + extractTextFromSseData(event.data)
                                messages[idx] = lastMsg.copy(text = newText, isPending = false)
                            } else if (lastMsg != null && !lastMsg.isUser && !lastMsg.isTool) {
                                val idx = messages.lastIndex
                                messages[idx] = lastMsg.copy(text = lastMsg.text + extractTextFromSseData(event.data))
                            }
                        }
                        "message.stop", "done", "complete" -> {
                            sending = false
                        }
                    }
                }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            sseJob?.cancel()
        }
    }

    fun loadMessages() {
        scope.launch {
            loading = true
            error = null
            api.messages(sessionId)?.fold(
                onSuccess = { entries ->
                    messages.clear()
                    entries.forEach { entry ->
                        val role = entry.info.role
                        val textParts = entry.parts.filter { it.type == "text" }
                        val attachments = entry.parts.toAttachments()
                        val toolParts = entry.parts.filter { it.type in listOf("tool_use", "tool_result", "tool_call") }

                        if (textParts.isNotEmpty() || attachments.isNotEmpty()) {
                            val combinedText = textParts.joinToString("\n") { it.text ?: "" }
                            messages.add(
                                ChatMessage(
                                    entry = entry,
                                    text = combinedText,
                                    isUser = role == "user",
                                    attachments = attachments,
                                )
                            )
                        }

                        toolParts.forEach { part ->
                            val label = when (part.type) {
                                "tool_use", "tool_call" -> "[tool] ${part.tool ?: ""}"
                                "tool_result" -> "[result] ${part.tool ?: ""}"
                                else -> "[${part.type}]"
                            }
                            val content = part.result ?: part.text ?: part.input?.toString() ?: ""
                            messages.add(
                                ChatMessage(
                                    entry = entry,
                                    text = "$label\n$content",
                                    isUser = false,
                                    isTool = true,
                                )
                            )
                        }
                    }
                },
                onFailure = { e ->
                    error = e.message ?: "Error al cargar mensajes"
                    if (e.message?.contains("401") == true || e.message?.contains("403") == true) {
                        onUnauthorized()
                    }
                },
            )
            loading = false
        }
    }

    LaunchedEffect(sessionId) {
        loadMessages()
    }

    LaunchedEffect(messages.size) {
        if (!loading && messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun send() {
        val text = inputText.trim()
        if ((text.isEmpty() && pendingAttachments.isEmpty()) || sending || encoding) return
        val attachmentsToSend = pendingAttachments.toList()
        inputText = ""
        pendingAttachments.clear()
        messages.add(
            ChatMessage(
                entry = null,
                text = text,
                isUser = true,
                attachments = attachmentsToSend.map { MsgAttachment(it.mime, it.filename, it.dataUrl) },
            )
        )
        messages.add(ChatMessage(entry = null, text = "", isUser = false, isPending = true))
        sending = true
        scope.launch {
            api.sendMessage(
                sessionId = sessionId,
                text = text,
                attachments = attachmentsToSend,
                model = selectedModel.ifBlank { null },
            ).fold(
                onSuccess = { response ->
                    val lastMsg = messages.lastOrNull()
                    if (lastMsg != null && lastMsg.isPending && lastMsg.text.isEmpty()) {
                        messages.removeAt(messages.lastIndex)
                        val textParts = response.parts.filter { it.type == "text" }
                        val attachments = response.parts.toAttachments()
                        val toolParts = response.parts.filter { it.type in listOf("tool_use", "tool_result", "tool_call") }

                        if (textParts.isNotEmpty() || attachments.isNotEmpty()) {
                            val combinedText = textParts.joinToString("\n") { it.text ?: "" }
                            messages.add(ChatMessage(entry = null, text = combinedText, isUser = false, attachments = attachments))
                        } else if (toolParts.isEmpty()) {
                            messages.add(ChatMessage(entry = null, text = "[respuesta vacia]", isUser = false))
                        }

                        toolParts.forEach { part ->
                            val label = when (part.type) {
                                "tool_use", "tool_call" -> "[tool] ${part.tool ?: ""}"
                                "tool_result" -> "[result] ${part.tool ?: ""}"
                                else -> "[${part.type}]"
                            }
                            val content = part.result ?: part.text ?: part.input?.toString() ?: ""
                            messages.add(
                                ChatMessage(
                                    entry = null,
                                    text = "$label\n$content",
                                    isUser = false,
                                    isTool = true,
                                )
                            )
                        }
                    }
                    sending = false
                },
                onFailure = { e ->
                    val lastMsg = messages.lastOrNull()
                    if (lastMsg != null && lastMsg.isPending) {
                        messages.removeAt(messages.lastIndex)
                    }
                    val msg = e.message ?: "Error desconocido"
                    messages.add(ChatMessage(entry = null, text = msg, isUser = false, error = msg))
                    if (msg.contains("401") || msg.contains("403")) {
                        onUnauthorized()
                    }
                    sending = false
                },
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "// $sessionTitle",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = colors.onSurface,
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
                .consumeWindowInsets(padding)
                .padding(padding)
                .imePadding(),
        ) {
            when {
                loading -> {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.cyan)
                    }
                }
                error != null && messages.isEmpty() -> {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = error ?: "",
                            color = colors.red,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(messages) { msg ->
                            when {
                                msg.isPending -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Start,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                color = colors.cyan,
                                                strokeWidth = 2.dp,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "Procesando...",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.onSurfaceMuted,
                                            )
                                        }
                                    }
                                }
                                msg.isTool -> {
                                    TerminalCard {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.green,
                                        )
                                    }
                                }
                                else -> {
                                    if (msg.text.isNotBlank()) {
                                        ChatBubble(
                                            text = msg.text,
                                            isUser = msg.isUser,
                                        )
                                    }
                                    msg.attachments.forEach { att ->
                                        Spacer(Modifier.size(6.dp))
                                        AttachmentView(api = api, attachment = att, isUser = msg.isUser)
                                    }
                                    if (msg.error != null) {
                                        Text(
                                            text = msg.error,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.red,
                                            modifier = Modifier.padding(start = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Chips de adjuntos pendientes.
            if (pendingAttachments.isNotEmpty() || encoding) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    pendingAttachments.forEachIndexed { index, att ->
                        PendingChip(att = att, onRemove = { pendingAttachments.removeAt(index) })
                    }
                    if (encoding) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = colors.cyan)
                            Spacer(Modifier.width(6.dp))
                            Text("Adjuntando...", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceMuted)
                        }
                    }
                }
            }

            ModelPicker(
                providers = providers,
                connectedProviders = connectedProviders,
                selectedModel = selectedModel,
                onModelSelected = onModelSelected,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                var menuOpen by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Adjuntar", tint = colors.cyan)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Imagen / foto") },
                            leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Archivo") },
                            leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                pickFile.launch("*/*")
                            },
                        )
                    }
                }
                IconButton(onClick = { startDictation() }) {
                    Icon(Icons.Default.Mic, contentDescription = "Dictar por voz", tint = colors.cyan)
                }
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            "Habla o escribe...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceMuted,
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        cursorColor = colors.cyan,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    maxLines = 4,
                )
                Spacer(Modifier.width(4.dp))
                val canSend = (inputText.isNotBlank() || pendingAttachments.isNotEmpty()) && !sending && !encoding
                IconButton(
                    onClick = { send() },
                    enabled = canSend,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar",
                        tint = if (canSend) colors.cyan else colors.onSurfaceMuted,
                    )
                }
            }
        }
    }
}

/** Chip de un adjunto pendiente de enviar. */
@Composable
private fun PendingChip(att: AttachmentInput, onRemove: () -> Unit) {
    val colors = LocalOpenCodeColors.current
    Row(
        modifier = Modifier
            .background(colors.surfaceHigh, RoundedCornerShape(8.dp))
            .padding(start = 8.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = when {
            att.mime.startsWith("image/") -> Icons.Default.Image
            att.mime.startsWith("audio/") -> Icons.Default.AudioFile
            else -> Icons.Default.Description
        }
        Icon(icon, contentDescription = null, tint = colors.cyan, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = att.filename,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurface,
            modifier = Modifier.widthIn(max = 140.dp),
            maxLines = 1,
        )
        IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Quitar", tint = colors.onSurfaceMuted, modifier = Modifier.size(14.dp))
        }
    }
}

/** Render de un adjunto dentro de un mensaje: imagen inline o tarjeta con guardar/compartir. */
@Composable
private fun AttachmentView(api: OpenCodeApi, attachment: MsgAttachment, isUser: Boolean) {
    val colors = LocalOpenCodeColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun withBytes(action: (ByteArray) -> Unit) {
        scope.launch {
            val bytes = withContext(Dispatchers.IO) { api.downloadBytes(attachment.url).getOrNull() }
            if (bytes != null) action(bytes)
            else Toast.makeText(context, "No se pudo obtener el archivo", Toast.LENGTH_SHORT).show()
        }
    }

    fun save() = withBytes { bytes ->
        val ok = Attachments.saveToDownloads(context, attachment.filename, attachment.mime, bytes)
        Toast.makeText(
            context,
            if (ok) "Guardado en Descargas: ${attachment.filename}" else "No se pudo guardar",
            Toast.LENGTH_SHORT,
        ).show()
    }

    fun share() = withBytes { bytes ->
        Attachments.shareBytes(context, attachment.filename, attachment.mime, bytes)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        if (attachment.isImage) {
            Column(horizontalAlignment = if (isUser) Alignment.End else Alignment.Start) {
                RemoteImage(
                    api = api,
                    url = attachment.url,
                    modifier = Modifier
                        .widthIn(max = 240.dp)
                        .heightIn(max = 240.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Row {
                    IconButton(onClick = { save() }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Download, contentDescription = "Guardar", tint = colors.onSurfaceMuted, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { share() }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir", tint = colors.onSurfaceMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .background(colors.surfaceHigh, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val icon = if (attachment.mime.startsWith("audio/")) Icons.Default.AudioFile else Icons.Default.Description
                Icon(icon, contentDescription = null, tint = colors.cyan, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = attachment.filename,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f, fill = false).widthIn(max = 150.dp),
                    maxLines = 2,
                )
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = { save() }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Download, contentDescription = "Guardar", tint = colors.onSurfaceMuted, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { share() }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir", tint = colors.onSurfaceMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/** Carga los bytes de la imagen (data: o GET autenticado) y la decodifica para mostrarla. */
@Composable
private fun RemoteImage(api: OpenCodeApi, url: String, modifier: Modifier = Modifier) {
    val colors = LocalOpenCodeColors.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, url) {
        value = withContext(Dispatchers.IO) {
            api.downloadBytes(url).getOrNull()?.let { bytes ->
                runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
            }
        }
    }
    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = "Imagen adjunta",
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
    } else {
        Box(
            modifier = modifier
                .size(120.dp)
                .background(colors.surfaceHigh, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = colors.cyan)
        }
    }
}

private fun extractTextFromSseData(data: String): String {
    return try {
        val json = kotlinx.serialization.json.Json.parseToJsonElement(data)
        when (json) {
            is kotlinx.serialization.json.JsonObject -> {
                json["text"]?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content }
                    ?: json["content"]?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content }
                    ?: json["delta"]?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content }
                    ?: ""
            }
            else -> data
        }
    } catch (e: Exception) {
        data
    }
}
