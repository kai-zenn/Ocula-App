package com.example.ocula_app.feature.student.room

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.example.ocula_app.R
import com.example.ocula_app.core.gaze.ui.gazeTarget

private val JoinPrimaryPressed = Color(0xFF0A6E66)
private val JoinPrimary = Color(0xFF0E8A7F)
private val JoinTextPrimary = Color(0xFF111A18)
private val JoinTextSecondary = Color(0xFF4F5B58)
private val JoinTextDisabled = Color(0xFFA3ADAA)
private val JoinOutline = Color(0xFFD5DEDA)
private val JoinError = Color(0xFFDC2626)

/**
 * Tampilan lembar "Gabung ruang". Komponen tanpa state (stateless): data dan penanganan aksi diterima dari parameter.
 */
@Composable
fun RoomJoinSheetContent(
    code: String,
    errorMessage: String?,
    onCodeChange: (String) -> Unit,
    onJoin: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(40.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(JoinOutline)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Gabung ruang",
                color = JoinTextPrimary,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose, modifier = Modifier.gazeTarget { onClose() }) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Tutup",
                    tint = JoinTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Masukkan kode dari pengajarmu untuk masuk ke ruang.",
            color = JoinTextSecondary,
            fontSize = 18.sp,
            lineHeight = 28.sp
        )

        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ill_kode_gabung),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Kode ruang",
            color = JoinTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = code,
            onValueChange = { onCodeChange(it.uppercase()) },
            placeholder = {
                Text(text = "Masukkan kode", color = JoinTextDisabled, fontSize = 18.sp)
            },
            singleLine = true,
            isError = errorMessage != null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JoinPrimary,
                unfocusedBorderColor = JoinOutline,
                errorBorderColor = JoinError,
                cursorColor = JoinPrimary,
                focusedTextColor = JoinTextPrimary,
                unfocusedTextColor = JoinTextPrimary
            )
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = JoinError,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onJoin,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .gazeTarget { onJoin() },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = JoinPrimaryPressed,
                contentColor = Color.White
            )
        ) {
            Text(text = "Gabung", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoomJoinSheetNormalPreview() {
    RoomJoinSheetContent(
        code = "ABC123",
        errorMessage = null,
        onCodeChange = {},
        onJoin = {},
        onClose = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun RoomJoinSheetErrorPreview() {
    RoomJoinSheetContent(
        code = "AB",
        errorMessage = "Kode ruang tidak ditemukan. Periksa lagi.",
        onCodeChange = {},
        onJoin = {},
        onClose = {}
    )
}
