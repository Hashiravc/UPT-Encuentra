package com.example.uptencuentra.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

internal fun abrirAjustesAplicacion(context: Context) {
    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")))
}

@Composable
fun BotonCamaraReporte(enabled: Boolean, onCaptured: (Uri) -> Unit) {
    val context = LocalContext.current
    var abrir by rememberSaveable { mutableStateOf(false) }
    var denegado by rememberSaveable { mutableStateOf(false) }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        denegado = !concedido
        abrir = concedido
    }
    OutlinedButton(enabled = enabled, onClick = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            denegado = false; abrir = true
        } else permiso.launch(Manifest.permission.CAMERA)
    }, modifier = Modifier.fillMaxWidth()) { Text("Tomar foto con la cámara") }
    if (denegado) {
        Text("No se permitió usar la cámara. Puedes habilitarla en Ajustes o elegir una foto de la galería.",
            style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { abrirAjustesAplicacion(context) }) { Text("Abrir ajustes de permisos") }
    }
    if (abrir) CamaraReporte(onDismiss = { abrir = false }, onCaptured = {
        abrir = false; onCaptured(it)
    })
}

@Composable
private fun CamaraReporte(onDismiss: () -> Unit, onCaptured: (Uri) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE } }
    val captura = remember { ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build() }
    var lista by remember { mutableStateOf(false) }
    var capturando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val onFoto by rememberUpdatedState(onCaptured)
    DisposableEffect(lifecycle) {
        var cerrada = false
        var provider: ProcessCameraProvider? = null
        var preview: Preview? = null
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            if (!cerrada) try {
                val camara = future.get()
                provider = camara
                val selector = when {
                    camara.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    camara.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> kotlin.error("No hay cámara disponible")
                }
                val vista = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                preview = vista
                camara.bindToLifecycle(lifecycle, selector, vista, captura)
                lista = true
            } catch (_: Exception) { error = "No se pudo abrir la cámara. Puedes usar la galería." }
        }, ContextCompat.getMainExecutor(context))
        onDispose { cerrada = true; preview?.let { provider?.unbind(it, captura) } }
    }
    Dialog(onDismissRequest = { if (!capturando) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Foto del objeto encontrado", style = MaterialTheme.typography.titleLarge)
                Text("Evita incluir personas o documentos legibles.", style = MaterialTheme.typography.bodySmall)
                AndroidView(factory = { previewView }, modifier = Modifier.fillMaxWidth().weight(1f))
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(enabled = lista && !capturando, modifier = Modifier.fillMaxWidth(), onClick = {
                    capturando = true; error = null
                    captura.targetRotation = previewView.display?.rotation ?: android.view.Surface.ROTATION_0
                    val archivo = File.createTempFile("captura-", ".jpg", context.cacheDir)
                    captura.takePicture(ImageCapture.OutputFileOptions.Builder(archivo).build(),
                        ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(resultado: ImageCapture.OutputFileResults) {
                                capturando = false
                                if (archivo.length() > 0) onFoto(Uri.fromFile(archivo))
                                else { archivo.delete(); error = "La foto quedó vacía. Intenta nuevamente." }
                            }
                            override fun onError(exception: ImageCaptureException) {
                                archivo.delete(); capturando = false; error = "No se pudo tomar la foto. Intenta nuevamente."
                            }
                        })
                }) { Text(if (capturando) "Tomando foto…" else "Capturar foto") }
                OutlinedButton(onClick = onDismiss, enabled = !capturando, modifier = Modifier.fillMaxWidth()) { Text("Volver al reporte") }
            }
        }
    }
}
