// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Updated to AGP 8.4.0+ for full 16KB page size support (required for Android 15+)
    id("com.android.application") version "8.4.0" apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    id ("com.android.library") version "7.4.2" apply false
    
    // Make sure that you have the Google services Gradle plugin 4.4.1+ dependency
    id("com.google.gms.google-services") version "4.4.4" apply false

    // Add the dependency for the Crashlytics Gradle plugin
    id("com.google.firebase.crashlytics") version "3.0.6" apply false
}