package com.example.honoraod.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.honoraod.R
import com.example.honoraod.data.model.AodCommand
import com.example.honoraod.data.model.AodPreset
import com.example.honoraod.data.model.AodSecureSettings

@Composable
fun localizedPresetTitle(preset: AodPreset): String = stringResource(presetTitleResource(preset))

@Composable
fun localizedPresetDescription(preset: AodPreset): String = stringResource(presetDescriptionResource(preset))

@Composable
fun localizedCommandDescription(command: AodCommand): String {
    val resource = when (command.key) {
        AodSecureSettings.AOD_SWITCH -> R.string.command_enable_aod
        AodSecureSettings.DISPLAY_MODE -> when (command.value.toIntOrNull()) {
            0 -> R.string.command_set_intelligent
            1 -> R.string.command_set_scheduled
            2 -> R.string.command_set_continuous
            else -> 0
        }
        AodSecureSettings.START_HOUR -> R.string.command_set_start_hour
        AodSecureSettings.START_MINUTE -> R.string.command_set_start_minute
        AodSecureSettings.END_HOUR -> R.string.command_set_end_hour
        AodSecureSettings.END_MINUTE -> R.string.command_set_end_minute
        else -> 0
    }
    return if (resource == 0) command.description else stringResource(resource, command.value)
}

private fun presetTitleResource(preset: AodPreset): Int = when (preset.id) {
    "preset_always_on_full" -> R.string.preset_all_day_title
    "preset_scheduled_daytime" -> R.string.preset_scheduled_title
    "preset_intelligent" -> R.string.preset_intelligent_title
    else -> R.string.preset_library_title
}

private fun presetDescriptionResource(preset: AodPreset): Int = when (preset.id) {
    "preset_always_on_full" -> R.string.preset_all_day_description
    "preset_scheduled_daytime" -> R.string.preset_scheduled_description
    "preset_intelligent" -> R.string.preset_intelligent_description
    else -> R.string.empty_presets_description
}
