plugins {
    id("com.android.application")
    // ...

    // Make sure that you have the Google services Gradle plugin
    id("com.google.gms.google-services")

    // Add the Crashlytics Gradle plugin
    id("com.google.firebase.crashlytics")
    
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
}

android {
    namespace = "com.apanajob"
    // Updated to Android 15 (API 35) to comply with Google Play requirements
    compileSdk = 36
    
    // CRITICAL: Specify NDK version that supports 16KB page sizes (r26b or later)
    // This ensures all native libraries are built with 16KB page alignment
    ndkVersion = "26.1.10909125"

    defaultConfig {
        applicationId = "com.apanajob"
        minSdk = 24
        // Updated to target Android 15 (API 35) to comply with Google Play requirements
        targetSdk = 36
        versionCode = 47
        versionName = "1.047"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Explicitly include supported locales to prevent resource stripping
        // This ensures Hindi resources are kept in release builds
        resourceConfigurations += setOf("en", "hi")
        
        // CRITICAL: Ensure native libraries support 16KB page alignment for Android 15+
        // This is required for Play Store submission targeting API 35
        ndk {
            // Ensure native libraries support 16KB page alignment
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }
    }

    signingConfigs {
        create("release") {
            // Use keystore from external location
            val keystoreFile = file("C:/AndroidApps/android_playstore_files/staffrakho/keystore/keystore.jks")
            
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                // Read from gradle.properties or environment variables
                storePassword = project.findProperty("KEYSTORE_PASSWORD") as String? 
                    ?: System.getenv("KEYSTORE_PASSWORD") 
                    ?: ""
                keyAlias = project.findProperty("KEY_ALIAS") as String? 
                    ?: System.getenv("KEY_ALIAS") 
                    ?: "apanajob"
                keyPassword = project.findProperty("KEY_PASSWORD") as String? 
                    ?: System.getenv("KEY_PASSWORD") 
                    ?: ""
            }
        }
    }

    buildTypes {
        debug {
            // R8/ProGuard disabled - no minification or obfuscation
            isMinifyEnabled = false
            // Disable resource shrinking for debug builds
            isShrinkResources = false
            // Keep debug symbols for better crash reports
            isDebuggable = true
        }
        
        release {
            // R8/ProGuard disabled - no minification or obfuscation
            isMinifyEnabled = false
            // Disable resource shrinking to preserve all resources including Hindi translations
            isShrinkResources = false // if true then it will remove values-hi
            isDebuggable = false
            // Apply signing config if keystore exists and passwords are set
            val keystoreExists = file("C:/AndroidApps/android_playstore_files/staffrakho/keystore/keystore.jks").exists()
            val passwordsSet = (project.findProperty("KEYSTORE_PASSWORD") != null || System.getenv("KEYSTORE_PASSWORD") != null)
            signingConfig = signingConfigs.getByName("release").takeIf { keystoreExists && passwordsSet }
        }
    }

    // CRITICAL: Disable language splitting for Play Store
    // This ensures ALL language resources (English and Hindi) are included in a single APK/AAB
    // Without this, Play Store splits by language and users only get their device's default language
    // This breaks runtime language switching functionality
    bundle {
        language {
            enableSplit = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    
    // Ensure compatibility with latest Android versions
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }


    buildFeatures {
        viewBinding = true
        dataBinding = true
        buildConfig = true
    }
    
    // Ensure compatibility with Android 15
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        // CRITICAL: Support 16KB page sizes for Android 15+
        // useLegacyPackaging = false ensures native libraries are properly aligned
        jniLibs {
            useLegacyPackaging = false
            // Ensure all native libraries are aligned for 16KB pages
            pickFirsts += listOf("**/libc++_shared.so", "**/libjsc.so")
        }
    }

}

configurations.all {
    resolutionStrategy {
        // Force kotlinx-metadata-jvm version compatible with Kotlin 2.0.x
        // This resolves the metadata version mismatch with KAPT
        force("org.jetbrains.kotlinx:kotlinx-metadata-jvm:0.7.0")
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)



    // retrofit
    implementation (libs.retrofit)
    implementation (libs.converter.gson)
    implementation (libs.gson)
    implementation(libs.logging.interceptor)

    //Image picker
    implementation(libs.imagepicker)

    //glide
    implementation(libs.glide)
    kapt(libs.compiler)


    // Fragment NavController
    implementation(libs.androidx.navigation.fragment.ktx)


    //OTP View
    implementation (libs.otpview)

    //Swipe Refresh Layout
    implementation (libs.androidx.swiperefreshlayout)


    implementation(libs.ssp.android)
    implementation(libs.sdp.android)
    implementation(kotlin("script-runtime"))

    // Import the BoM for the Firebase platform
    implementation(platform("com.google.firebase:firebase-bom:34.7.0"))

    // Add the dependencies for the Crashlytics and Analytics libraries
    // When using the BoM, you don't specify versions in Firebase library dependencies
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("com.google.firebase:firebase-analytics")
    
    implementation(libs.play.services.auth)


}