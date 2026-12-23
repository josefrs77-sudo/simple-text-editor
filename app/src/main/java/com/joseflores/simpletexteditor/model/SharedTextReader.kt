package com.joseflores.simpletexteditor.model

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Lee el texto que otra app comparte con Simple Text Editor: el texto que
 * manda "Compartir", o el archivo .txt que se abre desde el administrador de
 * archivos. En los dos casos se respeta la codificación del archivo.
 */
object SharedTextReader {

    fun read(context: Context, intent: Intent?): String? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_SEND -> {
                val shared = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                if (shared != null) shared else streamOf(intent)?.let { readUri(context, it) }
            }

            Intent.ACTION_VIEW -> intent.data?.let { readUri(context, it) }

            else -> null
        }
    }

    private fun streamOf(intent: Intent): Uri? = runCatching {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
    }.getOrNull()

    private fun readUri(context: Context, uri: Uri): String? = runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return null
        val read = DocumentReader.read(bytes)
        if (read is DocumentRead.Text) read.value else null
    }.getOrNull()
}
