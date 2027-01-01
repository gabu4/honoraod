#!/usr/bin/env bash
set -euo pipefail

PACKAGE_NAME="com.example.honoraod"
PERMISSION="android.permission.WRITE_SECURE_SETTINGS"

if (( $# > 1 )); then
    echo "Usage: $0 [DEVICE_SERIAL]" >&2
    exit 2
fi

if ! command -v adb >/dev/null 2>&1; then
    echo "ERROR: adb was not found. Add Android SDK Platform-Tools to PATH." >&2
    exit 1
fi

adb start-server
echo "Connected ADB devices:"
adb devices

echo
echo "Granting ${PERMISSION} to ${PACKAGE_NAME}..."
if (( $# == 1 )); then
    adb -s "$1" shell pm grant "$PACKAGE_NAME" "$PERMISSION"
else
    adb shell pm grant "$PACKAGE_NAME" "$PERMISSION"
fi

echo "Permission granted successfully."
