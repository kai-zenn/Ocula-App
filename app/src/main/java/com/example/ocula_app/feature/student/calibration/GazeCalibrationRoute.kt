package com.example.ocula_app.feature.student.calibration

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.gaze.source.GazeConfig
import com.example.ocula_app.core.gaze.source.GazeSourceType

/**
 * Titik masuk layar kalibrasi. Meminta izin kamera (P1) lebih dulu bila belum diberikan,
 * lalu menampilkan state dari [GazeCalibrationViewModel].
 *
 * - [onExit]: keluar dari kalibrasi (kembali, "Nanti saja", atau selesai mode ulang).
 * - [onNavigateHome]: selesai kalibrasi pertama kali, lanjut ke beranda.
 */
@Composable
fun GazeCalibrationRoute(
    viewModel: GazeCalibrationViewModel,
    recalibrate: Boolean,
    onExit: () -> Unit,
    onNavigateHome: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val needsCamera = GazeConfig.sourceType == GazeSourceType.EYEDID

    var cameraGranted by remember {
        mutableStateOf(
            !needsCamera ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var cameraDenied by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        cameraGranted = granted
        cameraDenied = !granted
    }

    // Setelah pengguna kembali dari pengaturan aplikasi, cek ulang izin kamera.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && needsCamera) {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                if (granted) {
                    cameraGranted = true
                    cameraDenied = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Keluar dari kalibrasi pertama kali dihitung sebagai "Nanti saja" (gerbang beranda tidak diulang
    // di sesi ini). Mode ulang langsung keluar tanpa mengubah gerbang.
    val exitCalibration: () -> Unit = {
        if (!recalibrate) viewModel.onSkipClicked()
        onExit()
    }

    // Tombol back sistem ikut keluar, karena layar titik dan selesai tidak punya tombol kembali.
    BackHandler(onBack = exitCalibration)

    val uiState by viewModel.state.collectAsStateWithLifecycle()

    if (!cameraGranted) {
        CameraPermissionScreen(
            denied = cameraDenied,
            onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onOpenSettings = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null),
                    ),
                )
            },
            onSkipClick = {
                viewModel.onSkipClicked()
                onExit()
            },
            onBackClick = exitCalibration,
        )
    } else {
        GazeCalibrationScreen(
            uiState = uiState,
            recalibrate = recalibrate,
            onBackClick = exitCalibration,
            onStartClick = viewModel::onStartClicked,
            onCancelClick = viewModel::onCancelClicked,
            onFinishClick = {
                if (recalibrate) onExit() else onNavigateHome()
            },
            onRetryClick = viewModel::onRetryClicked,
        )
    }
}
