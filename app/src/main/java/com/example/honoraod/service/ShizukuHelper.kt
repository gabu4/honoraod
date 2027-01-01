package com.example.honoraod.service

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShizukuHelper {

    /**
     * Checks if Shizuku manager service is running and binder is alive.
     */
    fun isShizukuAvailable(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (e: Throwable) {
            false
        }
    }

    /**
     * Checks whether Shizuku permission has been granted to this app.
     */
    fun hasShizukuPermission(): Boolean {
        if (!isShizukuAvailable()) return false
        return try {
            if (Shizuku.isPreV11()) {
                false
            } else {
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            }
        } catch (e: Throwable) {
            false
        }
    }

    /**
     * Requests Shizuku permission.
     */
    fun requestShizukuPermission(requestCode: Int = 1001) {
        if (!isShizukuAvailable()) return
        try {
            Shizuku.requestPermission(requestCode)
        } catch (e: Throwable) {
            // Shizuku permission request failed
        }
    }

    /**
     * Executes a shell command via Shizuku binder process.
     */
    fun executeCommand(command: String): ShellResult {
        if (!hasShizukuPermission()) {
            return ShellResult(
                exitCode = -1,
                output = "",
                error = "Shizuku permission not granted or service unavailable"
            )
        }

        return try {
            val newProcessMethod = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            newProcessMethod.isAccessible = true

            val cmdArray = arrayOf("sh", "-c", command)
            val process = newProcessMethod.invoke(null, cmdArray, null, null) as Process

            val stdoutReader = BufferedReader(InputStreamReader(process.inputStream))
            val stderrReader = BufferedReader(InputStreamReader(process.errorStream))

            val stdoutBuilder = StringBuilder()
            var line: String?
            while (stdoutReader.readLine().also { line = it } != null) {
                stdoutBuilder.append(line).append("\n")
            }

            val stderrBuilder = StringBuilder()
            while (stderrReader.readLine().also { line = it } != null) {
                stderrBuilder.append(line).append("\n")
            }

            val exitCode = process.waitFor()
            ShellResult(
                exitCode = exitCode,
                output = stdoutBuilder.toString().trim(),
                error = stderrBuilder.toString().trim()
            )
        } catch (e: Throwable) {
            ShellResult(
                exitCode = -1,
                output = "",
                error = e.message ?: "Unknown Shizuku execution error"
            )
        }
    }
}

/**
 * Result output from a shell execution.
 */
data class ShellResult(
    val exitCode: Int,
    val output: String,
    val error: String
) {
    val isSuccess: Boolean
        get() = exitCode == 0
}
