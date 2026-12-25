package com.example.ocula_app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ocula_app.R
import com.example.ocula_app.ui.theme.Background
import com.example.ocula_app.ui.theme.OculaDisplayOnTexture
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.Surface

/**
 * Layout Stitch untuk layar auth dan Ruang saya:
 * header bertekstur Primary (tinggi [headerHeight] di bawah status bar), judul display putih,
 * lalu panel Surface dengan sudut atas 24dp yang menumpuk 24dp di atas header.
 */
@Composable
fun OculaTextureSheetScreen(
    title: String,
    modifier: Modifier = Modifier,
    headerHeight: Dp = 200.dp,
    headerBottomPadding: Dp = 48.dp,
    headerTopContent: (@Composable () -> Unit)? = null,
    titleStyle: TextStyle = OculaDisplayOnTexture,
    applyNavigationInset: Boolean = true,
    sheetContent: @Composable ColumnScope.() -> Unit,
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerTotal = headerHeight + statusTop

    Box(modifier = modifier.fillMaxSize().background(Background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerTotal)
                .background(Primary),
        ) {
            Image(
                painter = painterResource(R.drawable.ocula_header_texture),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.matchParentSize(),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 20.dp,
                        top = statusTop + 16.dp,
                        end = 20.dp,
                        bottom = headerBottomPadding,
                    ),
            ) {
                headerTopContent?.invoke()
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = title,
                    style = titleStyle,
                    modifier = Modifier.semantics { heading() },
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = headerTotal - 24.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Surface)
                .then(
                    if (applyNavigationInset) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    else Modifier,
                )
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 32.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            content = sheetContent,
        )
    }
}

/** Tombol kembali putih di atas header bertekstur. Tekan = latar putih 15%. */
@Composable
fun OculaHeaderBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 48.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .size(buttonSize)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isPressed) Color.White.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Kembali",
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
    }
}
