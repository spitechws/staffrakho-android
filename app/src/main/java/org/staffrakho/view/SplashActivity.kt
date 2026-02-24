package org.staffrakho.view

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import org.staffrakho.R
import org.staffrakho.view.activity.EmployerHomeActivity
import org.staffrakho.view.activity.IdentityActivity
import org.staffrakho.view.activity.JobseekerHomeActivity
import org.staffrakho.databinding.ActivitySplashBinding
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.BaseActivity
import org.staffrakho.utility.SessionManager

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {

    private lateinit var binding: ActivitySplashBinding
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        // Locale is set in attachBaseContext() via BaseActivity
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