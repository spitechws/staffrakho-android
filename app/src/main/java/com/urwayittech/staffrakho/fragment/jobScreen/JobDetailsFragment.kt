package com.urwayittech.staffrakho.fragment.jobScreen

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.dataModel.AppliedJobDataModel
import com.urwayittech.staffrakho.databinding.FragmentJobDetailsBinding
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.SessionManager


class JobDetailsFragment : Fragment() {

    lateinit var binding : FragmentJobDetailsBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentJobDetailsBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                if (requireArguments().getString(AppConstant.SOURCE_FRAGMENT) == AppConstant.HOME_SCREEN){
                    findNavController().navigate(R.id.openHomeScreen)
                }else  if (requireArguments().getString(AppConstant.SOURCE_FRAGMENT) == AppConstant.JOB_APPLIED_SCREEN){
                    findNavController().navigate(R.id.openAppliedJobScreen)
                }else{
                    Toast.makeText(requireContext(), "Path Not Found", Toast.LENGTH_SHORT).show()
                }

            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        val arrayListJson = requireArguments().getString(AppConstant.JOB_DETAIL)
        val type = object : TypeToken<AppliedJobDataModel>() {}.type
        val jobDetails: AppliedJobDataModel =  Gson().fromJson(arrayListJson, type)

        Log.e("Attorney Detail",jobDetails.toString())

        setScreen(jobDetails)



    }

    private fun setScreen(dataItem: AppliedJobDataModel) {
        binding.tvJobTitle.text = dataItem.jobTitle
        binding.tvCompanyName.text = dataItem.companyName
        binding.tvLocation.text = dataItem.location
        binding.tvSalary.text = "Rs.${dataItem.minSalary} - Rs.${dataItem.maxSalary} "

        Glide.with(requireActivity())
            .load(dataItem.jobImage)
            .placeholder(R.drawable.demo_user)
            .into(binding.tvProfile)


        if (dataItem.jobStatus == 0){
            binding.btStatus.setBackgroundResource(R.drawable.btdark_blue_bg)
            binding.btStatus.setTextColor(resources.getColor(R.color.white))
            binding.btStatus.text = "Apply"

            binding.btStatus.setOnClickListener {
                Toast.makeText(requireContext(), "Apply SuccessFully", Toast.LENGTH_SHORT).show()
            }
        }

        if (dataItem.jobStatus == 1){
            binding.btStatus.setBackgroundResource(R.color.white)
            binding.btStatus.setTextColor(resources.getColor(R.color.blueTextColor))
            binding.btStatus.text = "Applied"
        }

        if (dataItem.jobStatus == 2){
            binding.btStatus.setBackgroundResource(R.color.white)
            binding.btStatus.setTextColor(resources.getColor(R.color.blueTextColor))
            binding.btStatus.text = "In Review"
        }

        binding.tvJobDescription.text = dataItem.jobDescription
        binding.tvJobExprience.text = "${dataItem.minExperience} - ${dataItem.maxExperience} Year"
        binding.tvCategory.text = dataItem.jobCategory
        binding.tvWorkingDay.text ="${dataItem.startWorkingDay} - ${dataItem.endWorkingDay}"
        binding.tvWorkingHours.text ="${dataItem.startWorkingHours} - ${dataItem.endWorkingHours}"
        binding.tvQualification.text = dataItem.qualification
        binding.tvCompanyDetails.text = dataItem.aboutTheCompany
        binding.tvEmail.text = dataItem.companyEmail
        binding.tvPhoneNumber.text = dataItem.companyMobileNumber
        binding.tvCompanyWebsiite.text = dataItem.companyWebsite
        binding.tvCompanyAddress.text = dataItem.companyFullAdress

    }


}