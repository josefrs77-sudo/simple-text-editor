package com.joseflores.simpletexteditor

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.joseflores.simpletexteditor.model.SharedTextReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Lo que llega compartido desde otra app tiene que entrar a la app. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SharedTextReaderTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun leeElTextoQueComparteOtraApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Hola desde otra app")
        }
        assertEquals("Hola desde otra app", SharedTextReader.read(context, intent))
    }

    @Test
    fun abreUnArchivoDeTextoConAcentos() {
        val archivo = File.createTempFile("compartido", ".txt")
        archivo.writeBytes("Años después, él dijo: ñ".toByteArray(Charsets.ISO_8859_1))
        val intent = Intent(Intent.ACTION_VIEW).apply { data = Uri.fromFile(archivo) }
        assertEquals("Años después, él dijo: ñ", SharedTextReader.read(context, intent))
    }

    @Test
    fun unArchivoEnUtf8TambienSeLee() {
        val archivo = File.createTempFile("compartido", ".txt")
        archivo.writeBytes("Años después".toByteArray(Charsets.UTF_8))
        val intent = Intent(Intent.ACTION_VIEW).apply { data = Uri.fromFile(archivo) }
        assertEquals("Años después", SharedTextReader.read(context, intent))
    }

    @Test
    fun sinIntentoNoHayTexto() {
        assertNull(SharedTextReader.read(context, null))
    }
}
