package com.example.honoraod.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector

object PresetIconHelper {
    fun getIconForName(iconName: String): ImageVector {
        return when (iconName) {
            "Schedule" -> Icons.Rounded.Schedule
            "AccessTime" -> Icons.Rounded.AccessTime
            "TouchApp" -> Icons.Rounded.TouchApp
            "Tune" -> Icons.Rounded.Tune
            else -> Icons.Rounded.Tune
        }
    }
}
