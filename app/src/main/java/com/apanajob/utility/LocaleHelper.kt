package com.apanajob.utility

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import androidx.fragment.app.Fragment
import com.apanajob.R
import java.util.Locale

/**
 * Centralized helper for language/locale switching
 * Use this class to change language programmatically throughout the app
 * 
 * PRODUCTION READY: This implementation ensures language switching works in:
 * - Debug builds
 * - Release builds
 * - AAB (Android App Bundle)
 * - After app restart
 * - After Play Store install
 */
object LocaleHelper {

    /**
     * Applies locale to a context and returns a new context with the locale applied.
     * This is the CORRECT & SAFE way to apply locale (PRODUCTION READY).
     * 
     * @param context The base context
     * @param languageCode Language code ("en" for English, "hi" for Hindi)
     * @return Context with locale applied
     */
    fun applyLocale(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(
                config,
                context.resources.displayMetrics
            )
            context
        }
    }

    /**
     * Changes the app language and restarts the activity.
     * Simplified version - no recreate(), no duplicate restart.
     * 
     * @param activity The activity to restart
     * @param localeCode Language code ("en" for English, "hi" for Hindi)
     */
    fun changeLanguage(activity: Activity, localeCode: String) {
        val sessionManager = SessionManager(activity)
        
        // Validate locale code
        val validLocaleCode = when (localeCode.lowercase()) {
            "en", "english" -> "en"
            "hi", "hindi" -> "hi"
            else -> {
                throw IllegalArgumentException("Invalid locale code: $localeCode. Use 'en' or 'hi'")
            }
        }

        // Get language string resource
        val languageString = when (validLocaleCode) {
            "en" -> activity.getString(R.string.english)
            "hi" -> activity.getString(R.string.hindi)
            else -> "English"
        }

        // Save language preferences
        sessionManager.setLanguage(languageString)
        sessionManager.setLocaleCode(validLocaleCode)

        // Clean restart with new locale (no recreate(), no duplicate restart)
        val intent = Intent(activity, activity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        activity.finish()
        activity.startActivity(intent)
    }

    /**
     * Changes the app language from a Fragment context.
     * 
     * @param fragment The fragment
     * @param localeCode Language code ("en" for English, "hi" for Hindi)
     */
    fun changeLanguage(fragment: Fragment, localeCode: String) {
        val activity = fragment.requireActivity()
        changeLanguage(activity, localeCode)
    }

    /**
     * Toggles between English and Hindi based on current locale
     * 
     * @param activity The activity
     */
    fun toggleLanguage(activity: Activity) {
        val currentLocale = activity.resources.configuration.locales[0].language
        val newLocaleCode = if (currentLocale == "en") "hi" else "en"
        changeLanguage(activity, newLocaleCode)
    }

    /**
     * Toggles between English and Hindi based on current locale
     * 
     * @param fragment The fragment
     */
    fun toggleLanguage(fragment: Fragment) {
        val activity = fragment.requireActivity()
        toggleLanguage(activity)
    }
}

