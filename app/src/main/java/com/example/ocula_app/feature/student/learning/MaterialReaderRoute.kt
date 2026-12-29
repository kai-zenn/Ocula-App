package com.example.ocula_app.feature.student.learning

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.gaze.ui.gazeTarget
import com.example.ocula_app.data.remote.content.formatAttachmentError
import com.example.ocula_app.data.remote.content.openAttachmentFile
import com.example.ocula_app.domain.repository.MaterialAttachmentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

private data class OpenPdf(
    val fileName: String,
    val file: File,
    val descriptor: ParcelFileDescriptor,
    val renderer: PdfRenderer,
) {
    fun close() {
        runCatching { renderer.close() }
        runCatching { descriptor.close() }
    }
}

private fun hasPdfHeader(file: File): Boolean {
    if (!file.isFile || file.length() < 5L) return false
    return runCatching {
        file.inputStream().use { input ->
            val header = ByteArray(5)
            input.read(header) == header.size && header.contentEquals("%PDF-".toByteArray())
        }
    }.getOrDefault(false)
}

private sealed interface MaterialReaderState {
    data object Loading : MaterialReaderState
    data class Ready(val pdf: OpenPdf) : MaterialReaderState
    data class Failed(val message: String) : MaterialReaderState
}

@Composable
fun MaterialReaderRoute(
    materialId: String,
    enrollmentId: String,
    attachmentId: String,
    repository: MaterialAttachmentRepository,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    var retryToken by remember(attachmentId) { mutableIntStateOf(0) }
    var state by remember(attachmentId) { mutableStateOf<MaterialReaderState>(MaterialReaderState.Loading) }

    LaunchedEffect(materialId, attachmentId, retryToken) {
        state = MaterialReaderState.Loading
        var opened: OpenPdf? = null
        var fileBeingOpened: File? = null
        try {
            val attachmentsResult = repository.getStudentAttachments(materialId)
            val attachments = when (attachmentsResult) {
                is AppResult.Success -> attachmentsResult.value
                is AppResult.Failure -> {
                    state = MaterialReaderState.Failed(formatAttachmentError(attachmentsResult.error))
                    return@LaunchedEffect
                }
            }
            val attachment = attachments.firstOrNull { it.id == attachmentId }
            if (attachment == null) {
                state = MaterialReaderState.Failed("Lampiran tidak ditemukan atau tidak lagi tersedia.")
                return@LaunchedEffect
            }

            val targetFile = File(context.cacheDir, "material-previews/$attachmentId.pdf")
            fileBeingOpened = targetFile
            if (!targetFile.exists() || !hasPdfHeader(targetFile)) {
                val partialFile = File(targetFile.parentFile, "$attachmentId.download")
                partialFile.delete()
                when (val download = repository.downloadStudentAttachment(attachmentId, partialFile)) {
                    is AppResult.Success -> {
                        targetFile.delete()
                        if (!partialFile.renameTo(targetFile)) {
                            partialFile.copyTo(targetFile, overwrite = true)
                            partialFile.delete()
                        }
                    }
                    is AppResult.Failure -> {
                        partialFile.delete()
                        state = MaterialReaderState.Failed(formatAttachmentError(download.error))
                        return@LaunchedEffect
                    }
                }
            }
            if (!targetFile.exists() || targetFile.length() == 0L) {
                state = MaterialReaderState.Failed("File PDF kosong atau gagal disimpan.")
                return@LaunchedEffect
            }
            if (!hasPdfHeader(targetFile)) {
                targetFile.delete()
                state = MaterialReaderState.Failed(
                    "Pratinjau PDF belum tersedia untuk lampiran ini. Buka file melalui tombol file asli.",
                )
                return@LaunchedEffect
            }

            val document = withContext(Dispatchers.IO) {
                val descriptor = ParcelFileDescriptor.open(
                    targetFile,
                    ParcelFileDescriptor.MODE_READ_ONLY,
                )
                try {
                    OpenPdf(
                        fileName = attachment.fileName,
                        file = targetFile,
                        descriptor = descriptor,
                        renderer = PdfRenderer(descriptor),
                    )
                } catch (error: Throwable) {
                    descriptor.close()
                    throw error
                }
            }
            opened = document
            state = MaterialReaderState.Ready(document)
            opened = null // State now owns the renderer and descriptor.
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            fileBeingOpened?.delete()
            state = MaterialReaderState.Failed(
                error.message?.takeIf { it.isNotBlank() }
                    ?: "PDF tidak dapat dibuka. Coba unduh kembali lampiran ini.",
            )
        } finally {
            opened?.close()
        }
    }

    when (val current = state) {
        MaterialReaderState.Loading -> ReaderStatusScreen(
            title = "Membuka lampiran",
            onBack = onNavigateBack,
            message = "Mengunduh dan menyiapkan halaman PDF...",
            loading = true,
        )

        is MaterialReaderState.Failed -> ReaderStatusScreen(
            title = "Lampiran tidak dapat dibuka",
            onBack = onNavigateBack,
            message = current.message,
            onRetry = { retryToken += 1 },
        )

        is MaterialReaderState.Ready -> PdfReaderContent(
            pdf = current.pdf,
            onBack = onNavigateBack,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderStatusScreen(
    title: String,
    onBack: () -> Unit,
    message: String,
    loading: Boolean = false,
    onRetry: (() -> Unit)? = null,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.gazeTarget { onBack() },
                    ) {
                        Text("Kembali")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (loading) {
                CircularProgressIndicator()
            }
            Text(message, modifier = Modifier.padding(top = 16.dp))
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.padding(top = 16.dp).gazeTarget { onRetry() },
                ) {
                    Text("Coba lagi")
                }
            }
        }
    }
}

@Composable
private fun PdfReaderContent(
    pdf: OpenPdf,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var currentPage by remember(pdf) { mutableIntStateOf(1) }
    var renderedBitmap by remember(pdf) { mutableStateOf<Bitmap?>(null) }
    val latestBitmap by rememberUpdatedState(renderedBitmap)

    LaunchedEffect(pdf, currentPage) {
        val newBitmap = withContext(Dispatchers.IO) {
            val page = pdf.renderer.openPage(currentPage - 1)
            try {
                val scale = minOf(2f, 2400f / max(page.width, page.height).toFloat())
                val width = (page.width * scale).roundToInt().coerceAtLeast(1)
                val height = (page.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                }
            } finally {
                page.close()
            }
        }
        val previous = renderedBitmap
        renderedBitmap = newBitmap
        previous?.recycle()
    }

    DisposableEffect(pdf) {
        onDispose {
            latestBitmap?.let { bitmap -> if (!bitmap.isRecycled) bitmap.recycle() }
            pdf.close()
        }
    }

    MateriReaderScreen(
        fileName = pdf.fileName,
        currentPage = currentPage,
        totalPages = pdf.renderer.pageCount,
        onBack = onBack,
        onOpenOriginal = { openAttachmentFile(context, pdf.file, "application/pdf") },
        onPreviousPage = { if (currentPage > 1) currentPage -= 1 },
        onNextPage = { if (currentPage < pdf.renderer.pageCount) currentPage += 1 },
    ) {
        val bitmap = renderedBitmap
        if (bitmap == null) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Halaman $currentPage dari dokumen ${pdf.fileName}",
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentScale = ContentScale.Fit,
            )
        }
    }
}
