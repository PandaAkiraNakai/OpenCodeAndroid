# OpenCode Android

> Cliente Android para hablar con un servidor de **[OpenCode](https://opencode.ai)**
> desde el celular: chatea con tu agente de IA de código, elige modelo, navega
> el workspace y manda/recibe adjuntos — todo por **HTTP** sobre tu propia red
> (LAN o [Tailscale](https://tailscale.com/)). Sin nube de terceros, sin
> telemetría. UI en Kotlin + Jetpack Compose con tema cyberpunk.

```
┌──────────────────┐     HTTP REST + SSE  (Basic Auth)     ┌───────────────────┐
│      Android      │ ◄───────────────────────────────────►│  OpenCode server  │
│  OpenCode client  │       sesiones · prompt · archivos    │  (opencode serve) │
│   (Kotlin / CMP)  │            eventos en vivo            │                   │
└──────────────────┘                                       └───────────────────┘
```

## ¿Qué es esto?

Una app Android que se conecta a la API de un servidor de OpenCode (`opencode
serve`) y te da un cliente completo en el teléfono: sesiones, chat con
streaming, selector de modelos, explorador de archivos del workspace y
adjuntos. La URL del servidor y las credenciales se configuran en **Ajustes** —
no hay nada cableado en el código, así que apunta a cualquier instancia tuya.

## Qué puedes hacer

| Módulo | Para qué sirve |
|---|---|
| **Chat** | Conversación con el agente, respuestas en **streaming** vía SSE y render de Markdown. Las llamadas largas no cortan por timeout de socket. |
| **Modelos** | Selector que lista todos los *providers* y modelos disponibles del servidor; recuerda tu elección. El modelo se envía como `{providerID, modelID}`. |
| **Archivos** | Explorador del workspace remoto: navegar, ver contenido y buscar archivos. |
| **Adjuntos** | Manda **imágenes** (con reescalado automático para no inflar el payload), **archivos** y notas. Los archivos van inline como `data:` URL base64 dentro del mensaje. Lo que el servidor te devuelve se muestra inline (imágenes) o como tarjeta con **guardar en Descargas** / **compartir**. |
| **Dictado por voz** | Botón de micrófono que usa el reconocimiento de voz **del propio dispositivo** (Speech-to-Text del sistema) para transcribir y poner el texto en el mensaje. El audio nunca sale del teléfono ni gasta tokens del modelo. |
| **Temas** | Tema cyberpunk por defecto, con soporte para temas personalizados. |

## Cómo conectarlo

1. Levanta tu servidor OpenCode con `opencode serve` (protegido con Basic Auth).
2. En la app, ve a **Ajustes** y completa:
   - **URL del servidor** — p. ej. `http://mi-host:4096`
   - **Usuario** — por defecto `opencode`
   - **Contraseña** — la de tu Basic Auth
3. Guarda y vuelve a Sesiones. La app cargará los modelos y tus sesiones.

> Recomendado: exponer el servidor solo dentro de tu tailnet/LAN, nunca a
> internet abierto.

## Compilar

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Requiere Android SDK (compileSdk 35, minSdk 26) y JDK 17+.

## Stack

- **Kotlin** + **Jetpack Compose** (Material 3)
- **Ktor 3** sobre el engine **OkHttp** + `kotlinx.serialization`
- **SSE** para el stream de eventos del servidor
- **DataStore** para la configuración local
- **Navigation Compose**

## Privacidad

- La URL y las credenciales se guardan **localmente** (DataStore); no hay
  servidores intermedios ni telemetría.
- El dictado por voz se procesa **en el dispositivo**: solo el texto resultante
  se envía como mensaje.

---

`// agent-deck · phone-rig · voice-to-text`
