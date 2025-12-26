package com.apanajob.view

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import com.apanajob.utility.SessionManager
import com.facebook.FacebookSdk
import com.facebook.appevents.AppEventsLogger
import java.util.Locale

class BaseApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Meta SDK
        FacebookSdk.sdkInitialize(applicationContext)
        FacebookSdk.setAutoInitEnabled(true)
        FacebookSdk.fullyInitialize()
        
        // Enable automatic event logging for app installs
        AppEventsLogger.activateApp(this)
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