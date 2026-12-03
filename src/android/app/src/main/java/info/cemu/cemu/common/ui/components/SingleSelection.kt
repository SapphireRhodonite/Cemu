package info.cemu.cemu.common.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import info.cemu.cemu.R
import info.cemu.cemu.common.ui.theme.Watermelon

@Composable
fun SingleSelection(
    label: String,
    choice: String,
    choices: Collection<String>,
    modifier: Modifier = Modifier,
    isChoiceEnabled: (String) -> Boolean = { true },
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onChoiceChanged: (String) -> Unit,
) {
    SingleSelection(
        label = label,
        choice = choice,
        choices = choices,
        modifier = modifier,
        choiceToString = { it },
        enabled = enabled,
        isChoiceEnabled = isChoiceEnabled,
        icon = icon,
        onChoiceChanged = onChoiceChanged,
    )
}


@Composable
fun <T> SingleSelection(
    label: String,
    initialChoice: () -> T,
    choices: Collection<T>,
    modifier: Modifier = Modifier,
    choiceToString: (T) -> String,
    isChoiceEnabled: (T) -> Boolean = { true },
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onChoiceChanged: (T) -> Unit,
) {
    var choice by rememberSaveable { mutableStateOf(initialChoice()) }
    SingleSelection(
        label = label,
        choice = choice,
        choices = choices,
        modifier = modifier,
        isChoiceEnabled = isChoiceEnabled,
        enabled = enabled,
        choiceToString = choiceToString,
        icon = icon,
        onChoiceChanged = { newChoice ->
            choice = newChoice
            onChoiceChanged(newChoice)
        },
    )
}

@Composable
fun <T> SingleSelection(
    label: String,
    choice: T,
    choices: Collection<T>,
    choiceToString: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isChoiceEnabled: (T) -> Boolean = { true },
    icon: ImageVector? = null,
    onChoiceChanged: (T) -> Unit,
) {
    var showSelectDialog by rememberSaveable { mutableStateOf(false) }

    WatermelonRow(
        label = label,
        modifier = modifier,
        tvValue = choiceToString(choice),
        iconVector = icon,
        tvChoices = choices.map(choiceToString),
        enabled = enabled,
        onClick = { showSelectDialog = true },
    ) {
        ValueText(choiceToString(choice))
    }

    if (showSelectDialog) {
        SelectDialog(
            label = label,
            currentChoice = choice,
            choices = choices,
            choiceToString = choiceToString,
            onDismissRequest = { showSelectDialog = false },
            isChoiceEnabled = isChoiceEnabled,
            onChoiceChanged = onChoiceChanged
        )
    }
}

@Composable
private fun <T> SelectDialog(
    label: String,
    currentChoice: T,
    choices: Collection<T>,
    isChoiceEnabled: (T) -> Boolean,
    choiceToString: (T) -> String,
    onDismissRequest: () -> Unit,
    onChoiceChanged: (T) -> Unit,
) {
    ScrollableDialog(
        title = label,
        onDismissRequest = onDismissRequest,
    ) {
        choices.forEach { choice ->
            Choice(
                label = choiceToString(choice),
                selected = currentChoice == choice,
                isEnabled = isChoiceEnabled(choice),
                onClick = {
                    onChoiceChanged(choice)
                    onDismissRequest()
                },
            )
        }
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, isEnabled: Boolean, onClick: () -> Unit) {
    WatermelonRow(
        label = label,
        enabled = isEnabled,
        onClick = onClick,
    ) {
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.wmu_check),
                contentDescription = null,
                tint = Watermelon.colors.green,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
