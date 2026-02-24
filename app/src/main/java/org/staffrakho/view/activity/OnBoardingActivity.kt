package org.staffrakho.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import org.staffrakho.view.adapter.OnBoardingAdapter
import org.staffrakho.databinding.ActivityOnBoardingBinding
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.BaseActivity
import org.staffrakho.utility.SessionManager



class OnBoardingActivity : BaseActivity() {

    private lateinit var binding: ActivityOnBoardingBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: OnBoardingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        // Locale is set in attachBaseContext() via BaseActivity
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