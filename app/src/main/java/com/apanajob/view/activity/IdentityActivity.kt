package com.apanajob.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import com.apanajob.BuildConfig
import com.apanajob.R
import com.apanajob.databinding.ActivityIdentityBinding
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.SessionManager
import java.util.Locale

class IdentityActivity : BaseActivity() {

    private lateinit var binding: ActivityIdentityBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        // Locale is set in attachBaseContext() via BaseActivity
        super.onCreate(savedInstanceState)
        binding = ActivityIdentityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                finish()
            }
        }

        onBackPressedDispatcher.addCallback(this, callback)

        // Set app version at bottom
        binding.tvVersion.text = "Version ${BuildConfig.VERSION_NAME}"

        binding.btNext.setOnClickListener{
            openOnBoardingPanel()
        }

        binding.btEnglish.setOnClickListener{
            sessionManager.setLanguage(getString(R.string.english))
            sessionManager.setLocaleCode("en") // Store locale code directly
            Locale.setDefault(Locale("en"))
            val intent = Intent(this, IdentityActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            startActivity(intent)
            finish()
            recreate() // Force recreate to apply locale
        }

        binding.btHindi.setOnClickListener{
            sessionManager.setLanguage(getString(R.string.hindi))
            sessionManager.setLocaleCode("hi") // Store locale code directly
            Locale.setDefault(Locale("hi"))
            val intent = Intent(this, IdentityActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            startActivity(intent)
            finish()
            recreate() // Force recreate to apply locale
        }

    }

    // This Function is used for open Authentication Panel
    private fun openOnBoardingPanel() {
        val intent = Intent(this, OnBoardingActivity::class.java)
        startActivity(intent)
    }

}