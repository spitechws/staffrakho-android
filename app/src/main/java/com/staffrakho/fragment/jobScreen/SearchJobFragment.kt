package com.staffrakho.fragment.jobScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.staffrakho.R
import com.staffrakho.adapter.JobsListAdapter
import com.staffrakho.dataModel.AppliedJobDataModel
import com.staffrakho.databinding.FragmentSearchJobBinding
import com.staffrakho.fragment.bottomSheetFilter.BottomSheetJobFilterDialog
import com.staffrakho.networkModel.jobSeekerNetworkPanel.JobSeekerViewModel
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch


class SearchJobFragment : BaseFragment() {

    lateinit var binding: FragmentSearchJobBinding
    private lateinit var sessionManager: SessionManager
    lateinit var jobSeekerViewModel: JobSeekerViewModel

    private var categoryId: String = ""
    private var subCategoryId: String = ""
    private var jobType: String = ""
    private var stateId: String = ""
    private var cityId: String = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSearchJobBinding.inflate(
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
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openHomeScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        categoryId = requireArguments().getString(AppConstant.CATEGORY_ID).toString()
        subCategoryId = requireArguments().getString(AppConstant.SUB_CATEGORY_ID).toString()
        jobType = requireArguments().getString(AppConstant.JOB_TYPE).toString()
        stateId = requireArguments().getString(AppConstant.STATE_ID).toString()
        cityId = requireArguments().getString(AppConstant.CITY_ID).toString()

        binding.btFilter.setOnClickListener() {
            val bottomSheetFragment = BottomSheetJobFilterDialog()
            bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
        }

        binding.btBack.setOnClickListener(){
            findNavController().navigate(R.id.openHomeScreen)
        }
        findMoreJobs()
    }


    private fun findMoreJobs() {
        lifecycleScope.launch {

            binding.tvProgressBar.visibility = View.VISIBLE

            jobSeekerViewModel.findJobList(
                sessionManager.getBearerToken(),
                categoryId,
                subCategoryId,
                jobType,
                stateId,
                cityId,
            ).observe(viewLifecycleOwner) { jsonObject ->
                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)

                if (jsonObjectData != null) {
                    try {

                        val jobList =
                            Gson().fromJson(jsonObjectData, AppliedJobDataModel::class.java)

                        binding.searchJobJobRecycleView.adapter =
                            JobsListAdapter(jobList.data, requireContext(), AppConstant.HOME_SCREEN)
                        binding.searchJobJobRecycleView.layoutManager =
                            LinearLayoutManager(requireContext())

                    } catch (e: Exception) {
                        alertErrorDialog(e.message.toString())
                    }
                }

            }

        }
    }

}