package com.example.honoraod.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.honoraod.data.model.AodPreset
import com.example.honoraod.data.model.ExecutionMode
import com.example.honoraod.data.repository.PresetRepository
import com.example.honoraod.service.CommandExecutionService
import com.example.honoraod.service.DeviceDiagnosticService
import com.example.honoraod.service.ShizukuHelper
import com.example.honoraod.ui.state.AodUiState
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

    init {
        refreshDiagnostics()
    }

    fun refreshDiagnostics() {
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
            _uiState.update {
                it.copy(
                    isExecuting = true,
                    executingPresetId = preset.id,
                    statusMessage = "Applying '${preset.title}'..."
                )
            }

            val executionModeToUse = mode ?: _uiState.value.preferredExecutionMode
            val batchResult = withContext(Dispatchers.IO) {
                commandExecutionService.executePreset(preset, executionModeToUse)
            }

            // Re-run diagnostics to update state if setting changed permissions/state
            val updatedDiagnostics = withContext(Dispatchers.IO) {
                diagnosticService.runDiagnostics()
            }

            val statusMsg = if (batchResult.isFullySuccessful) {
                "Successfully applied '${preset.title}' (${batchResult.successfulCommands}/${batchResult.totalCommands} commands)"
            } else {
                "Applied '${preset.title}' with ${batchResult.failedCommands} errors (${batchResult.successfulCommands}/${batchResult.totalCommands} succeeded)"
            }

            _uiState.update {
                it.copy(
                    isExecuting = false,
                    executingPresetId = null,
                    lastExecutionResult = batchResult,
                    statusMessage = statusMsg,
                    diagnosticResult = updatedDiagnostics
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

}
