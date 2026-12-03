package info.cemu.cemu.settings.input.controller.emulatedcontroller

import info.cemu.cemu.common.ui.components.WatermelonRow
import info.cemu.cemu.common.ui.components.ValueText
import info.cemu.cemu.common.ui.components.TvPreview
import info.cemu.cemu.common.ui.components.LocalTvPreview
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import info.cemu.cemu.common.ui.components.Header

@Composable
fun InputItemsGroup(
    groupName: String,
    inputIds: List<Int>,
    inputIdToString: (Int) -> String,
    onInputClick: (String, Int) -> Unit,
    onInputLongClick: (Int) -> Unit,
    controlsMapping: Map<Int, String>,
) {
    Header(groupName)
    inputIds.forEach {
        val buttonName = inputIdToString(it)
        InputItem(
            buttonName = buttonName,
            mapping = controlsMapping[it],
            onClick = { onInputClick(buttonName, it) },
            onLongClick = { onInputLongClick(it) },
        )
    }
}

@Composable
fun InputItem(
    buttonName: String,
    mapping: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    CompositionLocalProvider(LocalTvPreview provides TvPreview.GamePad(buttonName)) {
        WatermelonRow(
            label = buttonName,
            tvValue = mapping,
            onClick = onClick,
            onLongClick = onLongClick,
        ) {
            if (mapping != null) ValueText(mapping)
        }
    }
}
