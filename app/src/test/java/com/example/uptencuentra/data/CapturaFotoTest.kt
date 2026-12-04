package com.example.uptencuentra.data

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.example.uptencuentra.data.photos.AlmacenFotos
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CapturaFotoTest {
    @Test fun importaCapturaCorrigeOrientacionYEliminaTemporalYMetadatos() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val original = File.createTempFile("captura-", ".jpg", context.cacheDir)
        val bitmap = Bitmap.createBitmap(40, 20, Bitmap.Config.ARGB_8888)
        original.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        bitmap.recycle()
        ExifInterface(original).apply {
            setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
            setAttribute(ExifInterface.TAG_ARTIST, "dato privado de prueba")
            saveAttributes()
        }
        val almacen = AlmacenFotos(context)
        val ruta = almacen.importar(Uri.fromFile(original))
        try {
            assertFalse(original.exists())
            assertTrue(almacen.existe(ruta))
            val imagen = BitmapFactory.decodeFile(ruta)
            assertEquals(20, imagen.width)
            assertEquals(40, imagen.height)
            imagen.recycle()
            assertNull(ExifInterface(ruta).getAttribute(ExifInterface.TAG_ARTIST))
        } finally { File(ruta).delete() }
    }
    @Test fun noImportaNiBorraArchivosFueraDeLaCarpetaDeCapturas() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val archivo = File(context.filesDir, "original-privado.jpg").apply { writeText("no es foto") }
        try {
            try { AlmacenFotos(context).importar(Uri.fromFile(archivo)); fail("Debia rechazar la ruta") }
            catch (_: IllegalArgumentException) { assertTrue(archivo.exists()) }
        } finally { archivo.delete() }
    }
}
