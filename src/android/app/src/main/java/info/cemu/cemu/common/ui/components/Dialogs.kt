package info.cemu.cemu.common.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import info.cemu.cemu.common.ui.localization.tr
import info.cemu.cemu.common.ui.theme.Watermelon

@Composable
fun GenericDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    buttons: @Composable ColumnScope.() -> Unit = { DefaultDialogButtons(onDismissRequest) },
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = Watermelon.colors
    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(20.dp))
                .background(colors.bg)
                .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                .padding(top = 18.dp, bottom = 12.dp),
        ) {
            Text(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp),
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink,
            )

            content()

            buttons()
        }
    }
}

@Composable
fun ScrollableDialog(
    title: String,
    onDismissRequest: () -> Unit,
    buttons: @Composable ColumnScope.() -> Unit = { DefaultDialogButtons(onDismissRequest) },
    content: @Composable ColumnScope.() -> Unit,
) {
    GenericDialog(
        title = title,
        onDismissRequest = onDismissRequest,
        modifier = Modifier
            .sizeIn(maxWidth = 560.dp, maxHeight = 560.dp)
            .fillMaxWidth(),
        buttons = buttons,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = 12.dp)
                .weight(weight = 1.0f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            content()
        }
    }
}

@Composable
private fun ColumnScope.DefaultDialogButtons(onDismissRequest: () -> Unit) {
    PillButton(
        label = tr("Cancel"),
        key = "B",
        onClick = onDismissRequest,
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 12.dp)
            .align(Alignment.End),
    )
}
