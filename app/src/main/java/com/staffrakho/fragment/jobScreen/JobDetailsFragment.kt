package com.staffrakho.fragment.jobScreen

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.staffrakho.R
import com.staffrakho.dataModel.AppliedJobDataModel
import com.staffrakho.dataModel.JobList
import com.staffrakho.databinding.FragmentJobDetailsBinding
import com.staffrakho.networkModel.jobSeekerNetworkPanel.JobSeekerViewModel
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch


class JobDetailsFragment : BaseFragment() {

    lateinit var binding: FragmentJobDetailsBinding
    private lateinit var sessionManager: SessionManager
    lateinit var jobSeekerViewModel: JobSeekerViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentJobDetailsBinding.inflate(
            LayoutInflater.from(requireActivity()),
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    if (requireArguments().getString(AppConstant.SOURCE_FRAGMENT) == AppConstant.HOME_SCREEN) {
                        findNavController().navigate(R.id.openHomeScreen)
                    } else if (requireArguments().getString(AppConstant.SOURCE_FRAGMENT) == AppConstant.JOB_APPLIED_SCREEN) {
                        findNavController().navigate(R.id.openAppliedJobScreen)
                    } else {
                        Toast.makeText(requireContext(), "Path Not Found", Toast.LENGTH_SHORT)
                            .show()
                    }

                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        val arrayListJson = requireArguments().getString(AppConstant.JOB_DETAIL)
        val type = object : TypeToken<JobList>() {}.type
        val jobDetails: JobList = Gson().fromJson(arrayListJson, type)

        Log.e("Attorney Detail", jobDetails.toString())

        setScreen(jobDetails)


    }

    private fun setScreen(dataItem: JobList) {
        binding.tvJobTitle.text = dataItem.roles
        binding.tvCompanyName.text = dataItem.company_name
        binding.tvLocation.text = dataItem.address
        binding.tvSalary.text = dataItem.salary

        Glide.with(requireActivity())
            .load(dataItem.company_logo)
            .placeholder(R.drawable.demo_user)
            .into(binding.tvProfile)


        if (dataItem.already_applied == "0") {
            binding.btStatus.setBackgroundResource(R.drawable.btdark_blue_bg)
            binding.btStatus.setTextColor(resources.getColor(R.color.white))
            binding.btStatus.text = "Apply"
        }


        binding.btStatus.setOnClickListener {
            if (dataItem.already_applied == "0" && binding.btStatus.text == "Apply") {
                applyOnThisJob(dataItem.id)
            }
        }


        if (dataItem.already_applied == "1") {
            binding.btStatus.setBackgroundResource(R.color.white)
            binding.btStatus.setTextColor(resources.getColor(R.color.blueTextColor))
            binding.btStatus.text = "Applied"
        }


        binding.tvJobDescription.text = dataItem.description
        binding.tvJobExprience.text = dataItem.experience
        binding.tvCategory.text = dataItem.category_name
        binding.tvTotalVacancy.text = dataItem.number_of_vacancy
        binding.tvPosition.text = dataItem.position
        binding.tvType.text = dataItem.type
        binding.tvGender.text = dataItem.gender
        binding.tvState.text = dataItem.state_name
        binding.tvCity.text = dataItem.city_name

    }

    private fun applyOnThisJob(id: Int) {

        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {

            jobSeekerViewModel.applyTheJob(sessionManager.getBearerToken(), id.toString())
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null){
                        try {
                            binding.btStatus.setBackgroundResource(R.color.white)
                            binding.btStatus.setTextColor(resources.getColor(R.color.blueTextColor))
                            binding.btStatus.text = "Applied"
                            alertErrorDialog(jsonObjectData["message"].asString)
                        }catch (e :Exception){
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }

    }


}