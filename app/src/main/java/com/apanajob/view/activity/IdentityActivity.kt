package com.apanajob.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import com.apanajob.R
import com.apanajob.databinding.ActivityIdentityBinding
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.SessionManager

class IdentityActivity : BaseActivity() {

    private lateinit var binding: ActivityIdentityBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        
        // Set locale BEFORE setContentView - use locale code for reliability
        val localeCode = sessionManager.getLocaleCode()
        if (localeCode == "hi") {
            setLocale("hi")
        } else {
            setLocale("en") // default to English
        }
        
        super.onCreate(savedInstanceState)
        binding = ActivityIdentityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                finish()
            }
        }

        onBackPressedDispatcher.addCallback(this, callback)

        binding.btNext.setOnClickListener{
            openOnBoardingPanel()
        }

        binding.btEnglish.setOnClickListener{
            sessionManager.setLanguage(getString(R.string.english))
            sessionManager.setLocaleCode("en") // Store locale code directly
            setLocale("en")
            val intent = Intent(this, IdentityActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btHindi.setOnClickListener{
            sessionManager.setLanguage(getString(R.string.hindi))
            sessionManager.setLocaleCode("hi") // Store locale code directly
            setLocale("hi")
            val intent = Intent(this, IdentityActivity::class.java)
            startActivity(intent)
            finish()
        }

    }

    // This Function is used for open Authentication Panel
    private fun openOnBoardingPanel() {
        val intent = Intent(this, OnBoardingActivity::class.java)
        startActivity(intent)
    }

}