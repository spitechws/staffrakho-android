package com.urwayittech.staffrakho.activity

import android.graphics.PorterDuff
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.databinding.ActivityEmpolyeerActivotyBinding
import com.urwayittech.staffrakho.utility.BaseActivity

class EmployerActivity : BaseActivity(), View.OnClickListener {

    lateinit var binding: ActivityEmpolyeerActivotyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmpolyeerActivotyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btHomeBottomMenu.setOnClickListener(this)
        binding.btMyJobsBottomMenu.setOnClickListener(this)
        binding.btMessageBottomMenu.setOnClickListener(this)
        binding.btMenuBottomMenu.setOnClickListener(this)

        openHomeScreen()
    }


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