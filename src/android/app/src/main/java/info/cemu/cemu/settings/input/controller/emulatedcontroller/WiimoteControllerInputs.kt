package info.cemu.cemu.settings.input.controller.emulatedcontroller

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import info.cemu.cemu.common.ui.components.Toggle
import info.cemu.cemu.common.ui.localization.tr
import info.cemu.cemu.nativeinterface.NativeInput
import info.cemu.cemu.nativeinterface.NativeInput.WiimoteButton
import info.cemu.cemu.nativeinterface.NativeInput.WiimoteDeviceType

@Composable
fun WiimoteControllerInputs(
    controllerIndex: Int,
    onInputClick: (String, Int) -> Unit,
    onInputLongClick: (Int) -> Unit,
    controlsMapping: Map<Int, String>,
) {
    var deviceType by rememberSaveable(controllerIndex) {
        mutableIntStateOf(NativeInput.getWiimoteDeviceType(controllerIndex))
    }

    fun setExtensions(motionPlus: Boolean, nunchuck: Boolean) {
        deviceType = wiimoteDeviceType(motionPlus, nunchuck, deviceType.hasClassic())
        NativeInput.setWiimoteDeviceType(controllerIndex, deviceType)
    }

    Toggle(
        label = tr("MotionPlus"),
        icon = Icons.Rounded.ScreenRotation,
        checked = deviceType.hasMotionPlus(),
        onCheckedChanged = { setExtensions(it, deviceType.hasNunchuck()) },
    )
    Toggle(
        label = tr("Nunchuck"),
        icon = Icons.Rounded.Extension,
        checked = deviceType.hasNunchuck(),
        onCheckedChanged = { setExtensions(deviceType.hasMotionPlus(), it) },
    )

    @Composable
    fun InputItemsGroup(
        groupName: String,
        inputIds: List<Int>,
    ) {
        InputItemsGroup(
            groupName = groupName,
            inputIds = inputIds,
            inputIdToString = { wiimoteButtonItToString(it) },
            onInputClick = onInputClick,
            onInputLongClick = onInputLongClick,
            controlsMapping = controlsMapping,
        )
    }
    InputItemsGroup(
        groupName = tr("Buttons"),
        inputIds = listOf(
            WiimoteButton.A,
            WiimoteButton.B,
            WiimoteButton.ONE,
            WiimoteButton.TWO,
            WiimoteButton.NUNCHUCK_Z,
            WiimoteButton.NUNCHUCK_C,
            WiimoteButton.PLUS,
            WiimoteButton.MINUS,
            WiimoteButton.HOME
        )
    )
    InputItemsGroup(
        groupName = tr("Nunchuck"),
        inputIds = listOf(
            WiimoteButton.UP,
            WiimoteButton.DOWN,
            WiimoteButton.LEFT,
            WiimoteButton.RIGHT
        )
    )
    InputItemsGroup(
        groupName = tr("Right Axis"),
        inputIds = listOf(
            WiimoteButton.NUNCHUCK_UP,
            WiimoteButton.NUNCHUCK_DOWN,
            WiimoteButton.NUNCHUCK_LEFT,
            WiimoteButton.NUNCHUCK_RIGHT
        )
    )
}

private fun Int.hasMotionPlus() = this == WiimoteDeviceType.MOTIONPLUS ||
        this == WiimoteDeviceType.MOTIONPLUS_NUNCHUCK ||
        this == WiimoteDeviceType.MOTIONPLUS_CLASSIC

private fun Int.hasNunchuck() = this == WiimoteDeviceType.NUNCHUCK ||
        this == WiimoteDeviceType.MOTIONPLUS_NUNCHUCK

private fun Int.hasClassic() = this == WiimoteDeviceType.CLASSIC ||
        this == WiimoteDeviceType.MOTIONPLUS_CLASSIC

private fun wiimoteDeviceType(motionPlus: Boolean, nunchuck: Boolean, classic: Boolean) = when {
    motionPlus && nunchuck -> WiimoteDeviceType.MOTIONPLUS_NUNCHUCK
    motionPlus && classic -> WiimoteDeviceType.MOTIONPLUS_CLASSIC
    motionPlus -> WiimoteDeviceType.MOTIONPLUS
    nunchuck -> WiimoteDeviceType.NUNCHUCK
    classic -> WiimoteDeviceType.CLASSIC
    else -> WiimoteDeviceType.CORE
}

private fun wiimoteButtonItToString(buttonId: Int) = when (buttonId) {
    WiimoteButton.A -> "A"
    WiimoteButton.B -> "B"
    WiimoteButton.ONE -> "1"
    WiimoteButton.TWO -> "2"
    WiimoteButton.NUNCHUCK_Z -> "Z"
    WiimoteButton.NUNCHUCK_C -> "C"
    WiimoteButton.PLUS -> "+"
    WiimoteButton.MINUS -> "-"
    WiimoteButton.UP -> tr("up")
    WiimoteButton.DOWN -> tr("down")
    WiimoteButton.LEFT -> tr("left")
    WiimoteButton.RIGHT -> tr("right")
    WiimoteButton.NUNCHUCK_UP -> tr("up")
    WiimoteButton.NUNCHUCK_DOWN -> tr("down")
    WiimoteButton.NUNCHUCK_LEFT -> tr("left")
    WiimoteButton.NUNCHUCK_RIGHT -> tr("right")
    WiimoteButton.HOME -> tr("home")
    else -> throw IllegalArgumentException("Invalid buttonId $buttonId for Wiimote controller type")
}
