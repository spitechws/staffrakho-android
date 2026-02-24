package org.staffrakho.view.fragment.employer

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
import org.staffrakho.R
import org.staffrakho.view.adapter.UserProfileAdapter
import org.staffrakho.data.models.UserData
import org.staffrakho.data.models.UserProfileDataModel
import org.staffrakho.databinding.FragmentSearchEmployeeBinding
import org.staffrakho.viewModel.EmployerViewModel
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.BaseFragment
import org.staffrakho.utility.SessionManager
import org.staffrakho.utility.ValidationData.isNetworkAvailable
import org.staffrakho.view.fragment.bottomSheet.CandidateFilterBottomSheet
import kotlinx.coroutines.launch


class SearchCandidateFragment : BaseFragment() {

    lateinit var binding: FragmentSearchEmployeeBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel


    private var stateId: String = ""
    private var cityId: String = ""
    private var pinCode: String = ""
    private var village: String = ""
    private var genderID: String = ""
    private var profileTypeId: String = ""
    private var categoryId:String =""
    private var subCategoryId:String =""
    private var selectedMaritalStatusId: String = ""
    private var selectedBusinessTypeId: String = ""
    private var selectedJobPreferenceId: String = ""
    private var selectedSalaryRangeId: String = ""
    private var selectedWorkExperiencedId: String = ""

    private var userProfileList = ArrayList<UserData>()
    private lateinit var userProfileAdapter: UserProfileAdapter
    private var isLoading = false
    private var currentPage = 1
    private var totPage = 1


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentSearchEmployeeBinding.inflate(
            LayoutInflater.from(requireActivity()),
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        employerViewModel = ViewModelProvider(this)[EmployerViewModel::class.java]
        loadScreen()
    }

    private fun loadScreen() {

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openHomeScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        pinCode = getArg(AppConstant.PIN_CODE)
        village = getArg(AppConstant.VILLAGE)
        stateId = getArg(AppConstant.STATE_ID)
        cityId = getArg(AppConstant.CITY_ID)
        genderID = getArg(AppConstant.GENDER)
        profileTypeId = getArg(AppConstant.PROFILE_TYPE)
        categoryId = getArg(AppConstant.CATEGORY_ID)
        subCategoryId = getArg(AppConstant.SUB_CATEGORY_ID)
        selectedMaritalStatusId = getArg(AppConstant.MARITAL_STATUS)
        selectedBusinessTypeId = getArg(AppConstant.BUSINESS_TYPE)
        selectedJobPreferenceId = getArg(AppConstant.JOB_PREFERENCE)
        selectedSalaryRangeId = getArg(AppConstant.SALARY_RANGE)
        selectedWorkExperiencedId = getArg(AppConstant.WORK_EXPERIENCE)

        binding.btFindEmployee.setOnClickListener {
            val bottomSheetFragment = CandidateFilterBottomSheet()
            bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
        }

        binding.btBack.setOnClickListener {
            findNavController().navigate(R.id.openHomeScreen)
        }

        userProfileAdapter =
            UserProfileAdapter(userProfileList, requireActivity(), AppConstant.SEARCH_EMPLOYEE_SCREEN)
        binding.searchEmployeeRecycleView.adapter = userProfileAdapter
        val layoutManager = LinearLayoutManager(requireContext())
        binding.searchEmployeeRecycleView.layoutManager = layoutManager

        binding.searchEmployeeRecycleView.setOnScrollChangeListener { _, _, _, _, _ ->
            val visibleItemCount = layoutManager.childCount
            val totalItemCount = layoutManager.itemCount
            val pastVisibleItems = layoutManager.findFirstVisibleItemPosition()

            if (!isNetworkAvailable(requireActivity())) {
                alertErrorDialog(getString(R.string.no_internet))
            }else{
                if (!isLoading) {
                    if ((visibleItemCount + pastVisibleItems) >= totalItemCount) {
                        if (totPage > currentPage) {
                            isLoading = true
                            currentPage++
                            findMoreJobs()
                        }
                    }
                }
            }
        }
        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        }else{
            findMoreJobs()
        }
    }

    private fun getArg(key: String): String {
        return requireArguments().getString(key) ?: ""
    }

    // This Function is used for get more and filter jobs
    private fun findMoreJobs() {
        lifecycleScope.launch {

            binding.tvProgressBar.visibility = View.VISIBLE

            employerViewModel.findPerfectEmployee(
                sessionManager.getBearerToken(),
                stateId,
                cityId,
                pinCode,
                village,
                genderID,
                selectedMaritalStatusId,
                currentPage.toString(),
                profileTypeId,
                categoryId,
                subCategoryId,
                selectedBusinessTypeId,
                selectedJobPreferenceId,
                selectedSalaryRangeId,
                selectedWorkExperiencedId
            ).observe(viewLifecycleOwner) { jsonObject ->
                binding.tvProgressBar.visibility = View.GONE
                isLoading = false
                val jsonObjectData = checkResponse(jsonObject)

                if (jsonObjectData != null) {
                    try {

                        val list = Gson().fromJson(jsonObjectData, UserProfileDataModel::class.java)
                        userProfileAdapter.addItems(list.data)



                        if (list.pagination != null) {
                            totPage = list.pagination.total_pages
                        }

                    } catch (e: Exception) {
                        alertErrorDialog(e.message.toString())
                    }
                }
            }

        }
    }

}