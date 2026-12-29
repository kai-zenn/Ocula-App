package com.example.ocula_app.feature.student.calibration

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.core.gaze.calibration.CalibrationPoint
import com.example.ocula_app.core.gaze.calibration.CameraFault
import com.example.ocula_app.core.gaze.ui.gazeTarget
import com.example.ocula_app.ui.theme.Background
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.ErrorSoft
import com.example.ocula_app.ui.theme.Lexend
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.PrimarySoft
import com.example.ocula_app.ui.theme.Success
import com.example.ocula_app.ui.theme.SuccessSoft
import com.example.ocula_app.ui.theme.Surface
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary
import kotlin.math.roundToInt

/** Latar layar titik dan selesai (sesuai desain K2 dan K3). */
private val CalibrationDark = Color(0xFF645E5E)

/** Palet titik kalibrasi, mengikuti sample Eyedid. Indeks = colorIndex. */
private val CalibrationPalette = listOf(
    Color(0xFFEF5350), // 0 Merah
    Color(0xFFAB47BC), // 1 Ungu
    Color(0xFFFFA726), // 2 Oranye
    Color(0xFF42A5F5), // 3 Biru
    Color(0xFF66BB6A), // 4 Hijau
    Color(0xFFCA9A00), // 5 Cokelat
    Color(0xFFFFFD00), // 6 Kuning
)

/**
 * Tampilan layar kalibrasi untuk setiap state [GazeCalibrationUiState].
 * [onBackClick] keluar dari kalibrasi. [onRetryClick] memanggil reset (tombol "Coba lagi").
 */
@Composable
fun GazeCalibrationScreen(
    uiState: GazeCalibrationUiState,
    recalibrate: Boolean,
    onBackClick: () -> Unit,
    onStartClick: () -> Unit,
    onCancelClick: () -> Unit,
    onFinishClick: () -> Unit,
    onRetryClick: () -> Unit,
) {
    val title = if (recalibrate) "Kalibrasi ulang" else "Kalibrasi pandangan"
    when (uiState) {
        GazeCalibrationUiState.Unsupported -> CalibrationPage(title = title, onBackClick = onBackClick) {
            CenteredMessage("Kalibrasi tidak tersedia di mode ini.")
        }
        GazeCalibrationUiState.PreparingCamera -> CalibrationPage(title = title, onBackClick = onBackClick) {
            PreparingCameraContent()
        }
        GazeCalibrationUiState.Ready -> CalibrationPage(title = title, onBackClick = onBackClick) {
            ReadyContent(
                recalibrate = recalibrate,
                onStartClick = onStartClick,
                onSkipClick = onBackClick,
            )
        }
        GazeCalibrationUiState.WaitingFirstPoint -> DarkCalibrationPage {
            WaitingFirstPointContent()
        }
        is GazeCalibrationUiState.ShowingPoint -> DarkCalibrationPage {
            ShowingPointContent(
                point = uiState.point,
                progress = uiState.progress,
                onCancelClick = onCancelClick,
            )
        }
        is GazeCalibrationUiState.Finished -> FinishedContent(
            recalibrate = recalibrate,
            onFinishClick = onFinishClick,
        )
        is GazeCalibrationUiState.CameraFailed -> when (uiState.fault) {
            CameraFault.CAMERA_START -> CameraStartFailedPage(onBackClick = onBackClick)
            CameraFault.CAMERA_INTERRUPT -> CalibrationErrorPage(
                title = "Kamera terputus",
                message = "Kamera terputus di tengah kalibrasi. Pastikan kamera tidak dipakai aplikasi lain, lalu coba lagi.",
                onRetryClick = onRetryClick,
                onBackClick = onBackClick,
            )
            CameraFault.UNKNOWN -> CalibrationErrorPage(
                title = "Kalibrasi belum bisa dilanjutkan",
                message = "Terjadi kesalahan saat membaca kamera. Coba lagi.",
                onRetryClick = onRetryClick,
                onBackClick = onBackClick,
            )
        }
        GazeCalibrationUiState.Canceled -> CalibrationErrorPage(
            title = "Kalibrasi dibatalkan",
            message = "Kalibrasi belum selesai. Coba lagi untuk memulai dari awal.",
            onRetryClick = onRetryClick,
            onBackClick = onBackClick,
        )
        GazeCalibrationUiState.StartFailed -> CalibrationErrorPage(
            title = "Kalibrasi belum bisa dimulai",
            message = "Pastikan wajahmu terlihat jelas dan cahaya cukup, lalu coba lagi.",
            onRetryClick = onRetryClick,
            onBackClick = onBackClick,
        )
    }
}

/**
 * Layar izin kamera (P1). Varian [denied] dipakai setelah pengguna menolak izin (desain "Izin kamera ditolak").
 */
@Composable
fun CameraPermissionScreen(
    denied: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onSkipClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    CalibrationPage(title = "Izin kamera", onBackClick = onBackClick) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 32.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(PrimarySoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = null,
                        tint = PrimaryPressed,
                        modifier = Modifier.size(64.dp),
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Izinkan kamera",
                    fontFamily = Lexend,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (denied) {
                        "Izin kamera ditolak. Aktifkan izin kamera di pengaturan aplikasi, lalu kembali ke sini."
                    } else {
                        "Ocula memakai kamera depan untuk membaca arah pandanganmu. " +
                            "Kamera hanya aktif saat kamu sedang belajar."
                    },
                    fontFamily = Manrope,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                if (denied) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ErrorSoft)
                            .border(1.dp, Error, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = Error,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Ocula belum bisa membaca pandanganmu tanpa kamera.",
                            fontFamily = Manrope,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = TextPrimary,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (denied) {
                    CalibrationButton(
                        text = "Buka pengaturan",
                        onClick = onOpenSettings,
                    )
                } else {
                    CalibrationButton(
                        text = "Izinkan kamera",
                        onClick = onRequestPermission,
                    )
                }
                CalibrationTextButton(
                    text = "Nanti saja",
                    onClick = onSkipClick,
                )
            }
        }
    }
}

/**
 * Kerangka layar dengan bar atas 56dp (Primary Pressed) dan isi di bawahnya.
 */
@Composable
internal fun CalibrationPage(
    title: String,
    onBackClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        CalibrationTopBar(title = title, onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding(),
            content = content,
        )
    }
}

/**
 * Kerangka layar gelap (tanpa bar atas) untuk layar titik kalibrasi.
 */
@Composable
private fun DarkCalibrationPage(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CalibrationDark),
        content = content,
    )
}

@Composable
internal fun CalibrationTopBar(
    title: String,
    onBackClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryPressed)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 8.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .gazeTarget { onBackClick() },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                fontFamily = Lexend,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = 24.75.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ReadyContent(
    recalibrate: Boolean,
    onStartClick: () -> Unit,
    onSkipClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = "Kalibrasi pandangan",
                fontFamily = Lexend,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Kalibrasi membantu Ocula mengenali arah pandanganmu. Prosesnya singkat.",
                fontFamily = Manrope,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ReadyChecklistItem(text = "Duduk di tempat yang cukup terang")
                ReadyChecklistItem(text = "Pastikan wajahmu terlihat jelas di kamera")
                ReadyChecklistItem(text = "Tetap diam dan lihat titik yang muncul")
            }
        }

        Column(
            modifier = Modifier.padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CalibrationButton(
                text = "Mulai kalibrasi",
                onClick = onStartClick,
            )
            if (!recalibrate) {
                CalibrationTextButton(
                    text = "Nanti saja",
                    onClick = onSkipClick,
                )
            }
        }
    }
}

@Composable
private fun ReadyChecklistItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(PrimarySoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = PrimaryPressed,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontFamily = Manrope,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = TextPrimary,
        )
    }
}

@Composable
private fun PreparingCameraContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CalibrationSpinner(modifier = Modifier.size(40.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Menyiapkan kamera...",
            fontFamily = Manrope,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Layar "Lihat ke titik yang akan muncul" (K2 menunggu titik): teks saja, tanpa titik dan tanpa tombol.
 */
@Composable
private fun WaitingFirstPointContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Lihat ke titik yang akan muncul",
            fontFamily = Manrope,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 260.dp),
        )
    }
}

/**
 * Titik kalibrasi (K3): lingkaran luar 60dp dengan alpha 39%, lingkaran dalam 60dp yang mengecil
 * mengikuti progres (60 − 30 × progress). Posisi = koordinat SDK dikurangi posisi layar elemen.
 * Tombol "Batalkan" selalu tampil di bawah saat titik tampil.
 */
@Composable
private fun BoxScope.ShowingPointContent(
    point: CalibrationPoint,
    progress: Float,
    onCancelClick: () -> Unit,
) {
    val density = LocalDensity.current
    var originOnScreen by remember { mutableStateOf(Offset.Zero) }
    val color = CalibrationPalette[point.colorIndex.mod(CalibrationPalette.size)]
    val halfPx = with(density) { 30.dp.toPx() }
    val innerDiameter = 60.dp - 30.dp * progress

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                originOnScreen = coordinates.positionOnScreen()
            },
    ) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (point.x - originOnScreen.x - halfPx).roundToInt(),
                        y = (point.y - originOnScreen.y - halfPx).roundToInt(),
                    )
                }
                .size(60.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.39f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(innerDiameter)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }

    CalibrationCancelButton(
        onClick = onCancelClick,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = 32.dp),
    )
}

/**
 * Tombol pil "Batalkan" pada layar titik (48dp, putih transparan).
 */
@Composable
private fun CalibrationCancelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Button(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .gazeTarget { onClick() },
        shape = CircleShape,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = if (isPressed) 0.25f else 0.16f),
            contentColor = Color.White,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
        interactionSource = interactionSource,
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Batalkan",
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 21.sp,
        )
    }
}

/**
 * Layar kalibrasi selesai (K4). Mode ulang: "Kembali ke profil". Mode pertama: "Lanjut" ke beranda.
 */
@Composable
private fun FinishedContent(
    recalibrate: Boolean,
    onFinishClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(SuccessSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Success,
                    modifier = Modifier.size(64.dp),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Kalibrasi selesai",
                fontFamily = Lexend,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Pandanganmu sudah diperbarui.",
                fontFamily = Manrope,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = TextSecondary,
            )
        }

        Column(modifier = Modifier.padding(top = 24.dp)) {
            CalibrationButton(
                text = if (recalibrate) "Kembali ke profil" else "Lanjut",
                onClick = onFinishClick,
            )
        }
    }
}

/**
 * Layar kamera gagal dibuka (desain "Kamera tidak bisa dibuka"): ikon, pesan, dan tombol "Kembali".
 */
@Composable
private fun CameraStartFailedPage(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ErrorIconCircle(icon = Icons.Rounded.VideocamOff)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Kamera tidak bisa dibuka. Coba tutup aplikasi lain yang memakai kamera.",
                fontFamily = Manrope,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
        }

        Column(modifier = Modifier.padding(top = 24.dp)) {
            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .gazeTarget { onBackClick() },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, Outline),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Surface,
                    contentColor = TextPrimary,
                ),
            ) {
                Text(
                    text = "Kembali",
                    fontFamily = Manrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                )
            }
        }
    }
}

/**
 * Layar error dengan judul dan pesan (desain "Kamera terputus" dan "Kalibrasi belum bisa dimulai"):
 * ikon, judul rata kiri, pesan, lalu tombol "Coba lagi" dan "Kembali".
 */
@Composable
private fun CalibrationErrorPage(
    title: String,
    message: String,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            ErrorIconCircle(
                icon = Icons.Rounded.ErrorOutline,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = title,
                fontFamily = Lexend,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                fontFamily = Manrope,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = TextSecondary,
            )
        }

        Column(
            modifier = Modifier.padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CalibrationButton(
                text = "Coba lagi",
                onClick = onRetryClick,
            )
            CalibrationTextButton(
                text = "Kembali",
                onClick = onBackClick,
            )
        }
    }
}

/**
 * Lingkaran 120dp berwarna Error Soft dengan ikon merah 64dp, dipakai di layar error.
 */
@Composable
private fun ErrorIconCircle(
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(ErrorSoft),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Error,
            modifier = Modifier.size(64.dp),
        )
    }
}

@Composable
private fun CenteredMessage(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontFamily = Manrope,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Indikator putar: lingkaran tipis Primary Soft dengan busur Primary Pressed, berputar 1 detik per putaran.
 */
@Composable
private fun CalibrationSpinner(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "calibrationSpinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
        ),
        label = "calibrationSpinnerAngle",
    )

    Canvas(modifier = modifier.graphicsLayer { rotationZ = angle }) {
        val strokeWidth = 4.dp.toPx()
        val radius = size.minDimension * 18f / 40f
        val center = Offset(size.width / 2f, size.height / 2f)
        val topLeft = Offset(center.x - radius, center.y - radius)
        val arcSize = Size(radius * 2f, radius * 2f)

        drawCircle(
            color = PrimarySoft,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth),
        )
        drawArc(
            color = PrimaryPressed,
            startAngle = -90f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

internal enum class CalibrationButtonStyle { Filled, Outlined }

/**
 * Tombol utama kalibrasi (16sp, tinggi minimum 56dp, sudut 16dp).
 */
@Composable
internal fun CalibrationButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    style: CalibrationButtonStyle = CalibrationButtonStyle.Filled,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val containerColor = when (style) {
        CalibrationButtonStyle.Filled -> if (isPressed) Primary else PrimaryPressed
        CalibrationButtonStyle.Outlined -> if (isPressed) PrimarySoft else Surface
    }
    val contentColor = when (style) {
        CalibrationButtonStyle.Filled -> Color.White
        CalibrationButtonStyle.Outlined -> PrimaryPressed
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .gazeTarget { onClick() },
        shape = RoundedCornerShape(16.dp),
        border = if (style == CalibrationButtonStyle.Outlined) {
            BorderStroke(1.5.dp, PrimaryPressed)
        } else {
            null
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        interactionSource = interactionSource,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontFamily = Manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            )
        }
    }
}

/**
 * Tombol teks sekunder (mis. "Nanti saja").
 */
@Composable
internal fun CalibrationTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .gazeTarget { onClick() },
    ) {
        Text(
            text = text,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = TextSecondary,
        )
    }
}
