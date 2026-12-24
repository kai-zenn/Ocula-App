package com.example.ocula_app.data.remote.content

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.ocula_app.core.common.AppError
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody

data class UploadFileInfo(
    val part: MultipartBody.Part,
    val tempFile: File,
)

fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }
}

fun getMimeTypeForAttachment(fileType: String, fileName: String): String {
    val ext = fileType.lowercase(Locale.US).ifBlank {
        fileName.substringAfterLast('.', "").lowercase(Locale.US)
    }
    return when (ext) {
        "pdf" -> "application/pdf"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        else -> "application/octet-stream"
    }
}

fun formatAttachmentError(error: AppError): String {
    return when (error) {
        AppError.Network -> "Gagal terhubung ke jaringan. Periksa koneksi internet Anda."
        AppError.Timeout -> "Koneksi waktu habis. Silakan coba lagi."
        is AppError.Api -> {
            when (error.httpStatus) {
                400 -> error.message.ifBlank { "Format file tidak didukung, file kosong, atau isi file tidak sesuai." }
                404 -> error.message.ifBlank { "Lampiran tidak ditemukan." }
                409 -> error.message.ifBlank { "Lampiran hanya dapat diubah jika status DRAFT atau batas lampiran tercapai." }
                413 -> error.message.ifBlank { "Ukuran file terlalu besar (maksimal 10 MB)." }
                else -> error.message.ifBlank { "Terjadi kesalahan pada server (${error.httpStatus})." }
            }
        }
        AppError.Unexpected -> "Terjadi kesalahan sistem tidak terduga."
    }
}

fun createMultipartPart(context: Context, uri: Uri): UploadFileInfo? {
    val contentResolver = context.contentResolver
    var fileName = "attachment"
    contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1) {
                val name = cursor.getString(nameIndex)
                if (!name.isNullOrBlank()) {
                    fileName = name
                }
            }
        }
    }

    val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
    val tempFile = File(context.cacheDir, "temp_upload_${System.currentTimeMillis()}_$fileName")
    return try {
        contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null

        val mediaType = mimeType.toMediaTypeOrNull()
        val requestBody = tempFile.asRequestBody(mediaType)
        val bodyPart = MultipartBody.Part.createFormData("file", fileName, requestBody)
        UploadFileInfo(bodyPart, tempFile)
    } catch (_: Exception) {
        tempFile.delete()
        null
    }
}

fun openAttachmentFile(context: Context, file: File, mimeType: String) {
    val authority = "${context.packageName}.fileprovider"
    val uri = FileProvider.getUriForFile(context, authority, file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "Tidak ada aplikasi yang dapat membuka file ini. Silakan pasang pembaca PDF / Office.",
            Toast.LENGTH_LONG,
        ).show()
    }
}
