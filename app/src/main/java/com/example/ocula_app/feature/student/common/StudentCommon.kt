package com.example.ocula_app.feature.student.common

import androidx.compose.ui.graphics.Color
import com.example.ocula_app.R
import com.example.ocula_app.domain.model.QuizAttemptResult
import java.math.BigDecimal

/** Warna panel per mapel, diambil dari fill ilustrasi ill_mapel_* agar panel sejalan dengan logo mapelnya. */
data class SubjectTint(val soft: Color, val accent: Color)

fun subjectTint(title: String): SubjectTint = when (title.trim().lowercase()) {
    "matematika" -> SubjectTint(soft = Color(0xFFDDF3F0), accent = Color(0xFF0E8A7F))
    "bahasa indonesia" -> SubjectTint(soft = Color(0xFFE3ECFD), accent = Color(0xFF2F6FDB))
    "bahasa inggris" -> SubjectTint(soft = Color(0xFFF9E3EA), accent = Color(0xFFC2416B))
    "ipa" -> SubjectTint(soft = Color(0xFFFBF0DC), accent = Color(0xFFB7791F))
    "ips" -> SubjectTint(soft = Color(0xFFEEE9FC), accent = Color(0xFF7C5CD6))
    "seni budaya" -> SubjectTint(soft = Color(0xFFFDEBDF), accent = Color(0xFFE5652A))
    "pjok" -> SubjectTint(soft = Color(0xFFE2F5EA), accent = Color(0xFF2F9E5B))
    else -> SubjectTint(soft = Color(0xFFDDF3F0), accent = Color(0xFF0E8A7F))
}

/** Ilustrasi mapel berdasarkan judul. Judul yang tidak dikenal memakai ilustrasi materi umum. */
fun subjectIllustrationRes(title: String): Int = when (title.trim().lowercase()) {
    "matematika" -> R.drawable.ill_mapel_matematika
    "bahasa indonesia" -> R.drawable.ill_mapel_bahasa_indonesia
    "bahasa inggris" -> R.drawable.ill_mapel_bahasa_inggris_baru
    "ipa" -> R.drawable.ill_mapel_ipa
    "ips" -> R.drawable.ill_mapel_ips
    "seni budaya" -> R.drawable.ill_mapel_seni_budaya
    "pjok" -> R.drawable.ill_mapel_pjok
    else -> R.drawable.ill_materi
}

/** Format skor tanpa nol di belakang koma, misalnya "4 dari 5". */
fun formatScore(score: BigDecimal?, maxScore: BigDecimal?): String? = when {
    score != null && maxScore != null ->
        "${score.stripTrailingZeros().toPlainString()} dari ${maxScore.stripTrailingZeros().toPlainString()}"
    score != null -> score.stripTrailingZeros().toPlainString()
    else -> null
}

/**
 * Attempt terbaru yang sudah dikumpulkan untuk satu versi kuis.
 * Asumsi: attempt.quizVersionId sama dengan quiz.publishedVersionId. Belum diverifikasi terhadap backend.
 */
fun latestSubmittedAttempt(
    publishedVersionId: String,
    attempts: List<QuizAttemptResult>,
): QuizAttemptResult? = attempts
    .filter { it.quizVersionId == publishedVersionId && it.status == "SUBMITTED" }
    .maxByOrNull { it.attemptNumber }
