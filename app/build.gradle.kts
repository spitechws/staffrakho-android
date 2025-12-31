plugins {
    id ("com.android.application")
    id ("org.jetbrains.kotlin.android")
    id ("kotlin-kapt")
    id ("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.apanajob"
    // Updated to Android 15 (API 35) to comply with Google Play requirements
    compileSdk = 35

    defaultConfig {
        applicationId = "com.apanajob"
        minSdk = 24
        // Updated to target Android 15 (API 35) to comply with Google Play requirements
        targetSdk = 35
        versionCode = 25
        versionName = "1.025"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Explicitly include supported locales to prevent resource stripping
        resConfigs("en", "hi")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Ensure resources are not stripped in release builds
            isShrinkResources = false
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
    }


}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.inappmessaging.ktx)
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
    annotationProcessor(libs.compiler)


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
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth.ktx)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.play.services.auth)
    implementation (libs.firebase.messaging.ktx)

    // Meta SDK for install tracking
    implementation(libs.facebook.android)

}