package com.example.honoraod.data.repository

import com.example.honoraod.data.model.AodCommand
import com.example.honoraod.data.model.AodPreset
import com.example.honoraod.data.model.AodSecureSettings
import com.example.honoraod.data.model.SettingTarget

object PresetRepository {

    val allPresets: List<AodPreset> = listOf(
        AodPreset(
            id = "preset_always_on_full",
            title = "All-day AOD",
            description = "Keep AOD enabled continuously throughout the day.",
            isRecommended = true,
            iconName = "Schedule",
            commands = listOf(
                AodCommand("c1", SettingTarget.SECURE, AodSecureSettings.AOD_SWITCH, "1", description = "Enable AOD service"),
                AodCommand("c2", SettingTarget.SECURE, AodSecureSettings.DISPLAY_MODE, "2", description = "Set display mode to all day")
            )
        ),
        AodPreset(
            id = "preset_scheduled_daytime",
            title = "Scheduled AOD",
            description = "Show AOD from 08:00 to 23:00.",
            isRecommended = true,
            iconName = "AccessTime",
            commands = listOf(
                AodCommand("c1", SettingTarget.SECURE, AodSecureSettings.AOD_SWITCH, "1", description = "Enable AOD service"),
                AodCommand("c2", SettingTarget.SECURE, AodSecureSettings.DISPLAY_MODE, "1", description = "Set display mode to scheduled"),
                AodCommand("c3", SettingTarget.SECURE, AodSecureSettings.START_HOUR, "8"),
                AodCommand("c4", SettingTarget.SECURE, AodSecureSettings.START_MINUTE, "0"),
                AodCommand("c5", SettingTarget.SECURE, AodSecureSettings.END_HOUR, "23"),
                AodCommand("c6", SettingTarget.SECURE, AodSecureSettings.END_MINUTE, "0")
            )
        ),
        AodPreset(
            id = "preset_intelligent",
            title = "Intelligent AOD",
            description = "Let the device manage when AOD appears.",
            isRecommended = false,
            iconName = "Tune",
            commands = listOf(
                AodCommand("c1", SettingTarget.SECURE, AodSecureSettings.AOD_SWITCH, "1", description = "Enable AOD service"),
                AodCommand("c2", SettingTarget.SECURE, AodSecureSettings.DISPLAY_MODE, "0", description = "Set display mode to intelligent")
            )
        )
    )
}
