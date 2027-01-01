package com.gabu4.honoraod

import com.gabu4.honoraod.data.model.AodAppearanceMode
import com.gabu4.honoraod.data.model.AodDisplayMode
import com.gabu4.honoraod.data.model.AodSecureSettings
import com.gabu4.honoraod.data.model.AodSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AodSettingsTest {

    @Test
    fun parsesKnownSecureSettingValues() {
        val values = mapOf(
            AodSecureSettings.AOD_SWITCH to "1",
            AodSecureSettings.DISPLAY_MODE to "1",
            AodSecureSettings.START_HOUR to "22",
            AodSecureSettings.START_MINUTE to "15",
            AodSecureSettings.END_HOUR to "6",
            AodSecureSettings.END_MINUTE to "45",
            AodSecureSettings.FULL_SCREEN_MODE to "2",
            AodSecureSettings.SHOW_NOTIFICATIONS to "0"
        )

        val settings = AodSettings.fromSecureValues(values::get)

        assertEquals(true, settings.isEnabled)
        assertEquals(AodDisplayMode.SCHEDULED, settings.displayMode)
        assertEquals(AodAppearanceMode.ADAPTIVE_PARTIAL, settings.appearanceMode)
        assertEquals(false, settings.showNotifications)
        assertEquals(22, settings.startHour)
        assertEquals(15, settings.startMinute)
        assertEquals(6, settings.endHour)
        assertEquals(45, settings.endMinute)
    }

    @Test
    fun missingNonTimeSecureValuesDefaultToZeroWhileTimesRemainUnset() {
        val settings = AodSettings.fromSecureValues { null }

        assertEquals(false, settings.isEnabled)
        assertEquals(AodDisplayMode.INTELLIGENT, settings.displayMode)
        assertEquals(AodAppearanceMode.PARTIAL, settings.appearanceMode)
        assertEquals(false, settings.showNotifications)
        assertNull(settings.startHour)
        assertNull(settings.startMinute)
        assertNull(settings.endHour)
        assertNull(settings.endMinute)
    }

    @Test
    fun unreadableNonTimeSecureValuesDefaultToZero() {
        val settings = AodSettings.fromSecureValues { "unreadable" }

        assertEquals(false, settings.isEnabled)
        assertEquals(AodDisplayMode.INTELLIGENT, settings.displayMode)
        assertEquals(AodAppearanceMode.PARTIAL, settings.appearanceMode)
        assertEquals(false, settings.showNotifications)
        assertNull(settings.startHour)
        assertNull(settings.startMinute)
        assertNull(settings.endHour)
        assertNull(settings.endMinute)
    }

    @Test
    fun unsupportedSecureValuesRemainUnknown() {
        val values = mapOf(
            AodSecureSettings.AOD_SWITCH to "2",
            AodSecureSettings.DISPLAY_MODE to "99",
            AodSecureSettings.FULL_SCREEN_MODE to "99",
            AodSecureSettings.SHOW_NOTIFICATIONS to "2"
        )

        val settings = AodSettings.fromSecureValues(values::get)

        assertNull(settings.isEnabled)
        assertNull(settings.displayMode)
        assertNull(settings.appearanceMode)
        assertNull(settings.showNotifications)
    }
}
