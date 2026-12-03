package info.cemu.cemu.common.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun Header(text: String?, modifier: Modifier = Modifier) {
    SectionLabel(text = text ?: "", modifier = modifier)
}
