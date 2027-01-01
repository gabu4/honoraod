package com.example.honoraod.ui.state

import com.example.honoraod.data.model.AodPreset
import com.example.honoraod.data.model.AodSettings
import com.example.honoraod.data.model.BatchExecutionResult
import com.example.honoraod.data.model.DeviceDiagnosticResult
import com.example.honoraod.data.model.ExecutionMode

/**
 * State representing the UI of the Honor AOD customizer.
 */
data class AodUiState(
    val diagnosticResult: DeviceDiagnosticResult? = null,
    val isLoadingDiagnostics: Boolean = false,
    val aodSettings: AodSettings? = null,
    val isLoadingAodSettings: Boolean = false,
    val isUpdatingAodSettings: Boolean = false,
    val presets: List<AodPreset> = emptyList(),
    val selectedPresetForDetail: AodPreset? = null,
    val showAdbDialog: Boolean = false,
    val preferredExecutionMode: ExecutionMode? = null,
    val isExecuting: Boolean = false,
    val executingPresetId: String? = null,
    val lastExecutionResult: BatchExecutionResult? = null,
    val statusMessage: String? = null
)
