# Meta SDK Integration Guide

## Overview
This document describes the Meta (Facebook) SDK integration for app install tracking. Meta requires SDK integration to allow install objective ads in their advertising platform.

## Integration Date
- **Initial Integration**: December 2024
- **SDK Version**: 17.0.0
- **Purpose**: Enable Meta Install Objective Ads

## Prerequisites
1. Meta Business Manager account
2. Facebook App created in Meta Business Manager
3. App ID and Client Token from Facebook App settings

## Configuration Steps

### 1. Get Facebook App Credentials

1. Go to [Meta Business Manager](https://business.facebook.com/)
2. Navigate to **Settings** → **Business Settings**
3. Select **Apps** from the left menu
4. Create a new app or select existing app
5. Go to **Settings** → **Basic**
6. Copy the following:
   - **App ID** (e.g., `1234567890123456`)
   - **Client Token** (found in App Settings → Basic)

### 2. Update App Configuration

#### Update `strings.xml`
Replace placeholders in `app/src/main/res/values/strings.xml`:
```xml
<string name="facebook_app_id">YOUR_FACEBOOK_APP_ID</string>
<string name="facebook_client_token">YOUR_FACEBOOK_CLIENT_TOKEN</string>
```

**Important**: Replace `YOUR_FACEBOOK_APP_ID` and `YOUR_FACEBOOK_CLIENT_TOKEN` with actual values from Meta Business Manager.

## Implementation Details

### Files Modified

1. **`gradle/libs.versions.toml`**
   - Added `facebookAndroid = "17.0.0"` version
   - Added `facebook-android` library dependency

2. **`app/build.gradle.kts`**
   - Added Meta SDK dependency: `implementation(libs.facebook.android)`

3. **`app/src/main/res/values/strings.xml`**
   - Added `facebook_app_id` string resource
   - Added `facebook_client_token` string resource

4. **`app/src/main/AndroidManifest.xml`**
   - Added Meta SDK meta-data tags:
     - `com.facebook.sdk.ApplicationId`
     - `com.facebook.sdk.ClientToken`
     - `com.facebook.sdk.AutoLogAppEventsEnabled` (set to `false` for manual control)

5. **`app/src/main/java/com/apanajob/view/BaseApplication.kt`**
   - Initialized Facebook SDK in `onCreate()`
   - Enabled automatic event logging with `AppEventsLogger.activateApp()`

6. **`app/proguard-rules.pro`**
   - Added ProGuard rules to prevent obfuscation of Meta SDK classes

### SDK Initialization Flow

```kotlin
override fun onCreate() {
    super.onCreate()
    
    // Initialize Meta SDK
    FacebookSdk.sdkInitialize(applicationContext)
    FacebookSdk.setAutoInitEnabled(true)
    FacebookSdk.fullyInitialize()
    
    // Enable automatic event logging for app installs
    AppEventsLogger.activateApp(this)
}
```

## How It Works

### Automatic Install Tracking
- When the app is first launched, `AppEventsLogger.activateApp()` automatically logs an app install event
- Meta SDK tracks this event and reports it to Meta's servers
- This enables Meta to attribute app installs to your ad campaigns

### Event Tracking
The SDK automatically tracks:
- **App Installs**: When user first opens the app
- **App Activations**: When app is opened
- **App Sessions**: User engagement metrics

**Note**: `AutoLogAppEventsEnabled` is set to `false` in AndroidManifest.xml. This means automatic event logging is disabled, and events must be logged manually using `AppEventsLogger`. The `AppEventsLogger.activateApp()` call in BaseApplication still works for install tracking.

## Verification Steps

### 1. Test Installation
1. Build and install the app on a test device
2. Open the app for the first time
3. Check Meta Events Manager for install events (may take a few minutes to appear)

### 2. Verify in Meta Business Manager
1. Go to **Events Manager** in Meta Business Manager
2. Select your app
3. Check for "App Install" events
4. Verify events are being received

### 3. Test Ad Campaign
1. Create a new ad campaign in Meta Ads Manager
2. Select **App Promotion** objective
3. Choose **App Installs** as the optimization goal
4. The app should now be available for selection

## Troubleshooting

### Issue: Events not showing in Events Manager
**Solution**:
- Verify App ID and Client Token are correct
- Check internet connectivity
- Wait 15-30 minutes for events to appear
- Ensure app is properly signed (release builds)

### Issue: SDK initialization errors
**Solution**:
- Verify all dependencies are synced
- Clean and rebuild project
- Check AndroidManifest.xml for correct meta-data tags

### Issue: ProGuard obfuscation errors
**Solution**:
- Ensure ProGuard rules are added (already included)
- Verify `isMinifyEnabled = false` in build.gradle.kts (currently disabled)

## Privacy & Compliance

### Data Collection
Meta SDK collects:
- App install events
- App usage statistics
- Device information (for attribution)

### Privacy Policy
Ensure your app's privacy policy mentions:
- Data sharing with Meta/Facebook
- Purpose of data collection (advertising attribution)
- User rights regarding data collection

## Additional Features (Future Enhancements)

### Custom Event Tracking
You can track custom events beyond installs:

```kotlin
val logger = AppEventsLogger.newLogger(context)
logger.logEvent("custom_event_name", parameters)
```

### Purchase Events
Track in-app purchases:
```kotlin
val parameters = Bundle().apply {
    putString(AppEventsConstants.EVENT_PARAM_CURRENCY, "USD")
    putDouble(AppEventsConstants.EVENT_PARAM_VALUE_TO_SUM, 9.99)
}
logger.logPurchase(BigDecimal("9.99"), Currency.getInstance("USD"), parameters)
```

### User Properties
Set user properties for better targeting:
```kotlin
AppEventsLogger.setUserData("email", "user@example.com")
```

## Maintenance

### SDK Updates
- Check for SDK updates regularly
- Update version in `libs.versions.toml`
- Test thoroughly after updates

### Monitoring
- Regularly check Events Manager for event delivery
- Monitor ad campaign performance
- Review any error logs in Meta Business Manager

## Related Documentation
- [Meta SDK for Android Documentation](https://developers.facebook.com/docs/android)
- [App Events API Reference](https://developers.facebook.com/docs/app-events)
- [Meta Business Manager Help](https://www.facebook.com/business/help)

## Changelog

### December 2024 - Initial Integration
- ✅ Added Meta SDK dependency (v17.0.0)
- ✅ Configured AndroidManifest.xml with App ID and Client Token
- ✅ Added `AutoLogAppEventsEnabled` meta-data (set to `false` for manual control)
- ✅ Initialized SDK in BaseApplication
- ✅ Added ProGuard rules
- ✅ Enabled automatic install tracking via `AppEventsLogger.activateApp()`

---

**Last Updated**: December 2024
**Maintained By**: Development Team
**Status**: ✅ Active

