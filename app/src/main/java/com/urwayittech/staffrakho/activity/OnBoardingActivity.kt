package com.urwayittech.staffrakho.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.adapter.OnBoarding
import com.urwayittech.staffrakho.dataModel.OnBoardingModel
import com.urwayittech.staffrakho.databinding.ActivityOnBoardingBinding
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.BaseActivity
import com.urwayittech.staffrakho.utility.SessionManager

class OnBoardingActivity : BaseActivity() {

    private lateinit var binding: ActivityOnBoardingBinding

    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: OnBoarding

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


        adapter = OnBoarding(getOnBoardingData())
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

    private fun getOnBoardingData(): ArrayList<OnBoardingModel> {
        val data: ArrayList<OnBoardingModel> = ArrayList()

        if (sessionManager.getUserType() == AppConstant.JOB_PERSON) {
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_job1,
                    "Search your job",
                    "Figure out your top five priorities whether it is company culture, salary."
                )
            )
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_job2,
                    "Browse jobs list",
                    "Our job list include several  industries, so you can find the best job for you."
                )
            )
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_job3,
                    "Search your dream job fast and ease",
                    "Figure out your top five priorities -- whether it is company culture, salary or a specific job position. "
                )
            )
            return data
        } else if (sessionManager.getUserType() == AppConstant.BUSINESS_PERSON) {
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_business1,
                    "Smart Candidate Matching",
                    "Advanced algorithms match candidates with suitable job openings, enhancing recruitment speed and accuracy for employers."
                )
            )
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_business2,
                    "Employee Engagement Surveys",
                    "Conduct surveys to gather insights on employee engagement and satisfaction."
                )
            )
            data.add(
                OnBoardingModel(
                    R.drawable.onboard_business3,
                    "Onboarding Workflow Management",
                    "Streamlined onboarding processes for new hires, ensuring a smooth transition."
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