package info.cemu.cemu.settings.overlay

import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.Icons
import info.cemu.cemu.common.ui.components.TvPreview
import info.cemu.cemu.common.ui.components.LocalTvPreview
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import info.cemu.cemu.common.ui.components.Header
import info.cemu.cemu.common.ui.components.ScreenContent
import info.cemu.cemu.common.ui.components.SingleSelection
import info.cemu.cemu.common.ui.components.Slider
import info.cemu.cemu.common.ui.components.Toggle
import info.cemu.cemu.common.ui.localization.tr
import info.cemu.cemu.nativeinterface.NativeSettings

private val OverlayPositionChoices = listOf(
    NativeSettings.OverlayScreenPosition.DISABLED,
    NativeSettings.OverlayScreenPosition.TOP_LEFT,
    NativeSettings.OverlayScreenPosition.TOP_CENTER,
    NativeSettings.OverlayScreenPosition.TOP_RIGHT,
    NativeSettings.OverlayScreenPosition.BOTTOM_LEFT,
    NativeSettings.OverlayScreenPosition.BOTTOM_CENTER,
    NativeSettings.OverlayScreenPosition.BOTTOM_RIGHT
)

private const val OVERLAY_TEXT_SCALE_STEPS = 9

@Composable
fun OverlaySettingsScreen(navigateBack: () -> Unit) {
    var overlayPosition by rememberSaveable { mutableIntStateOf(NativeSettings.getOverlayPosition()) }
    var notificationsPosition by rememberSaveable { mutableIntStateOf(NativeSettings.getNotificationsPosition()) }
    ScreenContent(
        appBarText = tr("Overlay settings"),
        navigateBack = navigateBack,
    ) {
        Header(tr("Overlay"))
        CompositionLocalProvider(LocalTvPreview provides TvPreview.Overlay(overlayPosition)) {
            SingleSelection(
                label = tr("Position"),
                icon = Icons.Rounded.PictureInPictureAlt,
                choice = overlayPosition,
                choices = OverlayPositionChoices,
                choiceToString = { overlayScreenPositionToString(it) },
                onChoiceChanged = {
                    overlayPosition = it
                    NativeSettings.setOverlayPosition(it)
                },
            )
            if (overlayPosition != NativeSettings.OverlayScreenPosition.DISABLED)
                OverlaySettings()
        }
        Header(tr("Notifications"))
        CompositionLocalProvider(LocalTvPreview provides TvPreview.Overlay(notificationsPosition)) {
            SingleSelection(
                label = tr("Position"),
                icon = Icons.Rounded.PictureInPictureAlt,
                choice = notificationsPosition,
                choices = OverlayPositionChoices,
                choiceToString = { overlayScreenPositionToString(it) },
                onChoiceChanged = {
                    notificationsPosition = it
                    NativeSettings.setNotificationsPosition(it)
                },
            )
            if (notificationsPosition != NativeSettings.OverlayScreenPosition.DISABLED)
                NotificationSettings()
        }
    }
}

@Composable
private fun OverlaySettings() {
    Slider(
        label = tr("Scale"),
        icon = Icons.Rounded.FormatSize,
        initialValue = NativeSettings::getOverlayTextScalePercentage,
        steps = OVERLAY_TEXT_SCALE_STEPS,
        valueFrom = NativeSettings.OVERLAY_TEXT_SCALE_MIN,
        valueTo = NativeSettings.OVERLAY_TEXT_SCALE_MAX,
        onValueChange = NativeSettings::setOverlayTextScalePercentage,
        labelFormatter = { "${it}%" }
    )
    Toggle(
        label = tr("FPS"),
        icon = Icons.Rounded.Speed,
        description = tr("The number of frames per second. Average over last 5 seconds"),
        initialCheckedState = NativeSettings::isOverlayFPSEnabled,
        onCheckedChanged = NativeSettings::setOverlayFPSEnabled,
    )
    Toggle(
        label = tr("Draw calls per frame"),
        icon = Icons.Rounded.Layers,
        description = tr("The number of draw calls per frame. Average over last 5 seconds"),
        initialCheckedState = NativeSettings::isOverlayDrawCallsPerFrameEnabled,
        onCheckedChanged = NativeSettings::setOverlayDrawCallsPerFrameEnabled,
    )
    Toggle(
        label = tr("CPU usage"),
        icon = Icons.Rounded.DeveloperBoard,
        description = tr("CPU usage of Cemu in percent"),
        initialCheckedState = NativeSettings::isOverlayCPUUsageEnabled,
        onCheckedChanged = NativeSettings::setOverlayCPUUsageEnabled,
    )
    Toggle(
        label = tr("RAM usage"),
        icon = Icons.Rounded.Storage,
        description = tr("Cemu RAM usage in MB"),
        initialCheckedState = NativeSettings::isOverlayRAMUsageEnabled,
        onCheckedChanged = NativeSettings::setOverlayRAMUsageEnabled,
    )
    Toggle(
        label = tr("Debug"),
        icon = Icons.Rounded.BugReport,
        description = tr("Displays internal debug information (Vulkan only)"),
        initialCheckedState = NativeSettings::isOverlayDebugEnabled,
        onCheckedChanged = NativeSettings::setOverlayDebugEnabled,
    )
}

@Composable
private fun NotificationSettings() {
    Slider(
        label = tr("Scale"),
        icon = Icons.Rounded.FormatSize,
        initialValue = NativeSettings::getNotificationsTextScalePercentage,
        steps = OVERLAY_TEXT_SCALE_STEPS,
        valueFrom = NativeSettings.OVERLAY_TEXT_SCALE_MIN,
        valueTo = NativeSettings.OVERLAY_TEXT_SCALE_MAX,
        onValueChange = NativeSettings::setNotificationsTextScalePercentage,
        labelFormatter = { "$it%" }
    )
    Toggle(
        label = tr("Controller profiles"),
        icon = Icons.Rounded.SportsEsports,
        description = tr("Displays the active controller profile when starting a game"),
        initialCheckedState = NativeSettings::isNotificationControllerProfilesEnabled,
        onCheckedChanged = NativeSettings::setNotificationControllerProfilesEnabled,
    )
    Toggle(
        label = tr("Shader compiler"),
        icon = Icons.Rounded.Construction,
        description = tr("Shows a notification after shaders have been compiled"),
        initialCheckedState = NativeSettings::isNotificationShaderCompilerEnabled,
        onCheckedChanged = NativeSettings::setNotificationShaderCompilerEnabled,
    )
    Toggle(
        label = tr("Friend list"),
        icon = Icons.Rounded.People,
        description = tr("Shows friend list related data if online"),
        initialCheckedState = NativeSettings::isNotificationFriendListEnabled,
        onCheckedChanged = NativeSettings::setNotificationFriendListEnabled,
    )
}

private fun overlayScreenPositionToString(overlayScreenPosition: Int) = when (overlayScreenPosition) {
    NativeSettings.OverlayScreenPosition.DISABLED -> tr("Disabled")
    NativeSettings.OverlayScreenPosition.TOP_LEFT -> tr("Top left")
    NativeSettings.OverlayScreenPosition.TOP_CENTER -> tr("Top center")
    NativeSettings.OverlayScreenPosition.TOP_RIGHT -> tr("Top right")
    NativeSettings.OverlayScreenPosition.BOTTOM_LEFT -> tr("Bottom left")
    NativeSettings.OverlayScreenPosition.BOTTOM_CENTER -> tr("Bottom center")
    NativeSettings.OverlayScreenPosition.BOTTOM_RIGHT -> tr("Bottom right")
    else -> throw IllegalArgumentException("Invalid overlay position: $overlayScreenPosition")
}