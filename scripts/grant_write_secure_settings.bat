@echo off
setlocal

set "PACKAGE_NAME=com.example.honoraod"
set "PERMISSION=android.permission.WRITE_SECURE_SETTINGS"

if not "%~2"=="" (
    echo Usage: %~nx0 [DEVICE_SERIAL]
    exit /b 2
)

where adb >nul 2>nul
if errorlevel 1 (
    echo ERROR: adb was not found. Add Android SDK Platform-Tools to PATH.
    exit /b 1
)

adb start-server
if errorlevel 1 exit /b 1

echo Connected ADB devices:
adb devices
if errorlevel 1 exit /b 1

echo.
echo Granting %PERMISSION% to %PACKAGE_NAME%...
if "%~1"=="" (
    adb shell pm grant %PACKAGE_NAME% %PERMISSION%
) else (
    adb -s "%~1" shell pm grant %PACKAGE_NAME% %PERMISSION%
)
if errorlevel 1 (
    echo ERROR: Permission grant failed. Check that the app is installed and the device is authorized.
    exit /b 1
)

echo Permission granted successfully.
