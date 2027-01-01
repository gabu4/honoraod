package com.gabu4.honoraod.data.model

object AodSecureSettings {
    const val AOD_SWITCH = "aod_switch"
    const val DISPLAY_MODE = "aod_display_mode"
    const val START_HOUR = "aod_start_hour"
    const val START_MINUTE = "aod_start_minute"
    const val END_HOUR = "aod_end_hour"
    const val END_MINUTE = "aod_end_minute"
    const val FULL_SCREEN_MODE = "enable_full_screen_AOD"
    const val SHOW_NOTIFICATIONS = "aod_show_notice_switch"
}

enum class AodDisplayMode(val secureValue: Int) {
    INTELLIGENT(0),
    SCHEDULED(1),
    CONTINUOUS(2);

    companion object {
        fun fromSecureValue(value: Int?): AodDisplayMode? =
            entries.firstOrNull { it.secureValue == value }
    }
}

enum class AodAppearanceMode(val secureValue: Int) {
    PARTIAL(0),
    FULL_SCREEN(1),
    ADAPTIVE_PARTIAL(2);

    companion object {
        fun fromSecureValue(value: Int?): AodAppearanceMode? =
            entries.firstOrNull { it.secureValue == value }
    }
}

data class AodSettings(
    val isEnabled: Boolean? = null,
    val displayMode: AodDisplayMode? = null,
    val appearanceMode: AodAppearanceMode? = null,
    val showNotifications: Boolean? = null,
    val startHour: Int? = null,
    val startMinute: Int? = null,
    val endHour: Int? = null,
    val endMinute: Int? = null
) {
    companion object {
        fun fromSecureValues(valueFor: (String) -> String?): AodSettings = AodSettings(
            isEnabled = parseSwitch(valueFor(AodSecureSettings.AOD_SWITCH) ?: "0"),
            displayMode = AodDisplayMode.fromSecureValue(valueFor(AodSecureSettings.DISPLAY_MODE)?.toIntOrNull() ?: 0),
            appearanceMode = AodAppearanceMode.fromSecureValue(valueFor(AodSecureSettings.FULL_SCREEN_MODE)?.toIntOrNull() ?: 0),
            showNotifications = parseSwitch(valueFor(AodSecureSettings.SHOW_NOTIFICATIONS) ?: "0"),
            startHour = parseTimePart(valueFor(AodSecureSettings.START_HOUR), 0..23),
            startMinute = parseTimePart(valueFor(AodSecureSettings.START_MINUTE), 0..59),
            endHour = parseTimePart(valueFor(AodSecureSettings.END_HOUR), 0..23),
            endMinute = parseTimePart(valueFor(AodSecureSettings.END_MINUTE), 0..59)
        )

        private fun parseSwitch(value: String?): Boolean? = when (value?.toIntOrNull() ?: 0) {
            0 -> false
            1 -> true
            else -> null
        }

        private fun parseTimePart(value: String?, range: IntRange): Int? =
            value?.toIntOrNull()?.takeIf { it in range }
    }
}
