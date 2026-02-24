package org.staffrakho.view.fragment.bottomSheet

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import org.staffrakho.R
import org.staffrakho.data.models.AllFilterList
import org.staffrakho.data.models.CityList
import org.staffrakho.data.models.StateList
import org.staffrakho.databinding.BottomSheetEmployeeFilterDialogBinding
import org.staffrakho.viewModel.EmployerViewModel
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.AppHelper
import org.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch
import androidx.core.view.isVisible
import org.staffrakho.data.models.CategoryList
import org.staffrakho.data.models.SubCategoryList
import org.staffrakho.utility.AppHelper.alertErrorDialog
import org.staffrakho.utility.AppHelper.checkResponse
import org.staffrakho.utility.ValidationData.isNetworkAvailable

class CandidateFilterBottomSheet : BottomSheetDialogFragment(), View.OnClickListener {

    lateinit var binding: BottomSheetEmployeeFilterDialogBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel


    private var stateId: String = ""
    private var cityId: String = ""
    private var profileTypeId: String = ""
    private var categoryId:String =""
    private var subCategoryId:String =""
    private var genderID: String = ""
    private var selectedMaritalStatusId: String = ""
    private var selectedJobPreferenceId: String = ""
    private var selectedBusinessTypeId: String = ""
    private var selectedSalaryRangeId: String = ""
    private var selectedWorkExperiencedId: String = ""


    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val bottomSheet =
                dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.background = resources.getDrawable(R.drawable.bottom_white_layout, null)
            val behavior = BottomSheetBehavior.from(bottomSheet!!)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.isHideable = false
            behavior.isDraggable = false
        }
        dialog.setCancelable(false)
        return dialog
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = BottomSheetEmployeeFilterDialogBinding.inflate(
            LayoutInflater.from(requireActivity()),
            container,
            false
        )
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.setCanceledOnTouchOutside(false)
        sessionManager = SessionManager(requireContext())
        employerViewModel = ViewModelProvider(this)[EmployerViewModel::class.java]
        loadScreen()

    }


    private fun loadScreen(){
        binding.btnApplyFilter.setOnClickListener(this)
        binding.btCloseFilter.setOnClickListener(this)
        binding.btnClose.setOnClickListener(this)
        binding.btAdvanceFilter.setOnClickListener(this)
        binding.advanceFilterBox.visibility = View.GONE

        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(requireContext(),getString(R.string.no_internet))
        }else{
            getStateList()
            getCategoryList()
            AppHelper.getAllDataDropdown<AllFilterList>(
                context = requireContext(),
                lifecycleOwner = viewLifecycleOwner,
                scope = lifecycleScope,
                token = sessionManager.getBearerToken(),
                fetcher = { employerViewModel.getAllFilterList()},
                onSuccess = { filterList ->
                    setDataSpinner(filterList)
                },
                onError = {
                    alertErrorDialog(requireContext(),it)
                }
            )

        }
    }


    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {
        when (view!!.id) {
            R.id.btnApplyFilter -> {
                dismiss()
                val bundle = Bundle()
                bundle.putString(AppConstant.PIN_CODE, binding.etZip.text.toString())
                bundle.putString(AppConstant.VILLAGE, binding.etVillage.text.toString())
                bundle.putString(AppConstant.STATE_ID, stateId)
                bundle.putString(AppConstant.CITY_ID, cityId)
                bundle.putString(AppConstant.GENDER, genderID)
                bundle.putString(AppConstant.MARITAL_STATUS, selectedMaritalStatusId)
                bundle.putString(AppConstant.PROFILE_TYPE, profileTypeId)
                bundle.putString(AppConstant.CATEGORY_ID, categoryId)
                bundle.putString(AppConstant.SUB_CATEGORY_ID, subCategoryId)
                bundle.putString(AppConstant.BUSINESS_TYPE, selectedBusinessTypeId)
                bundle.putString(AppConstant.JOB_PREFERENCE, selectedJobPreferenceId)
                bundle.putString(AppConstant.SALARY_RANGE, selectedSalaryRangeId)
                bundle.putString(AppConstant.WORK_EXPERIENCE, selectedWorkExperiencedId)

                findNavController().navigate(R.id.openSearchEmployeeScreen, bundle)
            }

            R.id.btCloseFilter -> {
                dismiss()
            }

            R.id.btnClose -> {
                dismiss()
            }


            R.id.btAdvanceFilter ->{
                if (binding.advanceFilterBox.isVisible){
                    binding.advanceFilterBox.visibility = View.GONE
                }else{
                    binding.advanceFilterBox.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun setDataSpinner(allFilterList: AllFilterList) {
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerJobPreferences,
            dataList = allFilterList.data.jobType,
            defaultTitle="All",
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = selectedJobPreferenceId,
            onItemSelected = { selectedId ->
                selectedJobPreferenceId = selectedId?.toString().toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerExperiencedBusinessType,
            dataList = allFilterList.data.businessType,
            defaultTitle="Any",
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = selectedBusinessTypeId,
            onItemSelected = { selectedId ->
                selectedBusinessTypeId = selectedId?.toString().toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerExpectedSalary,
            dataList = allFilterList.data.salaryRange,
            defaultTitle="All",
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = selectedSalaryRangeId,
            onItemSelected = { selectedId ->
                selectedSalaryRangeId = selectedId?.toString().toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerWorkExperience,
            dataList = allFilterList.data.experiences,
            defaultTitle="All",
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = selectedWorkExperiencedId,
            onItemSelected = { selectedId ->
                selectedWorkExperiencedId = selectedId?.toString().toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerMaritalStatus,
            dataList = allFilterList.data.marrital_status,
            getDisplayText = { it.name },
            defaultTitle="All",
            getId = { it.id },
            selectedValue = selectedMaritalStatusId,
            onItemSelected = { selectedId ->
                selectedMaritalStatusId = selectedId?.toString().toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinneGender,
            dataList = allFilterList.data.gender,
            getDisplayText = { it.name },
            getId = { it.id },
            defaultTitle="All",
            selectedValue = genderID,
            onItemSelected = { selectedId ->
                genderID = selectedId?.toString().toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            defaultTitle="All",
            spinner = binding.spinnerProfileType,
            dataList = allFilterList.data.profileType,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = profileTypeId,
            onItemSelected = { selectedId ->
                profileTypeId = selectedId.toString()
            })
    }


    // This Function is used for get category list form database
    private fun getCategoryList() {
        lifecycleScope.launch {
            employerViewModel.getCategoryList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(requireContext(), jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val categoryList =
                                Gson().fromJson(jsonObjectData, CategoryList::class.java)

                            AppHelper.setupSpinnerWithData(
                                context = requireContext(),
                                spinner = binding.spinnerCategory,
                                dataList = categoryList.data,
                                getDisplayText = { it.name },
                                defaultTitle="All",
                                getId = { it.id },
                                selectedValue = null,
                                onItemSelected = { selectedId ->
                                    categoryId = selectedId.toString()
                                    getSubCategoryList(categoryId)
                                })

                        } catch (e: Exception) {
                            alertErrorDialog(requireContext(),e)
                        }
                    }
                }
        }

    }

    // This Function is used for get sub category list form database
    private fun getSubCategoryList(categoryId: String) {
        lifecycleScope.launch {
            employerViewModel.getSubCategoryList(sessionManager.getBearerToken(), categoryId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(requireContext(),jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val subCategoryList =
                                Gson().fromJson(jsonObjectData, SubCategoryList::class.java)

                            AppHelper.setupSpinnerWithData(
                                context = requireContext(),
                                spinner = binding.spinnerSubCategory,
                                dataList = subCategoryList.data,
                                getDisplayText = { it.name },
                                defaultTitle="All",
                                getId = { it.id },
                                selectedValue = null,
                                onItemSelected = { selectedId ->
                                    subCategoryId = selectedId.toString()
                                })

                        } catch (e: Exception) {
                            alertErrorDialog(requireContext(),e)
                        }
                    }
                }
        }
    }

    // This Function is used for get state List from database
    private fun getStateList() {
        lifecycleScope.launch {

            employerViewModel.getStateList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = AppHelper.checkResponse(
                        context = requireContext(),
                        jsonObject = jsonObject,
                        onError = { alertErrorDialog(requireContext(), it) }
                    )
                    if (jsonObjectData != null) {
                        try {

                            val stateList = Gson().fromJson(jsonObjectData, StateList::class.java)


                            val stateNames = mutableListOf("All")
                            stateNames.addAll(stateList.data.map { it.state_name.toString() })

                            val adapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                stateNames
                            )
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.spinnerState.adapter = adapter

                            binding.spinnerState.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        parent: AdapterView<*>,
                                        view: View?,
                                        position: Int,
                                        id: Long,
                                    ) {
                                        if (position > 0) {
                                            stateId = stateList.data[position-1].id
                                            getCityList(stateId)
                                        } else {
                                            stateId = ""
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }
                        } catch (e: Exception) {
                            alertErrorDialog(requireContext(),e)
                        }
                    }
                }
        }

    }

    // This Function is used for get city List from database
    private fun getCityList(stateId: String) {
        lifecycleScope.launch {

            employerViewModel.getCityList(sessionManager.getBearerToken(), stateId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(
                        context = requireContext(),
                        jsonObject = jsonObject,
                        onError = { alertErrorDialog(requireContext(),it) }
                    )
                    if (jsonObjectData != null) {
                        try {

                            val cityList = Gson().fromJson(jsonObjectData, CityList::class.java)


                            val cityNames = mutableListOf("All")
                            cityNames.addAll(cityList.data.map { it.city_name.toString() })
                            val adapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                cityNames
                            )

                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.spinnerCity.adapter = adapter

                            binding.spinnerCity.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        parent: AdapterView<*>,
                                        view: View?,
                                        position: Int,
                                        id: Long,
                                    ) {
                                        cityId = if (position > 0) {
                                            cityList.data[position-1].id
                                        } else {
                                            ""
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }
                        } catch (e: Exception) {
                            alertErrorDialog(requireContext(),e)
                        }
                    }
                }
        }

    }




}