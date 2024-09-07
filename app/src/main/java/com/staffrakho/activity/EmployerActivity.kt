package com.staffrakho.activity

import android.graphics.PorterDuff
import android.os.Bundle
import android.view.View
import androidx.navigation.findNavController
import com.staffrakho.R
import com.staffrakho.databinding.ActivityEmpolyeerActivotyBinding
import com.staffrakho.utility.BaseActivity
import com.staffrakho.utility.SessionManager

class EmployerActivity : BaseActivity(), View.OnClickListener {

    lateinit var binding: ActivityEmpolyeerActivotyBinding
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmpolyeerActivotyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

        if(sessionManager.getLanguage() == getString(R.string.english)){
            setLocale("eng")
        }else if (sessionManager.getLanguage() == getString(R.string.hindi)) {
            setLocale("hi")
        }

        binding.btHomeBottomMenu.setOnClickListener(this)
        binding.btMyJobsBottomMenu.setOnClickListener(this)
        binding.btMessageBottomMenu.setOnClickListener(this)
        binding.btMenuBottomMenu.setOnClickListener(this)

        openHomeScreen()
    }

    // This Function is used for open Home Screen
    fun openHomeScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.selectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.homeDot.visibility = View.VISIBLE

        //My Jobs Icon
        binding.myJobsIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )
        binding.myJobsDots.visibility = View.GONE

        //Message Icon
        binding.messageIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )
        binding.messageDots.visibility = View.GONE

        //Menu Icon
        binding.menuIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.menuDots.visibility = View.GONE
    }

    // This Function is used for open Mty Jobs Screen
    fun openMyJobScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.homeDot.visibility = View.GONE

        //My Jobs Icon
        binding.myJobsIcon.setColorFilter(getColor(R.color.selectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.myJobsDots.visibility = View.VISIBLE

        //Message Icon
        binding.messageIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )
        binding.messageDots.visibility = View.GONE

        //Menu Icon
        binding.menuIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.menuDots.visibility = View.GONE
    }

    // This Function is used for open Message Screen
    fun openMessageScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.homeDot.visibility = View.GONE

        //My Jobs Icon
        binding.myJobsIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )
        binding.myJobsDots.visibility = View.GONE

        //Message Icon
        binding.messageIcon.setColorFilter(
            getColor(R.color.selectMenuColor),
            PorterDuff.Mode.SRC_IN
        )
        binding.messageDots.visibility = View.VISIBLE

        //Menu Icon
        binding.menuIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.menuDots.visibility = View.GONE
    }

    // This Function is used for open Menu Screen
    fun openMenuScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.homeDot.visibility = View.GONE

        //My Jobs Icon
        binding.myJobsIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )
        binding.myJobsDots.visibility = View.GONE

        //Message Icon
        binding.messageIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )
        binding.messageDots.visibility = View.GONE

        //Menu Icon
        binding.menuIcon.setColorFilter(getColor(R.color.selectMenuColor), PorterDuff.Mode.SRC_IN)
        binding.menuDots.visibility = View.VISIBLE
    }

    override fun onClick(view: View?) {
        when (view!!.id) {
            R.id.btHomeBottomMenu -> {
                findNavController(R.id.fragmentEmployerContainerView).navigate(R.id.HomeScreen)
                openHomeScreen()
            }

            R.id.btMyJobsBottomMenu -> {
                findNavController(R.id.fragmentEmployerContainerView).navigate(R.id.postJobScreen)
                openMyJobScreen()
            }

            R.id.btMessageBottomMenu -> {
                findNavController(R.id.fragmentEmployerContainerView).navigate(R.id.messageScreen)
                openMessageScreen()
            }

            R.id.btMenuBottomMenu -> {
                findNavController(R.id.fragmentEmployerContainerView).navigate(R.id.menuScreen)
                openMenuScreen()
            }
            
        }
    }

}