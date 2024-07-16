package com.staffrakho.fragment.jobScreen

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.staffrakho.R
import com.staffrakho.activity.JobActivity
import com.staffrakho.adapter.JobsListAdapter
import com.staffrakho.dataModel.AppliedJobDataModel
import com.staffrakho.databinding.FragmentJobHomeBinding
import com.staffrakho.fragment.bottomSheetFilter.BottomSheetJobFilterDialog
import com.staffrakho.networkModel.jobSeekerNetworkPanel.JobSeekerViewModel
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch


class JobHomeFragment : BaseFragment() {

    lateinit var binding: FragmentJobHomeBinding
    private lateinit var sessionManager: SessionManager

    private lateinit var jobSeekerViewModel: JobSeekerViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentJobHomeBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    requireActivity().finish()
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.btFilter.setOnClickListener {
            val bottomSheetFragment = BottomSheetJobFilterDialog()
            bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
        }

        binding.recentJobRecycleView.layoutManager = LinearLayoutManager(requireContext())
        binding.recentJobRecycleView.adapter = JobsListAdapter(getJobList(), requireContext(), AppConstant.HOME_SCREEN)

        getUserProfile()
    }

    private fun getJobList(): ArrayList<AppliedJobDataModel> {
        val appliedJobList = ArrayList<AppliedJobDataModel>()

        for (i in 0..5) {

            appliedJobList.add(
                AppliedJobDataModel(
                    1,
                    "https://miro.medium.com/v2/resize:fit:750/1*aUT1pcBqSFsq-cNvKK3UHg.jpeg",
                    "Android Developer",
                    "IT and Software",
                    "3 Year",
                    "5 Year",
                    "Pronero Consultancy Services Pvt. Ltd.",
                    "Work Form Home",
                    "+91 9517401302",
                    "Mon",
                    "Fri",
                    "10:00AM",
                    "08:00PM",
                    0,
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "BCA , BTech",
                    "35000",
                    "50000",
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "https://www.urwayitttech.com",
                    "rhishabhgupta123456@gmail.com",
                    "+91 9517401302",
                    "Noida Sec 60 Uttar Pradesh  , India"
                )
            )

            appliedJobList.add(
                AppliedJobDataModel(
                    1,
                    "https://miro.medium.com/v2/resize:fit:750/1*aUT1pcBqSFsq-cNvKK3UHg.jpeg",
                    "Android Developer",
                    "IT and Software",
                    "3 Year",
                    "5 Year",
                    "Pronero Consultancy Services Pvt. Ltd.",
                    "Work Form Home",
                    "+91 9517401302",
                    "Mon",
                    "Fri",
                    "10:00AM",
                    "08:00PM",
                    0,
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "BCA , BTech",
                    "35000",
                    "50000",
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "https://www.urwayitttech.com",
                    "rhishabhgupta123456@gmail.com",
                    "+91 9517401302",
                    "Noida Sec 60 Uttar Pradesh  , India"
                )
            )
        }

        return appliedJobList
    }

    override fun onResume() {
        super.onResume()
        val activity = requireActivity() as JobActivity
        activity.openHomeScreen()
    }


    @SuppressLint("SetTextI18n")
    private fun getUserProfile() {
        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            jobSeekerViewModel.getUserProfile(sessionManager.getBearerToken()).observe(viewLifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {
                    binding.tvProgressBar.visibility = View.GONE
                    try {
                        binding.tvUserName.text = jsonObjectData["data"].asJsonObject["name"].asString + " \uD83D\uDC4B"

                        Glide.with(requireActivity())
                            .load(AppConstant.IMAGE_BASE_URL + jsonObjectData["data"].asJsonObject["avatar"].asString)
                            .placeholder(R.drawable.demo_user)
                            .into(binding.tvProfile)


                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }
            }

        }
    }


}


