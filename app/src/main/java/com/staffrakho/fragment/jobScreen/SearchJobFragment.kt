package com.staffrakho.fragment.jobScreen

import android.os.Bundle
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
import com.staffrakho.dataModel.JobList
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
    private var jobList = ArrayList<JobList>()
    private lateinit var jobAdapter: JobsListAdapter
    private var isLoading = false
    private var currentPage = 1
    private var totPage = 1


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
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


        categoryId = if (requireArguments().getString(AppConstant.CATEGORY_ID) != null) {
            requireArguments().getString(AppConstant.CATEGORY_ID)!!
        } else {
            ""
        }

        subCategoryId = if (requireArguments().getString(AppConstant.SUB_CATEGORY_ID) != null) {
            requireArguments().getString(AppConstant.SUB_CATEGORY_ID)!!
        } else {
            ""
        }

        jobType = if (requireArguments().getString(AppConstant.JOB_TYPE) != null) {
            requireArguments().getString(AppConstant.JOB_TYPE)!!
        } else {
            ""
        }

        stateId = if (requireArguments().getString(AppConstant.STATE_ID) != null) {
            requireArguments().getString(AppConstant.STATE_ID)!!
        } else {
            ""
        }
        cityId = if (requireArguments().getString(AppConstant.CITY_ID) != null) {
            requireArguments().getString(AppConstant.CITY_ID)!!
        } else {
            ""
        }


        binding.btFindEmployee.setOnClickListener {
            val bottomSheetFragment = BottomSheetJobFilterDialog()
            bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
        }

        binding.btBack.setOnClickListener {
            findNavController().navigate(R.id.openHomeScreen)
        }

        jobAdapter = JobsListAdapter(jobList, requireContext(), AppConstant.HOME_SCREEN)
        binding.searchJobJobRecycleView.adapter = jobAdapter
        val layoutManager = LinearLayoutManager(requireContext())
        binding.searchJobJobRecycleView.layoutManager = layoutManager

        binding.searchJobJobRecycleView.setOnScrollChangeListener { _, _, _, _, _ ->
            val visibleItemCount = layoutManager.childCount
            val totalItemCount = layoutManager.itemCount
            val pastVisibleItems = layoutManager.findFirstVisibleItemPosition()

            if (!isNetworkAvailable()) {
                alertErrorDialog(getString(R.string.no_internet))
            }else{
                if (!isLoading) {
                    if ((visibleItemCount + pastVisibleItems) >= totalItemCount) {
                        if (totPage  > currentPage){
                            isLoading = true
                            currentPage++
                            findMoreJobs()
                        }
                    }
                }
            }

        }


        if (!isNetworkAvailable()) {
            alertErrorDialog(getString(R.string.no_internet))
        }else{
            findMoreJobs()
        }

    }

    // This Function is used for get Searchable Jobs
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
                currentPage.toString(),
            ).observe(viewLifecycleOwner) { jsonObject ->
                binding.tvProgressBar.visibility = View.GONE
                isLoading = false
                val jsonObjectData = checkResponse(jsonObject)

                if (jsonObjectData != null) {
                    try {

                        val list = Gson().fromJson(jsonObjectData, AppliedJobDataModel::class.java)

                        if (list.data.isEmpty()){
                            binding.noRecordDataBox.visibility = View.VISIBLE
                        }else{
                            binding.noRecordDataBox.visibility = View.GONE

                        }

                        jobAdapter.addItems(list.data)


                        if (list.pagination != null){
                            totPage = list.pagination.total_pages
                        }

                    } catch (e: Exception) {
                        alertErrorDialog(e.message.toString())
                    }
                }else{
                    binding.noRecordDataBox.visibility = View.VISIBLE
                }

            }

        }
    }

}