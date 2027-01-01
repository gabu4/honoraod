package com.example.honoraod.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.honoraod.data.model.AodPreset
import com.example.honoraod.ui.components.AdbCommandDialog
import com.example.honoraod.ui.components.DiagnosticDashboardCard
import com.example.honoraod.ui.components.ExecutionResultBanner
import com.example.honoraod.ui.components.PresetDetailBottomSheet
import com.example.honoraod.ui.components.PresetItemCard
import com.example.honoraod.ui.components.PresetLibraryHeader
import com.example.honoraod.ui.theme.HonorAODTheme
import com.example.honoraod.ui.viewmodel.AodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAodScreen(
    viewModel: AodViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Honor AOD Customizer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.showAdbDialog(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeveloperMode,
                            contentDescription = "ADB Guide",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { viewModel.refreshDiagnostics() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh Diagnostics"
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            ExecutionResultBanner(
                result = uiState.lastExecutionResult,
                statusMessage = uiState.statusMessage,
                onDismiss = { viewModel.clearStatusMessage() }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth > 600.dp

            if (isWideScreen) {
                // Expanded / Wide Layout (Tablet / Landscape): 2-Column Split View
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Pane: Diagnostic Status Card
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            DiagnosticDashboardCard(
                                diagnosticResult = uiState.diagnosticResult,
                                isLoading = uiState.isLoadingDiagnostics,
                                onRefreshDiagnostics = { viewModel.refreshDiagnostics() },
                                onOpenAdbDialog = { viewModel.showAdbDialog(true) },
                                onRequestShizuku = { viewModel.requestShizukuPermission() }
                            )
                        }


                    }

                    // Right Pane: Preset Library Grid & Controls
                    Column(
                        modifier = Modifier
                            .weight(1.5f)
                            .fillMaxSize()
                            .padding(vertical = 12.dp)
                    ) {
                        PresetLibraryHeader(presetCount = uiState.presets.size)

                        Spacer(modifier = Modifier.height(12.dp))

                        if (uiState.presets.isEmpty()) {
                            EmptyPresetsView()
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 280.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 16.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    items = uiState.presets,
                                    key = { it.id }
                                ) { preset ->
                                    PresetItemCard(
                                        preset = preset,
                                        isExecuting = uiState.isExecuting && uiState.executingPresetId == preset.id,
                                        onApplyClick = { viewModel.applyPreset(preset) },
                                        onCardClick = { viewModel.selectPresetForDetail(preset) }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Compact Layout (Phone Portrait): Single Column Adaptive Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Section 1: Diagnostic Status Card
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DiagnosticDashboardCard(
                            diagnosticResult = uiState.diagnosticResult,
                            isLoading = uiState.isLoadingDiagnostics,
                            onRefreshDiagnostics = { viewModel.refreshDiagnostics() },
                            onOpenAdbDialog = { viewModel.showAdbDialog(true) },
                            onRequestShizuku = { viewModel.requestShizukuPermission() }
                        )
                    }

                    // Header Section 2: AOD preset count
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        PresetLibraryHeader(presetCount = uiState.presets.size)
                    }

                    // Empty State Check
                    if (uiState.presets.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyPresetsView()
                        }
                    } else {
                        // Presets List Items
                        items(
                            items = uiState.presets,
                            key = { it.id }
                        ) { preset ->
                            PresetItemCard(
                                preset = preset,
                                isExecuting = uiState.isExecuting && uiState.executingPresetId == preset.id,
                                onApplyClick = { viewModel.applyPreset(preset) },
                                onCardClick = { viewModel.selectPresetForDetail(preset) }
                            )
                        }
                    }

                }
            }
        }
    }

    // Preset Detail Bottom Sheet
    uiState.selectedPresetForDetail?.let { preset ->
        PresetDetailBottomSheet(
            preset = preset,
            isExecuting = uiState.isExecuting && uiState.executingPresetId == preset.id,
            preferredMode = uiState.preferredExecutionMode,
            onModeSelected = { mode -> viewModel.setPreferredExecutionMode(mode) },
            onApplyPreset = { p, mode ->
                viewModel.applyPreset(p, mode)
                viewModel.selectPresetForDetail(null)
            },
            onDismiss = { viewModel.selectPresetForDetail(null) },
            sheetState = sheetState
        )
    }

    // ADB Instructions Dialog
    if (uiState.showAdbDialog) {
        AdbCommandDialog(
            onDismiss = { viewModel.showAdbDialog(false) }
        )
    }

}

@Composable
private fun EmptyPresetsView() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No presets found matching filter",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Try clearing search query or switching categories.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
