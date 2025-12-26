package com.apanajob.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import com.apanajob.R
import com.apanajob.view.adapter.OnBoardingAdapter
import com.apanajob.databinding.ActivityOnBoardingBinding
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.SessionManager



class OnBoardingActivity : BaseActivity() {

    private lateinit var binding: ActivityOnBoardingBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: OnBoardingAdapter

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
        binding = ActivityOnBoardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    val intent = Intent(this@OnBoardingActivity, IdentityActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }

        onBackPressedDispatcher.addCallback(this, callback)



        binding.btJobSeeker.setOnClickListener{
            sessionManager.setUserType(AppConstant.JOB_PERSON)
            openAuthPanel()
        }

        binding.btBusinessMan.setOnClickListener{
            sessionManager.setUserType(AppConstant.BUSINESS_PERSON)
            openAuthPanel()
        }



    }

    private fun openAuthPanel() {
        val intent = Intent(this, AuthActivity::class.java)
        startActivity(intent)
    }


}