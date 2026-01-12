package com.apanajob.view

import android.app.Application
import android.content.Context
import com.apanajob.BuildConfig
import com.apanajob.utility.LocaleHelper
import com.apanajob.utility.SessionManager

class BaseApplication : Application() {

    override fun onCreate() {
        super.onCreate()
    }

    /**
     * Enable Facebook SDK automatic event logging after user consent
     * Call this method after the end-user provides consent to fulfill legal obligations
     */

    /**
     * Apply locale in Application context - ensures locale is set before any activity starts.
     * Uses the same LocaleHelper.applyLocale() method for consistency.
     */
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(updateBaseContextLocale(base))
    }

    private fun updateBaseContextLocale(context: Context): Context {
        val sessionManager = SessionManager(context)
        
        // First try to get locale code directly (more reliable)
        var localeCode = sessionManager.getLocaleCode()
        
        // Fallback: if locale code not set, try to get from language string
        // This handles migration from old version
        if (localeCode.isEmpty() || localeCode == "en") {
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
        
        // Use LocaleHelper.applyLocale() for consistency and production-ready implementation
        return LocaleHelper.applyLocale(context, localeCode)
    }
}