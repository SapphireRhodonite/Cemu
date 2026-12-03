package info.cemu.cemu.common.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import info.cemu.cemu.R
import info.cemu.cemu.common.ui.theme.Watermelon

@Composable
fun Button(
    label: String,
    description: String? = null,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    value: String? = null,
    iconVector: ImageVector? = null,
    onClick: () -> Unit = {},
) {
    WatermelonRow(
        label = label,
        description = description,
        tvValue = value,
        icon = icon,
        iconVector = iconVector,
        enabled = enabled,
        onClick = onClick,
    ) {
        if (value != null) MetaText(value)
        Icon(
            painter = painterResource(R.drawable.wmu_chevron),
            contentDescription = null,
            tint = Watermelon.colors.ink3,
            modifier = Modifier.size(16.dp),
        )
    }
}
