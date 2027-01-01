package com.example.honoraod.data.repository

import com.example.honoraod.data.model.AodCommand
import com.example.honoraod.data.model.AodPreset
import com.example.honoraod.data.model.SettingTarget

object PresetRepository {

    val allPresets: List<AodPreset> = listOf(
        AodPreset(
            id = "preset_always_on_full",
            title = "Always-On 24/7 Mode",
            description = "Keeps the AOD display visible continuously without turning off automatically.",
            isRecommended = true,
            tags = listOf("24/7", "Full Time", "Continuous"),
            iconName = "Schedule",
            commands = listOf(
                AodCommand("c1", SettingTarget.SECURE, "aod_switch", "1", "1", "Enable AOD service"),
                AodCommand("c2", SettingTarget.SECURE, "aod_display_mode", "1", "0", "Set display mode to Full Time 24/7"),
                AodCommand("c3", SettingTarget.SECURE, "aod_smart_display_mode", "0", "0", "Disable smart screen off when in pocket")
            )
        ),
        AodPreset(
            id = "preset_scheduled_daytime",
            title = "Smart Scheduled AOD (08:00 - 23:00)",
            description = "Turns on AOD during active daytime hours and automatically turns off overnight to save battery.",
            isRecommended = true,
            tags = listOf("Schedule", "Daytime", "Battery Saver"),
            iconName = "AccessTime",
            commands = listOf(
                AodCommand("c1", SettingTarget.SECURE, "aod_switch", "1", "1", "Enable AOD service"),
                AodCommand("c2", SettingTarget.SECURE, "aod_display_mode", "2", "0", "Set display mode to Scheduled"),
                AodCommand("c3", SettingTarget.SECURE, "aod_time_start", "480", "480", "Set start time to 08:00 AM (480 mins)"),
                AodCommand("c4", SettingTarget.SECURE, "aod_time_end", "1380", "1380", "Set end time to 11:00 PM (1380 mins)")
            )
        ),
        AodPreset(
            id = "preset_tap_to_show",
            title = "Tap-to-Show Eco Mode",
            description = "AOD remains off until you tap the screen, then briefly displays the Always-On screen.",
            isRecommended = false,
            tags = listOf("Tap", "Eco", "Power Saver"),
            iconName = "TouchApp",
            commands = listOf(
                AodCommand("c1", SettingTarget.SECURE, "aod_switch", "1", "1", "Enable AOD service"),
                AodCommand("c2", SettingTarget.SECURE, "aod_display_mode", "0", "0", "Set display mode to Tap to Show")
            )
        )
    )
}
