package com.apanajob.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import com.apanajob.BuildConfig
import com.apanajob.R
import com.apanajob.databinding.ActivityIdentityBinding
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.LocaleHelper

class IdentityActivity : BaseActivity() {

    private lateinit var binding: ActivityIdentityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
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

        binding.btEnglish.setOnClickListener {
            LocaleHelper.changeLanguage(this, "en")
        }

        binding.btHindi.setOnClickListener {
            LocaleHelper.changeLanguage(this, "hi")
        }

    }

    // This Function is used for open Authentication Panel
    private fun openOnBoardingPanel() {
        val intent = Intent(this, OnBoardingActivity::class.java)
        startActivity(intent)
    }

}