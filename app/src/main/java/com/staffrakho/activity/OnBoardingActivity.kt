package com.staffrakho.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.viewpager2.widget.ViewPager2
import com.staffrakho.R
import com.staffrakho.adapter.OnBoardingAdapter
import com.staffrakho.dataModel.OnBoardingModel
import com.staffrakho.databinding.ActivityOnBoardingBinding
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseActivity
import com.staffrakho.utility.SessionManager



class OnBoardingActivity : BaseActivity() {

    private lateinit var binding: ActivityOnBoardingBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: OnBoardingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnBoardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    val intent = Intent(this@OnBoardingActivity, IdentityActivity::class.java)
                    startActivity(intent)
                }
            }

        onBackPressedDispatcher.addCallback(this, callback)

        if(sessionManager.getLanguage() == getString(R.string.english)){
            setLocale("eng")
        }else if (sessionManager.getLanguage() == getString(R.string.hindi)) {
            setLocale("hi")
        }
        adapter = OnBoardingAdapter(getOnBoardingData())
        binding.viewpager.adapter = adapter
        binding.viewpager.orientation = ViewPager2.ORIENTATION_HORIZONTAL


        binding.btSkip.setOnClickListener{
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
        }

        binding.btNext.setOnClickListener {
            if (binding.viewpager.currentItem + 1 < adapter.itemCount) {
                binding.viewpager.currentItem += 1
            } else {
                val intent = Intent(this, AuthActivity::class.java)
                startActivity(intent)
            }
        }

    }

    // This Function is used for get Onboarding Screen Data
    private fun getOnBoardingData(): ArrayList<OnBoardingModel> {
        val data: ArrayList<OnBoardingModel> = ArrayList()
        if (sessionManager.getUserType() == AppConstant.JOB_PERSON) {
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_job1,
                    getString(R.string.title1),
                    getString(R.string.description1)
                )
            )
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_job2,
                    getString(R.string.title2),
                    getString(R.string.description2)
                )
            )
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_job3,
                    getString(R.string.title3),
                    getString(R.string.description3)
                )
            )
            return data
        } else if (sessionManager.getUserType() == AppConstant.BUSINESS_PERSON) {
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_business1,
                    getString(R.string.title4),
                    getString(R.string.description4)
                )
            )
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_business2,
                    getString(R.string.title5),
                    getString(R.string.description5)
                )
            )
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_business3,
                    getString(R.string.title6),
                    getString(R.string.description6)
                )
            )
            return data
        }else{
            val intent = Intent(this, IdentityActivity::class.java)
            startActivity(intent)
            finish()
            return data
        }
    }


}