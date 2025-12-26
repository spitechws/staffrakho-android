package com.apanajob.view

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.apanajob.R
import com.apanajob.view.activity.EmployerHomeActivity
import com.apanajob.view.activity.IdentityActivity
import com.apanajob.view.activity.JobseekerHomeActivity
import com.apanajob.databinding.ActivitySplashBinding
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.SessionManager

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {

    private lateinit var binding: ActivitySplashBinding
    lateinit var sessionManager: SessionManager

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
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.myLooper()!!).postDelayed({
            if (sessionManager.getBearerToken() == "Bearer " || sessionManager.getUserType() == "")
            {
                val intent = Intent(this, IdentityActivity::class.java)
                startActivity(intent)
                finish()
            }else{
                Log.e("user type" ,sessionManager.getUserType() )
                if (sessionManager.getUserType() == AppConstant.JOB_PERSON) {
                    val intent = Intent(this, JobseekerHomeActivity::class.java)
                    startActivity(intent)
                    finish()
                } else if (sessionManager.getUserType() == AppConstant.BUSINESS_PERSON) {
                    val intent = Intent(this, EmployerHomeActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    sessionEndDialog(getString(R.string.userType_not_found))
                }
            }

        }, 3000)

    }




}