package io.github.pandaakira.opencodeandroid.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Base64
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File

/** Adjunto listo para enviar: data URL base64 + metadatos. */
data class AttachmentInput(
    val mime: String,
    val filename: String,
    val dataUrl: String,
)

object Attachments {
    // Reduce fotos grandes antes de codificarlas para no inflar el payload base64.
    private const val MAX_IMAGE_DIM = 1600

    /** Lee un content:// uri y lo convierte a un AttachmentInput (data URL). Pesado: usar en IO. */
    fun fromUri(context: Context, uri: Uri): AttachmentInput? {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val name = queryName(context, uri) ?: "archivo"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val (finalBytes, finalMime, finalName) =
            if (mime.startsWith("image/")) downscaleImage(bytes, mime, name)
            else Triple(bytes, mime, name)
        val b64 = Base64.encodeToString(finalBytes, Base64.NO_WRAP)
        return AttachmentInput(finalMime, finalName, "data:$finalMime;base64,$b64")
    }

    fun fromFile(file: File, mime: String, name: String): AttachmentInput {
        val b64 = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        return AttachmentInput(mime, name, "data:$mime;base64,$b64")
    }

    private fun queryName(context: Context, uri: Uri): String? {
        context.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && c.moveToFirst()) return c.getString(idx)
        }
        return uri.lastPathSegment
    }

    private fun downscaleImage(bytes: ByteArray, mime: String, name: String): Triple<ByteArray, String, String> {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            if (maxDim <= MAX_IMAGE_DIM || maxDim <= 0) return Triple(bytes, mime, name)
            var sample = 1
            while (maxDim / sample > MAX_IMAGE_DIM) sample *= 2
            val decoded = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample },
            ) ?: return Triple(bytes, mime, name)
            val out = ByteArrayOutputStream()
            decoded.compress(Bitmap.CompressFormat.JPEG, 85, out)
            decoded.recycle()
            val newName = if (name.contains('.')) name.substringBeforeLast('.') + ".jpg" else "$name.jpg"
            Triple(out.toByteArray(), "image/jpeg", newName)
        } catch (e: Exception) {
            Triple(bytes, mime, name)
        }
    }

    /** Guarda bytes en la carpeta Descargas. Devuelve true si lo logro. */
    fun saveToDownloads(context: Context, filename: String, mime: String, bytes: ByteArray): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, filename)
                    put(MediaStore.Downloads.MIME_TYPE, mime)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return false
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                @Suppress("DEPRECATION")
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists()) dir.mkdirs()
                File(dir, filename).writeBytes(bytes)
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    /** Escribe los bytes a un archivo temporal y abre el selector de compartir. */
    fun shareBytes(context: Context, filename: String, mime: String, bytes: ByteArray) {
        try {
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, filename.ifBlank { "archivo" })
            file.writeBytes(bytes)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(intent, "Compartir").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
        } catch (e: Exception) {
            // ignorar
        }
    }
}

/** Grabador simple de notas de voz a un .m4a en cache. */
class AudioRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun start(): Boolean {
        return try {
            val file = File(context.cacheDir, "rec_${System.nanoTime()}.m4a")
            outputFile = file
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
            r.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = r
            true
        } catch (e: Exception) {
            releaseQuietly()
            false
        }
    }

    fun stop(): AttachmentInput? {
        return try {
            recorder?.apply {
                stop()
                release()
            }
            recorder = null
            val f = outputFile ?: return null
            val att = Attachments.fromFile(f, "audio/mp4", f.name)
            f.delete()
            att
        } catch (e: Exception) {
            releaseQuietly()
            null
        }
    }

    fun cancel() {
        releaseQuietly()
        outputFile?.delete()
        outputFile = null
    }

    private fun releaseQuietly() {
        try {
            recorder?.release()
        } catch (e: Exception) {
            // ignorar
        }
        recorder = null
    }
}
