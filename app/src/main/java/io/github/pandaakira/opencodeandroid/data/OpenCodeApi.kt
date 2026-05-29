package io.github.pandaakira.opencodeandroid.data

import android.util.Log
import io.github.pandaakira.opencodeandroid.data.models.CreateSessionRequest
import io.github.pandaakira.opencodeandroid.data.models.FileContentResponse
import io.github.pandaakira.opencodeandroid.data.models.FileNode
import io.github.pandaakira.opencodeandroid.data.models.FindMatch
import io.github.pandaakira.opencodeandroid.data.models.HealthResponse
import io.github.pandaakira.opencodeandroid.data.models.MessageEntry
import io.github.pandaakira.opencodeandroid.data.models.MessagePartInput
import io.github.pandaakira.opencodeandroid.data.models.MessageRequest
import io.github.pandaakira.opencodeandroid.data.models.MessageResponse
import io.github.pandaakira.opencodeandroid.data.models.ModelRef
import io.github.pandaakira.opencodeandroid.data.models.ProvidersResponse
import io.github.pandaakira.opencodeandroid.data.models.Session
import io.github.pandaakira.opencodeandroid.data.models.UpdateSessionRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.prepareGet
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.ConnectException

class OpenCodeApi(
    private val baseUrl: String,
    private val user: String,
    private val pass: String,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
        explicitNulls = false
    }

    private val authHeader: String
        get() {
            val encoded = android.util.Base64.encodeToString(
                "$user:$pass".toByteArray(), android.util.Base64.NO_WRAP
            )
            return "Basic $encoded"
        }

    private val client = HttpClient(OkHttp) {
        expectSuccess = false
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 600_000
            // Sin esto, el read timeout del socket cae al default de OkHttp (~10s) y
            // expira mientras el LLM piensa sin enviar bytes ("socket_timeout=unknown").
            socketTimeoutMillis = 600_000
        }
        install(ContentNegotiation) {
            json(this@OpenCodeApi.json)
        }
        install(DefaultRequest) {
            header(HttpHeaders.Authorization, authHeader)
            accept(ContentType.Application.Json)
        }
        install(Logging) {
            level = LogLevel.NONE
        }
        engine {
            config {
                retryOnConnectionFailure(true)
            }
        }
    }

    private val sseClient = HttpClient(OkHttp) {
        expectSuccess = false
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = Long.MAX_VALUE
            // El stream SSE puede estar inactivo entre eventos; evita el read timeout default.
            socketTimeoutMillis = Long.MAX_VALUE
        }
        install(DefaultRequest) {
            header(HttpHeaders.Authorization, authHeader)
        }
        engine {
            config {
                retryOnConnectionFailure(true)
            }
        }
    }

    fun close() {
        client.close()
        sseClient.close()
    }

    suspend fun health(): Result<HealthResponse> = safeCall {
        client.get { url("$baseUrl/global/health") }.body()
    }

    suspend fun sessions(): Result<List<Session>> = safeCall {
        client.get { url("$baseUrl/session") }.body()
    }

    suspend fun getSession(id: String): Result<Session> = safeCall {
        client.get { url("$baseUrl/session/$id") }.body()
    }

    suspend fun createSession(title: String? = null): Result<Session> = safeCall {
        client.post("$baseUrl/session") {
            contentType(ContentType.Application.Json)
            setBody(CreateSessionRequest(title = title))
        }.body()
    }

    suspend fun deleteSession(id: String): Result<Boolean> = safeCall {
        client.delete("$baseUrl/session/$id").status.isSuccess()
    }

    suspend fun updateSession(id: String, title: String): Result<Session> = safeCall {
        client.patch("$baseUrl/session/$id") {
            contentType(ContentType.Application.Json)
            setBody(UpdateSessionRequest(title = title))
        }.body()
    }

    suspend fun messages(sessionId: String, limit: Int? = null): Result<List<MessageEntry>> = safeCall {
        client.get {
            url("$baseUrl/session/$sessionId/message")
            if (limit != null) url { parameters.append("limit", limit.toString()) }
        }.body()
    }

    suspend fun sendMessage(
        sessionId: String,
        text: String,
        attachments: List<AttachmentInput> = emptyList(),
        model: String? = null,
        agent: String? = null,
    ): Result<MessageResponse> = safeCall {
        val parts = buildList {
            if (text.isNotBlank()) add(MessagePartInput(type = "text", text = text))
            attachments.forEach { att ->
                add(
                    MessagePartInput(
                        type = "file",
                        mime = att.mime,
                        filename = att.filename,
                        url = att.dataUrl,
                    )
                )
            }
        }
        // selectedModel viene como "providerID/modelID"; el servidor lo quiere como objeto.
        val modelRef = model?.takeIf { it.isNotBlank() }?.let {
            val i = it.indexOf('/')
            if (i > 0) ModelRef(it.substring(0, i), it.substring(i + 1)) else null
        }
        client.post("$baseUrl/session/$sessionId/message") {
            contentType(ContentType.Application.Json)
            setBody(MessageRequest(parts = parts, model = modelRef, agent = agent))
        }.body()
    }

    /**
     * Descarga los bytes de un adjunto. Soporta data URLs (decodifica base64 localmente)
     * y rutas/URLs del servidor (GET autenticado).
     */
    suspend fun downloadBytes(url: String): Result<ByteArray> = safeCall {
        if (url.startsWith("data:")) {
            val comma = url.indexOf(',')
            val meta = url.substring(5, if (comma >= 0) comma else url.length)
            val data = if (comma >= 0) url.substring(comma + 1) else ""
            if (meta.contains(";base64")) {
                android.util.Base64.decode(data, android.util.Base64.DEFAULT)
            } else {
                java.net.URLDecoder.decode(data, "UTF-8").toByteArray()
            }
        } else {
            val full = when {
                url.startsWith("http") -> url
                url.startsWith("/") -> "$baseUrl$url"
                else -> "$baseUrl/$url"
            }
            client.get(full).body<ByteArray>()
        }
    }

    suspend fun listFiles(path: String = "/"): Result<List<FileNode>> = safeCall {
        client.get {
            url("$baseUrl/file")
            url { parameters.append("path", path) }
        }.body()
    }

    suspend fun readFile(path: String): Result<FileContentResponse> = safeCall {
        client.get {
            url("$baseUrl/file/content")
            url { parameters.append("path", path) }
        }.body()
    }

    suspend fun findFiles(query: String, type: String? = null, limit: Int = 50): Result<List<String>> = safeCall {
        client.get {
            url("$baseUrl/find/file")
            url { parameters.append("query", query) }
            if (type != null) url { parameters.append("type", type) }
            url { parameters.append("limit", limit.toString()) }
        }.body()
    }

    suspend fun searchInFiles(pattern: String): Result<List<FindMatch>> = safeCall {
        client.get {
            url("$baseUrl/find")
            url { parameters.append("pattern", pattern) }
        }.body()
    }

    suspend fun providers(): Result<ProvidersResponse> = safeCall {
        val response = client.get("$baseUrl/provider")
        val body = response.bodyAsText()
        Log.d("OpenCode", "Provider response: ${body.length} bytes, status=${response.status}")
        json.decodeFromString<ProvidersResponse>(body)
    }

    data class SseEvent(val event: String?, val data: String)

    fun events(): Flow<SseEvent> = flow {
        sseClient.prepareGet("$baseUrl/event") {
            accept(ContentType("text", "event-stream"))
        }.execute { response ->
            val channel = response.bodyAsChannel()
            var currentEvent: String? = null
            val dataBuf = StringBuilder()

            suspend fun emitIfReady() {
                if (dataBuf.isEmpty()) {
                    currentEvent = null
                    return
                }
                emit(SseEvent(currentEvent, dataBuf.toString()))
                currentEvent = null
                dataBuf.clear()
            }

            while (!channel.isClosedForRead) {
                val line = channel.readUTF8Line() ?: break
                when {
                    line.isEmpty() -> emitIfReady()
                    line.startsWith(":") -> { }
                    line.startsWith("event:") -> currentEvent = line.removePrefix("event:").trim()
                    line.startsWith("data:") -> {
                        if (dataBuf.isNotEmpty()) dataBuf.append('\n')
                        dataBuf.append(line.removePrefix("data:").trimStart())
                    }
                }
            }
            emitIfReady()
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> = withContext(Dispatchers.IO) {
        try {
            Result.success(block())
        } catch (e: ConnectException) {
            Result.failure(Exception("No se pudo conectar al servidor. Verifica la URL y que Tailscale este activo."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
