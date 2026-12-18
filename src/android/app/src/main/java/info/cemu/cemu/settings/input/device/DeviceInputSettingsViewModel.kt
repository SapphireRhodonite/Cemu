package info.cemu.cemu.settings.input.device

import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import info.cemu.cemu.common.settings.AppSettings
import info.cemu.cemu.common.settings.AppSettingsStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeviceInputSettingsViewModel(
    private val dataStore: DataStore<AppSettings> = AppSettingsStore.dataStore,
) : ViewModel() {
    val isMotionEnabled = dataStore.data.map { it.emulationSettings.isMotionEnabled }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            false,
        )

    fun setMotionEnabled(isMotionEnabled: Boolean) {
        viewModelScope.launch {
            dataStore.updateData {
                it.copy(
                    emulationSettings = it.emulationSettings.copy(
                        isMotionEnabled = isMotionEnabled
                    )
                )
            }
        }
    }
}
