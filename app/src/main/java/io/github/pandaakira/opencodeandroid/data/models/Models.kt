package io.github.pandaakira.opencodeandroid.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class Session(
    val id: String = "",
    val title: String? = null,
    @SerialName("parentID")
    val parentId: String? = null,
)

@Serializable
data class CreateSessionRequest(
    val title: String? = null,
    @SerialName("parentID")
    val parentId: String? = null,
)

@Serializable
data class UpdateSessionRequest(
    val title: String,
)

@Serializable
data class MessageEntry(
    val info: MessageInfo = MessageInfo(),
    val parts: List<Part> = emptyList(),
)

@Serializable
data class MessageInfo(
    val id: String = "",
    val role: String = "",
    val status: String? = null,
)

@Serializable
data class Part(
    val type: String = "",
    val text: String? = null,
    val tool: String? = null,
    @SerialName("toolID")
    val toolId: String? = null,
    val input: JsonObject? = null,
    val result: String? = null,
    val title: String? = null,
    val file: String? = null,
    // Campos de las partes type:"file" (adjuntos que el servidor devuelve).
    val mime: String? = null,
    val filename: String? = null,
    val url: String? = null,
    val error: String? = null,
)

// Parte de entrada unificada: sirve para texto ({type,text}) y archivos
// ({type:"file",mime,filename,url}). Con explicitNulls=false los nulos se omiten,
// asi cada parte sale con exactamente los campos que el servidor espera.
@Serializable
data class MessagePartInput(
    val type: String,
    val text: String? = null,
    val mime: String? = null,
    val filename: String? = null,
    val url: String? = null,
)

// El servidor espera el modelo como objeto {providerID, modelID}, no como string.
@Serializable
data class ModelRef(
    val providerID: String,
    val modelID: String,
)

@Serializable
data class MessageRequest(
    val parts: List<MessagePartInput>,
    val model: ModelRef? = null,
    val agent: String? = null,
    @SerialName("noReply")
    val noReply: Boolean? = null,
    val system: String? = null,
)

@Serializable
data class MessageResponse(
    val info: MessageInfo = MessageInfo(),
    val parts: List<Part> = emptyList(),
)

@Serializable
data class SessionStatus(
    val status: String = "",
)

@Serializable
data class SessionsStatus(
    val statuses: Map<String, SessionStatus> = emptyMap(),
)

@Serializable
data class FileNode(
    val name: String = "",
    val type: String = "",
    val size: Long? = null,
    val children: List<FileNode>? = null,
)

@Serializable
data class FileContentResponse(
    val type: String = "raw",
    val content: String = "",
)

@Serializable
data class HealthResponse(
    val healthy: Boolean = false,
    val version: String? = null,
)

@Serializable
data class FindMatch(
    val path: String = "",
    val lines: String = "",
    @SerialName("line_number")
    val lineNumber: Int = 0,
    @SerialName("absolute_offset")
    val absoluteOffset: Int = 0,
)

@Serializable
data class ProviderInfo(
    val id: String = "",
    val name: String = "",
    // El servidor devuelve "models" como un objeto { "modelId": { ... } }, no como lista.
    val models: Map<String, ModelInfo> = emptyMap(),
)

@Serializable
data class ModelInfo(
    val id: String = "",
    val name: String? = null,
)

@Serializable
data class ProvidersResponse(
    val all: List<ProviderInfo> = emptyList(),
    val connected: List<String> = emptyList(),
)
