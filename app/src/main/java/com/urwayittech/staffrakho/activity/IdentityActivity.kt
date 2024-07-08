package com.urwayittech.staffrakho.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.urwayittech.staffrakho.databinding.ActivityIdentityBinding
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.BaseActivity
import com.urwayittech.staffrakho.utility.SessionManager

class IdentityActivity : BaseActivity() {

    private lateinit var binding: ActivityIdentityBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIdentityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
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
        val intent = Intent(this, OnBoardingActivity::class.java)
        startActivity(intent)
    }

}