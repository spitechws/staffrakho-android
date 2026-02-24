package org.staffrakho.view.activity

import android.graphics.PorterDuff
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.findNavController
import org.staffrakho.R
import org.staffrakho.databinding.JobseekerDashboardBinding
import org.staffrakho.utility.BaseActivity
import org.staffrakho.utility.SessionManager

class JobseekerHomeActivity : BaseActivity(), View.OnClickListener {

    lateinit var binding: JobseekerDashboardBinding
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        // Locale is set in attachBaseContext() via BaseActivity
        super.onCreate(savedInstanceState)
        binding = JobseekerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle window insets for system bars
        setupWindowInsets()

        binding.btHomeBottomMenu.setOnClickListener(this)
        binding.btAppliedJobsBottomMenu.setOnClickListener(this)
        binding.btMessageBottomMenu.setOnClickListener(this)
        binding.btMenuBottomMenu.setOnClickListener(this)

        openHomeScreen()

        // If coming from fresh signup, open profile screen first
        // Delay navigation to ensure navigation graph is ready
        if (intent.getBooleanExtra(org.staffrakho.utility.AppConstant.OPEN_PROFILE_ON_START, false)) {
            binding.fragmentJobContainerView.post {
                try {
                    val bundle = android.os.Bundle().apply {
                        putString(org.staffrakho.utility.AppConstant.SOURCE_FRAGMENT, org.staffrakho.utility.AppConstant.HOME_SCREEN)
                    }
                    findNavController(R.id.fragmentJobContainerView).navigate(R.id.openProfileScreen, bundle)
                } catch (e: Exception) {
                    // If navigation fails, log error but don't crash
                    android.util.Log.e("JobseekerHomeActivity", "Failed to navigate to profile: ${e.message}")
                }
            }
        }
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val navigationBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            
            // Add padding to bottom navigation to avoid system navigation bar
            binding.bottomSheet.updatePadding(
                bottom = navigationBarInsets.bottom
            )
            
            // Add padding to fragment container to avoid status bar/notch
            binding.fragmentJobContainerView.updatePadding(
                top = systemBars.top
            )
            
            insets
        }
    }

    override fun onClick(view: View?) {
        when (view!!.id) {
            R.id.btHomeBottomMenu -> {
                findNavController(R.id.fragmentJobContainerView).navigate(R.id.HomeScreen)
                openHomeScreen()
            }

            R.id.btAppliedJobsBottomMenu -> {
                findNavController(R.id.fragmentJobContainerView).navigate(R.id.appliedJobScreen)
                openAppliedJobScreen()
            }

            R.id.btMessageBottomMenu -> {
                findNavController(R.id.fragmentJobContainerView).navigate(R.id.messageScreen)
                openMessageScreen()
            }

            R.id.btMenuBottomMenu -> {
                findNavController(R.id.fragmentJobContainerView).navigate(R.id.menuScreen)
                openMenuScreen()
            }
        }

    }

    // This Function is used for open Home Screen
    fun openHomeScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.selectMenuColor), PorterDuff.Mode.SRC_IN)

        //applied Jobs Icon
        binding.appliedJobsIcon.setColorFilter(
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

    // This Function is used for open Applied Job Screen
    fun openAppliedJobScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)

        //applied Jobs Icon
        binding.appliedJobsIcon.setColorFilter(
            getColor(R.color.selectMenuColor),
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

    // This Function is used for open Message Screen
    fun openMessageScreen() {
        //Home Icon
        binding.homeIcon.setColorFilter(getColor(R.color.unSelectMenuColor), PorterDuff.Mode.SRC_IN)

        //applied Jobs Icon
        binding.appliedJobsIcon.setColorFilter(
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

        //applied Jobs Icon
        binding.appliedJobsIcon.setColorFilter(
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

}