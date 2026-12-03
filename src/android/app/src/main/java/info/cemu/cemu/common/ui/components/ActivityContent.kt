package info.cemu.cemu.common.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import info.cemu.cemu.common.ui.theme.CemuTheme
import info.cemu.cemu.common.ui.theme.MelonFlesh
import info.cemu.cemu.common.ui.theme.MelonRind
import info.cemu.cemu.common.ui.theme.MelonWhite
import info.cemu.cemu.common.ui.theme.Watermelon

@Composable
fun ActivityContent(rindStripe: Boolean = true, content: @Composable () -> Unit) {
    CemuTheme {
        val colors = Watermelon.colors
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    if (rindStripe && !colors.isDark) {
                        drawRect(MelonFlesh, Offset.Zero, Size(size.width, 9.dp.toPx()))
                        drawRect(MelonWhite, Offset.Zero, Size(size.width, 7.dp.toPx()))
                        drawRect(MelonRind, Offset.Zero, Size(size.width, 4.dp.toPx()))
                    }
                },
            color = colors.bg,
            contentColor = colors.ink,
        ) {
            content()
        }
    }
}
