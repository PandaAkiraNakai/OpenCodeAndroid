package io.github.pandaakira.opencodeandroid.ui.settings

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import io.github.pandaakira.opencodeandroid.data.OpenCodeApi
import io.github.pandaakira.opencodeandroid.data.Settings
import io.github.pandaakira.opencodeandroid.ui.components.SectionHeader
import io.github.pandaakira.opencodeandroid.ui.components.TerminalCard
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: Settings,
    api: OpenCodeApi?,
    onSaved: () -> Unit,
) {
    val colors = LocalOpenCodeColors.current
    val serverUrl by settings.serverUrl.collectAsState(initial = "")
    val username by settings.username.collectAsState(initial = "")
    val password by settings.password.collectAsState(initial = "")
    val scope = rememberCoroutineScope()

    var editUrl by remember { mutableStateOf(serverUrl) }
    var editUser by remember { mutableStateOf(username) }
    var editPass by remember { mutableStateOf(password) }
    var showPass by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var testOk by remember { mutableStateOf<Boolean?>(null) }
    var testMsg by remember { mutableStateOf("") }

    LaunchedEffect(serverUrl) { editUrl = serverUrl }
    LaunchedEffect(username) { editUser = username }
    LaunchedEffect(password) { editPass = password }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "// ajustes",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(8.dp))

            SectionHeader("Conexion al servidor")

            TerminalCard {
                Column {
                    Text(
                        "URL del servidor OpenCode",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    TextField(
                        value = editUrl,
                        onValueChange = { editUrl = it },
                        placeholder = { Text("http://100.x.x.x:4096") },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = colors.background,
                            unfocusedContainerColor = colors.background,
                            focusedTextColor = colors.onSurface,
                            unfocusedTextColor = colors.onSurface,
                            cursorColor = colors.cyan,
                            focusedIndicatorColor = colors.cyan,
                            unfocusedIndicatorColor = colors.onSurfaceMuted.copy(alpha = 0.3f),
                        ),
                        singleLine = true,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            TerminalCard {
                Column {
                    Text(
                        "Usuario",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    TextField(
                        value = editUser,
                        onValueChange = { editUser = it },
                        placeholder = { Text("opencode") },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = colors.background,
                            unfocusedContainerColor = colors.background,
                            focusedTextColor = colors.onSurface,
                            unfocusedTextColor = colors.onSurface,
                            cursorColor = colors.cyan,
                            focusedIndicatorColor = colors.cyan,
                            unfocusedIndicatorColor = colors.onSurfaceMuted.copy(alpha = 0.3f),
                        ),
                        singleLine = true,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            TerminalCard {
                Column {
                    Text(
                        "Contrasena",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    TextField(
                        value = editPass,
                        onValueChange = { editPass = it },
                        placeholder = { Text("********") },
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = colors.onSurfaceMuted,
                                )
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = colors.background,
                            unfocusedContainerColor = colors.background,
                            focusedTextColor = colors.onSurface,
                            unfocusedTextColor = colors.onSurface,
                            cursorColor = colors.cyan,
                            focusedIndicatorColor = colors.cyan,
                            unfocusedIndicatorColor = colors.onSurfaceMuted.copy(alpha = 0.3f),
                        ),
                        singleLine = true,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row {
                Button(
                    onClick = {
                        scope.launch {
                            testing = true
                            testOk = null
                            val testApi = OpenCodeApi(editUrl, editUser, editPass)
                            testApi.health().fold(
                                onSuccess = { h ->
                                    testOk = true
                                    testMsg = "Conectado. OpenCode v${h.version ?: "?"}"
                                },
                                onFailure = { e ->
                                    testOk = false
                                    testMsg = e.message ?: "Error de conexion"
                                },
                            )
                            testApi.close()
                            testing = false
                        }
                    },
                    enabled = editUrl.isNotBlank() && !testing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.cyan.copy(alpha = 0.15f),
                        contentColor = colors.cyan,
                    ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(if (testing) "Probando..." else "Probar conexion")
                }

                if (testOk != null) {
                    Spacer(Modifier.width(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (testOk == true) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (testOk == true) colors.green else colors.red,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            testMsg,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (testOk == true) colors.green else colors.red,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    scope.launch {
                        settings.setServerUrl(editUrl)
                        settings.setCredentials(editUser, editPass)
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.magenta,
                    contentColor = colors.onSurface,
                ),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text("Guardar configuracion")
            }

            Spacer(Modifier.height(24.dp))

            SectionHeader("Info")

            TerminalCard {
                Column {
                    Row {
                        Text("Modelo activo: ", color = colors.onSurfaceMuted, style = MaterialTheme.typography.labelSmall)
                        Text(if (api != null) "conectado" else "desconectado", color = if (api != null) colors.green else colors.red, style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Las operaciones con sudo se aprueban via Panda Control.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceMuted,
                    )
                }
            }
        }
    }
}
