# Build and Install Release APK Script for PowerShell
# This script cleans, builds, and installs the release APK

# Function to find ADB executable
function Find-Adb {
    # First, try if adb is in PATH
    $adbInPath = Get-Command adb -ErrorAction SilentlyContinue
    if ($adbInPath) {
        return $adbInPath.Path
    }
    
    # Try to read SDK path from local.properties
    $sdkPath = $null
    if (Test-Path "local.properties") {
        $localProps = Get-Content "local.properties" | Where-Object { $_ -match "^sdk\.dir=(.+)$" }
        if ($localProps) {
            $sdkPath = ($localProps -replace "^sdk\.dir=", "").Trim()
            # Unescape Windows path - handle both escaped and normal paths
            $sdkPath = $sdkPath -replace "C\\\\:", "C:"
            $sdkPath = $sdkPath -replace "\\\\", "\"
        }
    }
    
    # Common ADB locations
    $possiblePaths = @()
    
    if ($sdkPath) {
        $possiblePaths += "$sdkPath\platform-tools\adb.exe"
    }
    
    # Common Android SDK locations
    $commonSdkPaths = @(
        "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe",
        "$env:USERPROFILE\AppData\Local\Android\Sdk\platform-tools\adb.exe",
        "$env:ANDROID_HOME\platform-tools\adb.exe",
        "$env:ANDROID_SDK_ROOT\platform-tools\adb.exe"
    )
    
    $possiblePaths += $commonSdkPaths
    
    # Check each possible path
    foreach ($path in $possiblePaths) {
        if ($path -and (Test-Path $path)) {
            return $path
        }
    }
    
    return $null
}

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
$signedApkPath = "app\build\outputs\apk\release\app-release.apk"
$unsignedApkPath = "app\build\outputs\apk\release\app-release-unsigned.apk"

# Prefer signed APK, but check both
$apkPath = $null
if (Test-Path $signedApkPath) {
    $apkPath = $signedApkPath
    Write-Host "Found signed APK" -ForegroundColor Green
} elseif (Test-Path $unsignedApkPath) {
    Write-Host ""
    Write-Host "WARNING: Only unsigned APK found!" -ForegroundColor Yellow
    Write-Host "Unsigned APKs cannot be installed on devices." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "To install the APK, you need to:" -ForegroundColor Yellow
    Write-Host "  1. Configure signing in your build.gradle.kts" -ForegroundColor Yellow
    Write-Host "  2. Or manually sign the APK using jarsigner or apksigner" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Unsigned APK location:" -ForegroundColor Yellow
    Write-Host "  $((Get-Item $unsignedApkPath).FullName)" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Skipping installation. Build completed successfully!" -ForegroundColor Green
    Read-Host "Press Enter to exit"
    exit 0
} else {
    Write-Host "ERROR: APK not found!" -ForegroundColor Red
    Write-Host "Checked locations:" -ForegroundColor Yellow
    Write-Host "  - $signedApkPath" -ForegroundColor Yellow
    Write-Host "  - $unsignedApkPath" -ForegroundColor Yellow
    Write-Host "Please check the build output directory." -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

# Find ADB
$adbPath = Find-Adb
if (-not $adbPath) {
    Write-Host ""
    Write-Host "ERROR: ADB not found!" -ForegroundColor Red
    Write-Host ""
    Write-Host "ADB (Android Debug Bridge) is required to install the APK." -ForegroundColor Yellow
    Write-Host "Please do one of the following:" -ForegroundColor Yellow
    Write-Host "  1. Add ADB to your system PATH" -ForegroundColor Yellow
    Write-Host "  2. Set ANDROID_HOME environment variable to your Android SDK path" -ForegroundColor Yellow
    Write-Host "  3. Update local.properties with your SDK path" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "ADB is typically located at:" -ForegroundColor Yellow
    Write-Host "  %LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "You can manually install the APK later from:" -ForegroundColor Yellow
    Write-Host "  $((Get-Item $apkPath).FullName)" -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "Using ADB at: $adbPath" -ForegroundColor Gray

# Try to install with replace flag first
Write-Host "Installing APK..." -ForegroundColor Gray
$installOutput = & $adbPath install -r $apkPath 2>&1 | Out-String
$installResult = $LASTEXITCODE

# If installation failed due to signature mismatch, uninstall and retry
if ($installResult -ne 0) {
    if ($installOutput -match "INSTALL_FAILED_UPDATE_INCOMPATIBLE|signatures do not match") {
        Write-Host ""
        Write-Host "Signature mismatch detected. Uninstalling existing app..." -ForegroundColor Yellow
        & $adbPath uninstall com.apanajob | Out-Null
        if ($LASTEXITCODE -eq 0 -or $LASTEXITCODE -eq 1) {
            # Exit code 1 means app wasn't installed, which is fine
            Write-Host "Uninstalled successfully. Installing new version..." -ForegroundColor Green
            & $adbPath install $apkPath
            $installResult = $LASTEXITCODE
        } else {
            Write-Host "Failed to uninstall. Trying to install anyway..." -ForegroundColor Yellow
            & $adbPath install $apkPath
            $installResult = $LASTEXITCODE
        }
    }
}

if ($installResult -ne 0) {
    Write-Host ""
    Write-Host "ERROR: Installation failed!" -ForegroundColor Red
    Write-Host "Make sure:" -ForegroundColor Yellow
    Write-Host "  1. Device is connected via USB" -ForegroundColor Yellow
    Write-Host "  2. USB debugging is enabled on your device" -ForegroundColor Yellow
    Write-Host "  3. You have authorized the computer on your device" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "You can manually install the APK later from:" -ForegroundColor Yellow
    Write-Host "  $((Get-Item $apkPath).FullName)" -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit $installResult
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "SUCCESS! Release APK installed!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
