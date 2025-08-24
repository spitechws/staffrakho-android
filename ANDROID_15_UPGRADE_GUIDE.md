# Android 15 (API 35) Upgrade Guide

## Overview
This document outlines the changes made to upgrade your app to target Android 15 (API 35) to comply with Google Play Store requirements.

## What Was Changed

### 1. **build.gradle.kts Updates**
- **targetSdk**: Updated from 34 to 35 (Android 14 → Android 15)
- **versionCode**: Incremented from 17 to 18
- **versionName**: Updated from "1.014" to "1.015"
- **compileSdk**: Already at 35 (no change needed)

### 2. **Configuration Updates**
- Added packaging exclusions for better compatibility
- Added lint configuration for smoother builds
- Added comments explaining the API level changes

## Why This Update is Required

Google Play Store requires all apps to target an API level within 1 year of the latest Android release. From August 31, 2025, apps targeting Android 14 (API 34) will not be able to receive updates.

## What This Means for Your App

### ✅ **Benefits**
- **Continued Updates**: You can continue releasing app updates
- **Latest Features**: Access to Android 15 features and improvements
- **Security**: Latest security patches and improvements
- **Performance**: Better performance optimizations

### ⚠️ **Considerations**
- **Testing Required**: Test thoroughly on Android 15 devices/emulators
- **Potential Issues**: Some deprecated APIs might need updates
- **User Experience**: Ensure app works smoothly on latest Android versions

## Next Steps

### 1. **Test Your App**
```bash
# Clean and rebuild your project
./gradlew clean
./gradlew build
```

### 2. **Test on Android 15**
- Use Android Studio's AVD Manager to create Android 15 emulator
- Test all major app functionality
- Check for any crashes or UI issues

### 3. **Check for Deprecations**
- Look for any deprecation warnings in your build output
- Update any deprecated API calls if necessary

### 4. **Update Dependencies** (if needed)
- Check if any of your dependencies have Android 15 specific updates
- Update to latest stable versions

### 5. **Build and Test Release Version**
```bash
# Build release APK
./gradlew assembleRelease

# Test the release APK thoroughly
```

## Potential Issues to Watch For

### 1. **Permission Changes**
- Android 15 might have new permission requirements
- Check if your app needs additional permissions

### 2. **API Deprecations**
- Some older APIs might be deprecated
- Check build warnings for any deprecated usage

### 3. **UI/UX Changes**
- Material Design updates might affect your app's appearance
- Test on different screen sizes and orientations

## Verification Checklist

- [ ] App builds successfully with new targetSdk
- [ ] App runs without crashes on Android 15 emulator
- [ ] All major features work correctly
- [ ] UI displays properly on different screen sizes
- [ ] No deprecation warnings in build output
- [ ] Release build creates successfully
- [ ] App passes basic functionality tests

## Rollback Plan

If you encounter issues, you can temporarily rollback by:
1. Reverting the targetSdk to 34
2. Reverting versionCode and versionName
3. Investigating and fixing the specific issues
4. Re-applying the upgrade

## Support

If you encounter any issues during the upgrade:
1. Check the Android 15 migration guide: https://developer.android.com/about/versions/15
2. Review the build output for specific error messages
3. Test on different Android versions to isolate issues

## Timeline

- **Deadline**: August 31, 2025
- **Recommended**: Complete testing by August 15, 2025
- **Buffer**: 2 weeks for any issues and fixes

---

**Note**: This upgrade is mandatory for continued Google Play Store support. Plan accordingly and test thoroughly.
