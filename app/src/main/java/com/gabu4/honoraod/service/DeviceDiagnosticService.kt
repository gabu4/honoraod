package com.gabu4.honoraod.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.gabu4.honoraod.R
import com.gabu4.honoraod.data.model.CompatibilityStatus
import com.gabu4.honoraod.data.model.DeviceDiagnosticResult
import com.gabu4.honoraod.data.model.DeviceInfo
import com.gabu4.honoraod.data.model.PermissionStatus

class DeviceDiagnosticService(private val context: Context) {

    private val commandExecutionService = CommandExecutionService(context)

    /**
     * Performs a complete diagnostic check of the host device hardware, MagicOS properties,
     * and permission status.
     */
    fun runDiagnostics(): DeviceDiagnosticResult {
        val deviceInfo = gatherDeviceInfo()
        val permissionStatus = checkPermissions()
        val compatibilityStatus = determineCompatibility(deviceInfo, permissionStatus)

        val missingPermissions = mutableListOf<String>()
        if (!permissionStatus.hasWriteSecureSettings) {
            missingPermissions.add("android.permission.WRITE_SECURE_SETTINGS")
        }
        val recommendations = mutableListOf<String>()
        if (!permissionStatus.hasAnyExecutionMethod) {
            recommendations.add(context.getString(R.string.diag_rec_grant_adb, context.packageName))
            recommendations.add(context.getString(R.string.diag_rec_shizuku))
            recommendations.add(context.getString(R.string.diag_rec_root))
        } else if (!permissionStatus.hasWriteSecureSettings && permissionStatus.canExecuteViaShizuku) {
            recommendations.add(context.getString(R.string.diag_rec_shizuku_active))
        } else if (permissionStatus.hasWriteSecureSettings) {
            recommendations.add(context.getString(R.string.diag_rec_settings_api))
        }

        if (!deviceInfo.isHonor400or600Series) {
            if (deviceInfo.isHonorDevice) {
                recommendations.add(context.getString(R.string.diag_rec_honor_device, deviceInfo.model))
            } else {
                recommendations.add(context.getString(R.string.diag_rec_non_honor, deviceInfo.manufacturer, deviceInfo.model))
            }
        }

        val summaryMessage = when (compatibilityStatus) {
            CompatibilityStatus.FULLY_SUPPORTED -> context.getString(
                R.string.diag_summary_fully_supported,
                if (deviceInfo.isHonor400or600Series) "400/600 series" else "device"
            )
            CompatibilityStatus.PARTIALLY_SUPPORTED_NEED_PERMISSIONS -> context.getString(R.string.diag_summary_permissions)
            CompatibilityStatus.PARTIALLY_SUPPORTED_OTHER_HONOR -> context.getString(
                R.string.diag_summary_honor,
                deviceInfo.model
            )
            CompatibilityStatus.UNSUPPORTED_NON_HONOR -> context.getString(
                R.string.diag_summary_non_honor,
                deviceInfo.manufacturer,
                deviceInfo.model
            )
        }

        return DeviceDiagnosticResult(
            deviceInfo = deviceInfo,
            permissionStatus = permissionStatus,
            compatibilityStatus = compatibilityStatus,
            summaryMessage = summaryMessage,
            recommendations = recommendations,
            missingPermissions = missingPermissions
        )
    }

    /**
     * Inspects device manufacturer, model, and system properties to build [DeviceInfo].
     */
    fun gatherDeviceInfo(): DeviceInfo {
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val model = Build.MODEL.orEmpty()
        val device = Build.DEVICE.orEmpty()
        val brand = Build.BRAND.orEmpty()

        val magicOsVersion = getSystemProperty("ro.build.version.magic")
            ?: getSystemProperty("ro.honor.build.version")
            ?: getMagicOsFromDisplayId()

        val emuiVersion = getSystemProperty("ro.build.version.emui")

        val isHonorDevice = isHonorManufacturer(manufacturer, brand)

        val isHonor400 = isHonor400Series(model, device)
        val isHonor600 = isHonor600Series(model, device)
        val isHonor400or600 = isHonor400 || isHonor600

        return DeviceInfo(
            manufacturer = manufacturer,
            model = model,
            device = device,
            brand = brand,
            magicOsVersion = magicOsVersion,
            emuiVersion = emuiVersion,
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            sdkInt = Build.VERSION.SDK_INT,
            isHonorDevice = isHonorDevice,
            isHonor400Series = isHonor400,
            isHonor600Series = isHonor600,
            isHonor400or600Series = isHonor400or600
        )
    }

    /**
     * Checks current status of all execution permissions.
     */
    fun checkPermissions(): PermissionStatus {
        val hasWriteSecureSettings = context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
        val isShizukuAvailable = ShizukuHelper.isShizukuAvailable()
        val isShizukuPermissionGranted = ShizukuHelper.hasShizukuPermission()
        val isRootAvailable = commandExecutionService.isRootAvailable()

        return PermissionStatus(
            hasWriteSecureSettings = hasWriteSecureSettings,
            isShizukuAvailable = isShizukuAvailable,
            isShizukuPermissionGranted = isShizukuPermissionGranted,
            isRootAvailable = isRootAvailable
        )
    }

    private fun determineCompatibility(
        deviceInfo: DeviceInfo,
        permissionStatus: PermissionStatus
    ): CompatibilityStatus {
        val hasExecutionAccess = permissionStatus.hasAnyExecutionMethod

        return when {
            deviceInfo.isHonor400or600Series -> {
                if (hasExecutionAccess) CompatibilityStatus.FULLY_SUPPORTED
                else CompatibilityStatus.PARTIALLY_SUPPORTED_NEED_PERMISSIONS
            }
            deviceInfo.isHonorDevice -> {
                if (hasExecutionAccess) CompatibilityStatus.PARTIALLY_SUPPORTED_OTHER_HONOR
                else CompatibilityStatus.PARTIALLY_SUPPORTED_NEED_PERMISSIONS
            }
            else -> CompatibilityStatus.UNSUPPORTED_NON_HONOR
        }
    }

    private fun isHonorManufacturer(manufacturer: String, brand: String): Boolean {
        val m = manufacturer.uppercase()
        val b = brand.uppercase()
        return m.contains("HONOR") || b.contains("HONOR") || m.contains("HUAWEI") || b.contains("HUAWEI")
    }

    private fun isHonor400Series(model: String, device: String): Boolean {
        val m = model.uppercase()
        val d = device.uppercase()
        // Models like Honor 400, 400 Pro, 400 Lite, 400 GT, HN-400, MAA-..., ELN-..., etc.
        val prefixes = listOf("HN-", "MAA-", "ELN-", "FCP-")
        val keywords = listOf("400", "HONOR 400", "HONOR400")
        return keywords.any { m.contains(it) || d.contains(it) } || prefixes.any { m.startsWith(it) || d.startsWith(it) }
    }

    private fun isHonor600Series(model: String, device: String): Boolean {
        val m = model.uppercase()
        val d = device.uppercase()
        // Models like Honor 600, 600 Pro, 600 Lite, PN-..., etc.
        val prefixes = listOf("PN-", "PNT-", "VNE-")
        val keywords = listOf("600", "HONOR 600", "HONOR600")
        return keywords.any { m.contains(it) || d.contains(it) } || prefixes.any { m.startsWith(it) || d.startsWith(it) }
    }

    private fun getMagicOsFromDisplayId(): String? {
        val displayId = Build.DISPLAY
        return if (!displayId.isNullOrBlank() && (displayId.contains("Magic", ignoreCase = true) || displayId.contains("MagicOS", ignoreCase = true))) {
            displayId
        } else {
            null
        }
    }

    @android.annotation.SuppressLint("PrivateApi")
    private fun getSystemProperty(key: String): String? {
        return try {
            val systemPropertiesClass = Class.forName("android.os.SystemProperties")
            val getMethod = systemPropertiesClass.getMethod("get", String::class.java)
            val result = getMethod.invoke(null, key) as? String
            result.takeIf { !it.isNullOrBlank() }
        } catch (e: Throwable) {
            commandExecutionService.executeRawShell("getprop $key").output.takeIf { it.isNotBlank() }
        }
    }
}
