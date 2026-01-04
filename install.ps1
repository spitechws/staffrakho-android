# Build and Install Release APK Script for PowerShell
# This script cleans, builds AAB, creates APKS with bundletool, and installs it

# Function to find Java executable
function Find-Java {
    # First, try if java is in PATH
    $javaInPath = Get-Command java -ErrorAction SilentlyContinue
    if ($javaInPath) {
        return $javaInPath.Path
    }
    
    # Common Java locations
    $possiblePaths = @(
        "$env:JAVA_HOME\bin\java.exe",
        "$env:ProgramFiles\Java\*\bin\java.exe",
        "$env:ProgramFiles(x86)\Java\*\bin\java.exe"
    )
    
    # Check each possible path
    foreach ($pathPattern in $possiblePaths) {
        $paths = Get-ChildItem -Path $pathPattern -ErrorAction SilentlyContinue
        if ($paths) {
            return $paths[0].FullName
        }
    }
    
    return $null
}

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

# Step 0: Stop Gradle daemons to release file locks
Write-Host "[0/5] Stopping Gradle daemons..." -ForegroundColor Gray
& .\gradlew.bat --stop 2>&1 | Out-Null
Start-Sleep -Seconds 2
Write-Host ""

# Step 1: Clean build (non-fatal - continue even if clean fails)
Write-Host "[1/5] Cleaning build..." -ForegroundColor Yellow
& .\gradlew.bat clean
if ($LASTEXITCODE -ne 0) {
    Write-Host "WARNING: Clean failed (some files may be locked). Continuing with build..." -ForegroundColor Yellow
    Write-Host "If you see build issues, try:" -ForegroundColor Yellow
    Write-Host "  - Closing Android Studio or other IDEs" -ForegroundColor Yellow
    Write-Host "  - Closing file explorer windows in the build directory" -ForegroundColor Yellow
    Write-Host "  - Stopping antivirus scanning temporarily" -ForegroundColor Yellow
    Write-Host ""
} else {
    Write-Host "Clean completed successfully!" -ForegroundColor Green
    Write-Host ""
}

# Step 2: Build release AAB
Write-Host "[2/5] Building release AAB..." -ForegroundColor Yellow
& .\gradlew.bat bundleRelease
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Build failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit $LASTEXITCODE
}
Write-Host "Build completed successfully!" -ForegroundColor Green
Write-Host ""

# Step 3: Build APKS using bundletool
Write-Host "[3/5] Building APKS from AAB..." -ForegroundColor Yellow

# Check for AAB file
$aabPath = "app\build\outputs\bundle\release\app-release.aab"
if (-not (Test-Path $aabPath)) {
    Write-Host "ERROR: AAB not found at $aabPath!" -ForegroundColor Red
    Write-Host "Please check the build output directory." -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

# Check for bundletool
$bundletoolPath = "bundletool.jar"
if (-not (Test-Path $bundletoolPath)) {
    Write-Host "ERROR: bundletool.jar not found in project root!" -ForegroundColor Red
    Write-Host "Please download bundletool.jar and place it in the project root." -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

# Find Java
$javaPath = Find-Java
if (-not $javaPath) {
    Write-Host "ERROR: Java not found!" -ForegroundColor Red
    Write-Host "Please install Java or set JAVA_HOME environment variable." -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

# Keystore configuration
$keystorePath = "C:\AndroidApps\android_playstore_files\staffrakho\keystore\keystore.jks"
$keyAlias = "apanajob"
$keystorePassword = "Meta@190712"
$keyPassword = "Meta@190712"
$apksOutput = "staffrakho.apks"

Write-Host "Using Java at: $javaPath" -ForegroundColor Gray
Write-Host "Using bundletool at: $bundletoolPath" -ForegroundColor Gray

# Remove existing APKS file if it exists
if (Test-Path $apksOutput) {
    Write-Host "Removing existing APKS file..." -ForegroundColor Gray
    Remove-Item $apksOutput -Force
}

Write-Host "Building APKS..." -ForegroundColor Gray

# Build APKS with bundletool
& $javaPath -jar $bundletoolPath build-apks `
    --bundle=$aabPath `
    --output=$apksOutput `
    --ks=$keystorePath `
    --ks-key-alias=$keyAlias `
    --ks-pass=pass:$keystorePassword `
    --key-pass=pass:$keyPassword `
    --mode=universal

if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: APKS build failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit $LASTEXITCODE
}
Write-Host "APKS built successfully!" -ForegroundColor Green
Write-Host ""

# Step 4: Install APKS using bundletool
Write-Host "[4/5] Installing APKS to device..." -ForegroundColor Yellow

if (-not (Test-Path $apksOutput)) {
    Write-Host "ERROR: APKS file not found at $apksOutput!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

# Find ADB for bundletool
$adbPath = Find-Adb
if (-not $adbPath) {
    Write-Host "ERROR: ADB not found!" -ForegroundColor Red
    Write-Host ""
    Write-Host "ADB (Android Debug Bridge) is required to install the APKS." -ForegroundColor Yellow
    Write-Host "Please do one of the following:" -ForegroundColor Yellow
    Write-Host "  1. Add ADB to your system PATH" -ForegroundColor Yellow
    Write-Host "  2. Set ANDROID_HOME environment variable to your Android SDK path" -ForegroundColor Yellow
    Write-Host "  3. Update local.properties with your SDK path" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "ADB is typically located at:" -ForegroundColor Yellow
    Write-Host "  %LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "You can manually install the APKS later from:" -ForegroundColor Yellow
    Write-Host "  $((Get-Item $apksOutput).FullName)" -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "Using ADB at: $adbPath" -ForegroundColor Gray
Write-Host "Installing APKS..." -ForegroundColor Gray
& $javaPath -jar $bundletoolPath install-apks --apks=$apksOutput --adb=$adbPath

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERROR: Installation failed!" -ForegroundColor Red
    Write-Host "Make sure:" -ForegroundColor Yellow
    Write-Host "  1. Device is connected via USB" -ForegroundColor Yellow
    Write-Host "  2. USB debugging is enabled on your device" -ForegroundColor Yellow
    Write-Host "  3. You have authorized the computer on your device" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "You can manually install the APKS later from:" -ForegroundColor Yellow
    Write-Host "  $((Get-Item $apksOutput).FullName)" -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit $LASTEXITCODE
}
Write-Host "Installation completed successfully!" -ForegroundColor Green
Write-Host ""

# Step 5: Show final AAB file path (for Play Store deployment)
Write-Host "[5/5] Final AAB file location (for Play Store):" -ForegroundColor Yellow
$aabFullPath = (Get-Item $aabPath).FullName
Write-Host "  $aabFullPath" -ForegroundColor Cyan
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "SUCCESS! Release APKS installed!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
