package com.gabu4.honoraod.ui.state

import com.gabu4.honoraod.data.model.AodPreset
import com.gabu4.honoraod.data.model.AodSettings
import com.gabu4.honoraod.data.model.BatchExecutionResult
import com.gabu4.honoraod.data.model.DeviceDiagnosticResult
import com.gabu4.honoraod.data.model.ExecutionMode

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
