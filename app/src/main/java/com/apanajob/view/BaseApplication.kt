package com.apanajob.view

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import com.apanajob.BuildConfig
import com.apanajob.utility.SessionManager
import com.facebook.FacebookSdk
import com.facebook.LoggingBehavior
import com.facebook.appevents.AppEventsLogger
import java.util.Locale

class BaseApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Meta SDK (without auto-logging events)
        FacebookSdk.sdkInitialize(applicationContext)
        FacebookSdk.setAutoInitEnabled(true)
        FacebookSdk.fullyInitialize()
        
        // Enable debug logs only in debug builds
        enableDebugLogging()
        
        // Check if user has given consent for event tracking
        checkAndEnableMetaSdkEventLogging()
    }

    /**
     * Enable debug logs for Meta SDK (only in debug builds)
     * This helps verify App Event usage from the client side
     * Debug logs contain detailed requests and JSON responses
     */
    private fun enableDebugLogging() {
        if (BuildConfig.DEBUG) {
            try {
                FacebookSdk.setIsDebugEnabled(true)
                FacebookSdk.addLoggingBehavior(LoggingBehavior.APP_EVENTS)
            } catch (e: Exception) {
                // Handle any errors silently
                e.printStackTrace()
            }
        }
    }

    /**
     * Check if user has given consent and enable Meta SDK event logging accordingly
     * This method is called on app start and can be called after user provides consent
     */
    private fun checkAndEnableMetaSdkEventLogging() {
        val sessionManager = SessionManager(applicationContext)
        if (sessionManager.isMetaSdkConsentGiven()) {
            // User has given consent, enable automatic event logging
            enableMetaSdkEventLogging()
        } else {
            // User hasn't given consent yet, keep auto-logging disabled
            // It will be enabled when enableMetaSdkEventLogging() is called after consent
        }
    }

    /**
     * Enable Meta SDK automatic event logging
     * Call this method after user provides consent (e.g., after registration/login)
     */
    fun enableMetaSdkEventLogging() {
        try {
            // Enable automatic event logging
            FacebookSdk.setAutoLogAppEventsEnabled(true)
            
            // Activate app to log install event (if not already logged)
            AppEventsLogger.activateApp(this)
            
            // Save consent status
            val sessionManager = SessionManager(applicationContext)
            sessionManager.setMetaSdkConsentGiven(true)
        } catch (e: Exception) {
            // Handle any errors silently
            e.printStackTrace()
        }
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(updateBaseContextLocale(base))
    }

    private fun updateBaseContextLocale(context: Context): Context {
        val sessionManager = SessionManager(context)
        
        // First try to get locale code directly (more reliable)
        var localeCode = sessionManager.getLocaleCode()
        
        // Fallback: if locale code not set, try to get from language string
        // This handles migration from old version
        if (localeCode == "en" || localeCode.isEmpty()) {
            val language = sessionManager.getLanguage()
            localeCode = when {
                language.contains("English", ignoreCase = true) || language == "English" -> "en"
                language.contains("Hindi", ignoreCase = true) || language.contains("हिन्", ignoreCase = true) -> "hi"
                else -> "en" // default to English
            }
            // Save the locale code for future use
            if (localeCode != "en" || language != "English") {
                sessionManager.setLocaleCode(localeCode)
            }
        }
        
        val locale = Locale(localeCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}