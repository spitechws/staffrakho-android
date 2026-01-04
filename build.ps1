# Build and Install Release APK Script for PowerShell
# This script cleans, builds, and installs the release APK
# Assumes adb is in PATH or accessible directly

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Release Build and Install" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/3] Cleaning build..." -ForegroundColor Yellow
& .\gradlew.bat clean
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Clean failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit $LASTEXITCODE
}
Write-Host "Clean completed successfully!" -ForegroundColor Green
Write-Host ""

Write-Host "[2/3] Building release APK..." -ForegroundColor Yellow
& .\gradlew.bat assembleRelease
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Build failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit $LASTEXITCODE
}
Write-Host "Build completed successfully!" -ForegroundColor Green
Write-Host ""

Write-Host "[3/3] Installing APK to device..." -ForegroundColor Yellow
$apkPath = "app\build\outputs\apk\release\app-release.apk"

# Check if APK exists, if not try unsigned version
if (-not (Test-Path $apkPath)) {
    $apkPath = "app\build\outputs\apk\release\app-release-unsigned.apk"
}

if (-not (Test-Path $apkPath)) {
    Write-Host "ERROR: APK not found at $apkPath!" -ForegroundColor Red
    Write-Host "Please check the build output directory." -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

# Use adb directly (assumes it's in PATH)
adb install -r $apkPath
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERROR: Installation failed!" -ForegroundColor Red
    Write-Host "Make sure:" -ForegroundColor Yellow
    Write-Host "  1. Device is connected via USB" -ForegroundColor Yellow
    Write-Host "  2. USB debugging is enabled on your device" -ForegroundColor Yellow
    Write-Host "  3. You have authorized the computer on your device" -ForegroundColor Yellow
    Write-Host "  4. ADB is in your PATH" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "You can manually install the APK later from:" -ForegroundColor Yellow
    Write-Host "  $apkPath" -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit $LASTEXITCODE
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "SUCCESS! Release APK installed!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Read-Host "Press Enter to exit"

