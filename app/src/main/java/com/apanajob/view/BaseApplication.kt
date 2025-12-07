package com.apanajob.view

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import com.apanajob.R
import com.apanajob.utility.SessionManager
import java.util.Locale

class BaseApplication : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(updateBaseContextLocale(base))
    }

    private fun updateBaseContextLocale(context: Context): Context {
        val sessionManager = SessionManager(context)
        val language = sessionManager.getLanguage()
        val localeCode = if (language == context.getString(R.string.english)) {
            "en"
        } else if (language == context.getString(R.string.hindi)) {
            "hi"
        } else {
            "en" // default to English
        }
        
        val locale = Locale(localeCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}