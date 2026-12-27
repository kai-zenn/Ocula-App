package com.example.ocula_app.core.gaze.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ocula_app.core.gaze.source.GazeConfig
import com.example.ocula_app.core.gaze.source.GazeSource
import com.example.ocula_app.core.gaze.source.GazeSourceType

/**
 * Menyalakan sumber gaze selama layar aktif (ON_START) dan mematikannya saat
 * layar tidak aktif atau aplikasi masuk background (ON_STOP / onDispose).
 * Untuk sumber kamera, izin kamera diminta dulu lewat [GazeInputHost].
 */
@Composable
fun GazeInputHost(
    source: GazeSource,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (GazeConfig.sourceType == GazeSourceType.MOCK) {
        GazeLifecycle(source)
        content()
        return
    }

    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var denied by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        granted = isGranted
        denied = !isGranted
    }

    if (granted) {
        GazeLifecycle(source)
        content()
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Ocula membutuhkan kamera depan untuk membaca arah pandangan. Gambar tidak disimpan.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Button(
                onClick = { launcher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Text("Izinkan kamera")
            }
            if (denied) {
                Text(
                    text = "Izin kamera ditolak. Aktifkan izin kamera di pengaturan aplikasi lalu buka layar ini lagi.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun GazeLifecycle(source: GazeSource) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, source) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> source.start()
                Lifecycle.Event.ON_STOP -> source.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            source.start()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            source.stop()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GazeInputHostPreview() {
    // Preview memakai mock sehingga tidak meminta izin kamera.
    MaterialTheme {
        GazeInputHost(source = com.example.ocula_app.core.gaze.source.MockGazeSource()) {
            Text("Konten layar")
        }
    }
}
