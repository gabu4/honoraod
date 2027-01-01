package com.gabu4.honoraod.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gabu4.honoraod.R
import com.gabu4.honoraod.data.model.AodAppearanceMode
import com.gabu4.honoraod.data.model.AodCommand
import com.gabu4.honoraod.data.model.AodDisplayMode
import com.gabu4.honoraod.data.model.AodPreset
import com.gabu4.honoraod.data.model.AodSecureSettings
import com.gabu4.honoraod.data.model.AodSettings
import com.gabu4.honoraod.data.model.ExecutionMode
import com.gabu4.honoraod.data.model.SettingTarget
import com.gabu4.honoraod.data.repository.PresetRepository
import com.gabu4.honoraod.service.CommandExecutionService
import com.gabu4.honoraod.service.DeviceDiagnosticService
import com.gabu4.honoraod.service.ShizukuHelper
import com.gabu4.honoraod.ui.state.AodUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AodViewModel(application: Application) : AndroidViewModel(application) {

    private val diagnosticService = DeviceDiagnosticService(application)
    private val commandExecutionService = CommandExecutionService(application)

    private val _uiState = MutableStateFlow(AodUiState(presets = PresetRepository.allPresets))
    val uiState: StateFlow<AodUiState> = _uiState.asStateFlow()

    fun refreshDiagnostics() {
        refreshAodSettings()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDiagnostics = true) }
            val result = withContext(Dispatchers.IO) {
                diagnosticService.runDiagnostics()
            }
            _uiState.update {
                it.copy(
                    diagnosticResult = result,
                    isLoadingDiagnostics = false
                )
            }
        }
    }

    fun refreshAodSettings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAodSettings = true) }
            val settings = withContext(Dispatchers.IO) { readAodSettings() }
            _uiState.update {
                it.copy(
                    aodSettings = settings,
                    isLoadingAodSettings = false
                )
            }
        }
    }

    fun setAodEnabled(enabled: Boolean) {
        saveSecureSettings(
            listOf(secureCommand(AodSecureSettings.AOD_SWITCH, if (enabled) "1" else "0"))
        )
    }

    fun setDisplayMode(mode: AodDisplayMode) {
        saveSecureSettings(
            listOf(secureCommand(AodSecureSettings.DISPLAY_MODE, mode.secureValue.toString()))
        )
    }

    fun setAppearanceMode(mode: AodAppearanceMode) {
        saveSecureSettings(
            listOf(secureCommand(AodSecureSettings.FULL_SCREEN_MODE, mode.secureValue.toString()))
        )
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        saveSecureSettings(
            listOf(secureCommand(AodSecureSettings.SHOW_NOTIFICATIONS, if (enabled) "1" else "0"))
        )
    }

    fun setStartTime(hour: Int, minute: Int) {
        require(hour in 0..23 && minute in 0..59)
        saveSecureSettings(
            listOf(
                secureCommand(AodSecureSettings.START_HOUR, hour.toString()),
                secureCommand(AodSecureSettings.START_MINUTE, minute.toString())
            )
        )
    }

    fun setEndTime(hour: Int, minute: Int) {
        require(hour in 0..23 && minute in 0..59)
        saveSecureSettings(
            listOf(
                secureCommand(AodSecureSettings.END_HOUR, hour.toString()),
                secureCommand(AodSecureSettings.END_MINUTE, minute.toString())
            )
        )
    }

    fun selectPresetForDetail(preset: AodPreset?) {
        _uiState.update { it.copy(selectedPresetForDetail = preset) }
    }

    fun setPreferredExecutionMode(mode: ExecutionMode?) {
        _uiState.update { it.copy(preferredExecutionMode = mode) }
    }

    fun showAdbDialog(show: Boolean) {
        _uiState.update { it.copy(showAdbDialog = show) }
    }

    fun requestShizukuPermission() {
        ShizukuHelper.requestShizukuPermission()
        refreshDiagnostics()
    }

    fun applyPreset(preset: AodPreset, mode: ExecutionMode? = null) {
        viewModelScope.launch {
            val title = localizedPresetTitle(preset)
            _uiState.update {
                it.copy(
                    isExecuting = true,
                    executingPresetId = preset.id,
                    statusMessage = getApplication<Application>().getString(R.string.preset_applying, title)
                )
            }

            val executionModeToUse = mode ?: _uiState.value.preferredExecutionMode
            val batchResult = withContext(Dispatchers.IO) {
                commandExecutionService.executePreset(preset, executionModeToUse)
            }
            val updatedDiagnostics = withContext(Dispatchers.IO) {
                diagnosticService.runDiagnostics()
            }
            val updatedSettings = withContext(Dispatchers.IO) { readAodSettings() }
            val statusMsg = if (batchResult.isFullySuccessful) {
                getApplication<Application>().resources.getQuantityString(
                    R.plurals.preset_applied_success,
                    batchResult.totalCommands,
                    title,
                    batchResult.successfulCommands,
                    batchResult.totalCommands
                )
            } else {
                getApplication<Application>().resources.getQuantityString(
                    R.plurals.preset_applied_warning,
                    batchResult.totalCommands,
                    title,
                    batchResult.successfulCommands,
                    batchResult.totalCommands
                )
            }

            _uiState.update {
                it.copy(
                    isExecuting = false,
                    executingPresetId = null,
                    lastExecutionResult = batchResult,
                    statusMessage = statusMsg,
                    diagnosticResult = updatedDiagnostics,
                    aodSettings = updatedSettings
                )
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update {
            it.copy(
                statusMessage = null,
                lastExecutionResult = null
            )
        }
    }

    private fun saveSecureSettings(commands: List<AodCommand>) {
        if (_uiState.value.isUpdatingAodSettings || commands.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingAodSettings = true) }
            val (result, updatedSettings) = withContext(Dispatchers.IO) {
                val executionResult = commandExecutionService.executeCommands(
                    batchId = "aod_settings",
                    commands = commands,
                    preferredMode = _uiState.value.preferredExecutionMode
                )
                executionResult to readAodSettings()
            }
            val message = if (result.isFullySuccessful) {
                getApplication<Application>().resources.getQuantityString(
                    R.plurals.aod_settings_applied,
                    result.totalCommands,
                    result.successfulCommands,
                    result.totalCommands
                )
            } else {
                getApplication<Application>().resources.getQuantityString(
                    R.plurals.aod_settings_failed,
                    result.totalCommands,
                    result.successfulCommands,
                    result.totalCommands
                )
            }
            _uiState.update {
                it.copy(
                    isUpdatingAodSettings = false,
                    aodSettings = updatedSettings,
                    lastExecutionResult = result,
                    statusMessage = message
                )
            }
        }
    }

    private fun readAodSettings(): AodSettings = AodSettings.fromSecureValues { key ->
        commandExecutionService.getSetting(SettingTarget.SECURE, key)
    }

    private fun secureCommand(key: String, value: String) = AodCommand(
        id = key,
        target = SettingTarget.SECURE,
        key = key,
        value = value
    )

    private fun localizedPresetTitle(preset: AodPreset): String {
        val titleResource = when (preset.id) {
            "preset_always_on_full" -> R.string.preset_all_day_title
            "preset_scheduled_daytime" -> R.string.preset_scheduled_title
            "preset_intelligent" -> R.string.preset_intelligent_title
            else -> R.string.preset_library_title
        }
        return getApplication<Application>().getString(titleResource)
    }
}
