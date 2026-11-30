package com.example.fintech_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.fintech_app.ui.theme.HeaderBlueBottom
import com.example.fintech_app.ui.theme.HeaderBlueBottomDark
import com.example.fintech_app.ui.theme.HeaderBlueTop
import com.example.fintech_app.ui.theme.HeaderBlueTopDark

@Composable
fun BrandHeader(
    modifier: Modifier = Modifier,
    height: Dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val topColor = if (isDark) HeaderBlueTopDark else HeaderBlueTop
    val bottomColor = if (isDark) HeaderBlueBottomDark else HeaderBlueBottom

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .statusBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 16.dp)
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            content()
        }
    }
}
