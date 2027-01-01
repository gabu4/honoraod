package com.example.honoraod.data.model

/**
 * Detailed hardware and system information of the device.
 */
data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val device: String,
    val brand: String,
    val magicOsVersion: String? = null,
    val emuiVersion: String? = null,
    val androidVersion: String,
    val sdkInt: Int,
    val isHonorDevice: Boolean,
    val isHonor400Series: Boolean,
    val isHonor600Series: Boolean,
    val isHonor400or600Series: Boolean
)

/**
 * Status of system permissions and privileged execution methods.
 */
data class PermissionStatus(
    val hasWriteSecureSettings: Boolean,
    val isShizukuAvailable: Boolean,
    val isShizukuPermissionGranted: Boolean,
    val isRootAvailable: Boolean
) {
    val canExecuteViaSettingsApi: Boolean
        get() = hasWriteSecureSettings

    val canExecuteViaShizuku: Boolean
        get() = isShizukuAvailable && isShizukuPermissionGranted

    val hasAnyExecutionMethod: Boolean
        get() = canExecuteViaSettingsApi || canExecuteViaShizuku || isRootAvailable
}

/**
 * Compatibility rating for Honor AOD customization features.
 */
enum class CompatibilityStatus {
    FULLY_SUPPORTED,
    PARTIALLY_SUPPORTED_NEED_PERMISSIONS,
    PARTIALLY_SUPPORTED_OTHER_HONOR,
    UNSUPPORTED_NON_HONOR
}

/**
 * Aggregated diagnostic report returned by [DeviceDiagnosticService].
 */
data class DeviceDiagnosticResult(
    val deviceInfo: DeviceInfo,
    val permissionStatus: PermissionStatus,
    val compatibilityStatus: CompatibilityStatus,
    val summaryMessage: String,
    val recommendations: List<String>,
    val missingPermissions: List<String>,
    val timestamp: Long = System.currentTimeMillis()
)
