package io.github.pandaakira.opencodeandroid.ui.nav

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.pandaakira.opencodeandroid.OpenCodeApp
import io.github.pandaakira.opencodeandroid.data.OpenCodeApi
import io.github.pandaakira.opencodeandroid.data.SelectedTheme
import io.github.pandaakira.opencodeandroid.data.models.ProviderInfo
import io.github.pandaakira.opencodeandroid.ui.chat.ChatScreen
import io.github.pandaakira.opencodeandroid.ui.files.FilesScreen
import io.github.pandaakira.opencodeandroid.ui.sessions.SessionsScreen
import io.github.pandaakira.opencodeandroid.ui.settings.SettingsScreen
import io.github.pandaakira.opencodeandroid.ui.theme.BuiltInThemes
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors
import io.github.pandaakira.opencodeandroid.ui.theme.OpenCodeTheme
import io.github.pandaakira.opencodeandroid.ui.theme.OpenCodeThemeData
import io.github.pandaakira.opencodeandroid.ui.theme.ThemeDef
import io.github.pandaakira.opencodeandroid.ui.themes.ThemedBackground
import io.github.pandaakira.opencodeandroid.ui.themes.ThemesScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

object Dest {
    const val Sessions = "sessions"
    const val Chat = "chat/{sessionId}/{sessionTitle}"
    const val Files = "files"
    const val Themes = "themes"
    const val Settings = "settings"
}

data class Tab(val label: String, val route: String, val icon: @Composable () -> Unit)

@Composable
fun AppRoot(app: OpenCodeApp) {
    val navController = rememberNavController()
    val serverUrl by app.settings.serverUrl.collectAsState(initial = "")
    val username by app.settings.username.collectAsState(initial = "")
    val password by app.settings.password.collectAsState(initial = "")
    val selectedTheme by app.settings.selectedTheme.collectAsState(initial = SelectedTheme())

    val themeData: OpenCodeThemeData = remember(selectedTheme) {
        if (selectedTheme.isCustom) {
            try {
                val themeDef = Json.decodeFromString(ThemeDef.serializer(), selectedTheme.specJson)
                themeDef.toOpenCodeTheme()
            } catch (e: Exception) {
                BuiltInThemes.Cyberpunk.toOpenCodeTheme()
            }
        } else {
            BuiltInThemes.Cyberpunk.toOpenCodeTheme()
        }
    }

    OpenCodeTheme(theme = themeData) {
        AppContent(
            app = app,
            navController = navController,
            serverUrl = serverUrl,
            username = username,
            password = password,
            themeData = themeData,
        )
    }
}

@Composable
private fun AppContent(
    app: OpenCodeApp,
    navController: androidx.navigation.NavHostController,
    serverUrl: String,
    username: String,
    password: String,
    themeData: OpenCodeThemeData,
) {
    val colors = LocalOpenCodeColors.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var api by remember { mutableStateOf<OpenCodeApi?>(null) }
    var needsReconnect by remember { mutableStateOf(true) }
    var providers by remember { mutableStateOf<List<ProviderInfo>>(emptyList()) }
    var connectedProviders by remember { mutableStateOf<List<String>>(emptyList()) }
    val selectedModel by app.settings.selectedModel.collectAsState(initial = "")

    // Efecto 1: (re)crea el cliente cuando hay config disponible o se pide reconectar.
    // Solo crea el OpenCodeApi; NO carga providers aqui para no atar esa llamada de red
    // a estas keys volatiles (serverUrl/username/password emiten por separado desde
    // DataStore y cancelarian el GET en vuelo).
    LaunchedEffect(needsReconnect, serverUrl, password, username) {
        if (needsReconnect && serverUrl.isNotBlank() && password.isNotBlank()) {
            api?.close()
            api = OpenCodeApi(serverUrl, username.ifBlank { "opencode" }, password)
            needsReconnect = false
        }
    }

    // Efecto 2: carga providers cada vez que cambia la instancia `api`. Al estar keyado
    // solo en `api`, las reemisiones de DataStore no cancelan este GET.
    LaunchedEffect(api) {
        val current = api ?: return@LaunchedEffect
        Log.d("OpenCode", "Fetching providers from $serverUrl/provider")
        current.providers().fold(
            onSuccess = { response ->
                Log.d("OpenCode", "Providers success: ${response.all.size} providers, ${response.connected.size} connected")
                providers = response.all
                connectedProviders = response.connected
                Toast.makeText(context, "Modelos cargados: ${response.all.size}", Toast.LENGTH_SHORT).show()
            },
            onFailure = { e ->
                Log.e("OpenCode", "Providers failed: ${e.message}", e)
                Toast.makeText(context, "Error cargando modelos: ${e.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            api?.close()
        }
    }

    val onUnauthorized: () -> Unit = {
        needsReconnect = true
        navController.navigate(Dest.Settings) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
        }
    }

    val tabs = listOf(
        Tab("Sesiones", Dest.Sessions, { Icon(Icons.Default.Chat, contentDescription = null) }),
        Tab("Archivos", Dest.Files, { Icon(Icons.Default.FolderOpen, contentDescription = null) }),
        Tab("Temas", Dest.Themes, { Icon(Icons.Default.Palette, contentDescription = null) }),
        Tab("Ajustes", Dest.Settings, { Icon(Icons.Default.Settings, contentDescription = null) }),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route in tabs.map { it.route }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = colors.surface,
                    contentColor = colors.onSurface,
                ) {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = tab.icon,
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.cyan,
                                selectedTextColor = colors.cyan,
                                unselectedIconColor = colors.onSurfaceMuted,
                                unselectedTextColor = colors.onSurfaceMuted,
                                indicatorColor = colors.cyan.copy(alpha = 0.1f),
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            ThemedBackground(theme = themeData)

            NavHost(
                navController = navController,
                startDestination = Dest.Sessions,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(Dest.Sessions) {
                    SessionsScreen(
                        api = api,
                        onSessionClick = { id, title ->
                            val encodedTitle = android.util.Base64.encodeToString(
                                title.toByteArray(Charsets.UTF_8),
                                android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP
                            )
                            navController.navigate("chat/$id/$encodedTitle")
                        },
                        onUnauthorized = onUnauthorized,
                    )
                }
                composable(
                    route = Dest.Chat,
                    arguments = listOf(
                        navArgument("sessionId") { type = NavType.StringType },
                        navArgument("sessionTitle") { type = NavType.StringType },
                    ),
                ) { backStackEntry ->
                    val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
                    val encodedTitle = backStackEntry.arguments?.getString("sessionTitle") ?: ""
                    val sessionTitle = try {
                        String(
                            android.util.Base64.decode(encodedTitle, android.util.Base64.URL_SAFE),
                            Charsets.UTF_8
                        )
                    } catch (e: Exception) {
                        "Sesion"
                    }
                    if (api != null) {
                        ChatScreen(
                            api = api!!,
                            sessionId = sessionId,
                            sessionTitle = sessionTitle,
                            providers = providers,
                            connectedProviders = connectedProviders,
                            selectedModel = selectedModel,
                            onModelSelected = { model ->
                                scope.launch { app.settings.setSelectedModel(model) }
                            },
                            onBack = { navController.popBackStack() },
                            onUnauthorized = onUnauthorized,
                        )
                    }
                }
                composable(Dest.Files) {
                    FilesScreen(api = api, onUnauthorized = onUnauthorized)
                }
                composable(Dest.Themes) {
                    ThemesScreen(settings = app.settings)
                }
                composable(Dest.Settings) {
                    SettingsScreen(
                        settings = app.settings,
                        api = api,
                        onSaved = {
                            needsReconnect = true
                            navController.navigate(Dest.Sessions) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }
        }
    }
}
