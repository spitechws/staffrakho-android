package com.apanajob.view.activity

import android.graphics.PorterDuff
import android.os.Bundle
import android.view.View
import androidx.navigation.findNavController
import com.apanajob.R
import com.apanajob.databinding.ActivityEmpolyeerActivotyBinding
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.SessionManager

class EmployerHomeActivity : BaseActivity(), View.OnClickListener {

    lateinit var binding: ActivityEmpolyeerActivotyBinding
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        
        // Set locale BEFORE setContentView
        if (sessionManager.getLanguage() == getString(R.string.english)) {
            setLocale("en")
        } else if (sessionManager.getLanguage() == getString(R.string.hindi)) {
            setLocale("hi")
        }
        
        super.onCreate(savedInstanceState)
        binding = ActivityEmpolyeerActivotyBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

        //My Jobs Icon
        binding.myJobsIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )

        //Message Icon
        binding.messageIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )

        //Menu Icon
        binding.menuIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
    }

    // This Function is used for open Mty Jobs Screen
    fun openMyJobScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)


        //My Jobs Icon
        binding.myJobsIcon.setColorFilter(getColor(R.color.selectMenuColor), PorterDuff.Mode.SRC_IN)


        //Message Icon
        binding.messageIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )

        //Menu Icon
        binding.menuIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
    }

    // This Function is used for open Message Screen
    fun openMessageScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)


        //My Jobs Icon
        binding.myJobsIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )

        //Message Icon
        binding.messageIcon.setColorFilter(
            getColor(R.color.selectMenuColor),
            PorterDuff.Mode.SRC_IN
        )

        //Menu Icon
        binding.menuIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)
    }

    // This Function is used for open Menu Screen
    fun openMenuScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)

        //My Jobs Icon
        binding.myJobsIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )

        //Message Icon
        binding.messageIcon.setColorFilter(
            getColor(R.color.unSelectMenuColor),
            PorterDuff.Mode.SRC_IN
        )

        //Menu Icon
        binding.menuIcon.setColorFilter(getColor(R.color.selectMenuColor), PorterDuff.Mode.SRC_IN)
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