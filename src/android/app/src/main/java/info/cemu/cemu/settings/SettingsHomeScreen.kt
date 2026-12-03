package info.cemu.cemu.settings

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import info.cemu.cemu.R
import info.cemu.cemu.common.ui.components.Button
import info.cemu.cemu.common.ui.components.ScreenContent
import info.cemu.cemu.common.ui.localization.tr

@Composable
fun SettingsHomeScreen(
    goToGeneralSettings: () -> Unit,
    goToInputSettings: () -> Unit,
    goToGraphicsSettings: () -> Unit,
    goToEmulatedUSBDevicesSettings: () -> Unit,
    goToAudioSettings: () -> Unit,
    goToAccountSettings: () -> Unit,
    goToOverlaySettings: () -> Unit,
    navigateBack: () -> Unit
) {
    ScreenContent(
        appBarText = tr("Settings"),
        navigateBack = navigateBack,
    ) {
        Button(
            label = tr("General settings"),
            icon = R.drawable.wmu_gear,
            description = tr("Game paths, data storage and languages"),
            onClick = dropUnlessResumed(block = goToGeneralSettings)
        )
        Button(
            label = tr("Input settings"),
            icon = R.drawable.wmu_pad,
            description = tr("Controllers, hotkeys and the on-screen controls"),
            onClick = dropUnlessResumed(block = goToInputSettings)
        )
        Button(
            label = tr("Graphics settings"),
            icon = R.drawable.wmu_display,
            description = tr("VSync, accurate barriers, scaling and the Vulkan driver"),
            onClick = dropUnlessResumed(block = goToGraphicsSettings)
        )
        Button(
            label = tr("Audio settings"),
            icon = R.drawable.wmu_speaker,
            description = tr("Latency, channels and volume for the TV and the GamePad"),
            onClick = dropUnlessResumed(block = goToAudioSettings)
        )
        Button(
            label = tr("Overlay settings"),
            icon = R.drawable.wmu_gauge,
            description = tr("Performance numbers and notifications during a game"),
            onClick = dropUnlessResumed(block = goToOverlaySettings)
        )
        Button(
            label = tr("Emulated USB Devices"),
            icon = R.drawable.wmu_usb,
            description = tr("Skylanders Portal, Infinity Base and Dimensions Toypad"),
            onClick = dropUnlessResumed(block = goToEmulatedUSBDevicesSettings)
        )
        Button(
            label = tr("Account settings"),
            icon = R.drawable.wmu_user,
            description = tr("Accounts, Mii and online play"),
            onClick = dropUnlessResumed(block = goToAccountSettings)
        )
    }
}