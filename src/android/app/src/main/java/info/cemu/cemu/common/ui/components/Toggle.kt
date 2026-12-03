package info.cemu.cemu.common.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import info.cemu.cemu.common.ui.localization.tr

@Composable
fun Toggle(
    label: String,
    checked: Boolean,
    onCheckedChanged: (Boolean) -> Unit,
    description: String? = null,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    WatermelonRow(
        label = label,
        description = description,
        iconVector = icon,
        tvValue = if (checked) tr("On") else tr("Off"),
        enabled = enabled,
        onClick = { onCheckedChanged(!checked) },
    ) {
        WatermelonSwitch(checked = checked, enabled = enabled)
    }
}

@Composable
fun Toggle(
    label: String,
    initialCheckedState: () -> Boolean,
    onCheckedChanged: (Boolean) -> Unit,
    description: String? = null,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    var checked by rememberSaveable { mutableStateOf(initialCheckedState()) }

    Toggle(
        label = label,
        checked = checked,
        onCheckedChanged = {
            checked = it
            onCheckedChanged(it)
        },
        description = description,
        enabled = enabled,
        icon = icon,
    )
}