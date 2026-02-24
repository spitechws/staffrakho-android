package org.staffrakho.view.fragment.bottomSheet

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import org.staffrakho.utility.ValidationData.isNetworkAvailable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import org.staffrakho.R
import org.staffrakho.view.activity.IdentityActivity
import org.staffrakho.data.models.AllFilterList
import org.staffrakho.data.models.CategoryList
import org.staffrakho.data.models.CityList
import org.staffrakho.data.models.StateList
import org.staffrakho.data.models.SubCategoryList
import org.staffrakho.databinding.BottomSheetFilterBinding
import org.staffrakho.data.models.BaseResponse
import org.staffrakho.viewModel.JobSeekerViewModel
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isVisible
import org.staffrakho.data.models.DropdownConfig
import org.staffrakho.utility.AppHelper
import org.staffrakho.utility.AppHelper.setupSpinner

class JobFilterBottomSheet : BottomSheetDialogFragment(), View.OnClickListener {

    lateinit var binding: BottomSheetFilterBinding

    lateinit var sessionManager: SessionManager
    private lateinit var jobSeekerViewModel: JobSeekerViewModel

    private var categoryId: String = ""
    private var subCategoryId: String = ""
    private var experienceId: String? = null
    private var profileTypeId: String? = null
    private var jobType: String? = null
    private var stateId: String = ""
    private var cityId: String = ""

    private var businessType:  String? = null
    private var genderID: String? = null
    private var selectedSalaryRange:  String? = null
    private var companyLookId: String? = null
    private var selectedMaritalStatusId: String? = null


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
        binding = BottomSheetFilterBinding.inflate(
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
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]

        loadScreen()

    }

    private fun loadScreen(){
        binding.btnApplyFilter.setOnClickListener(this)
        binding.btCloseFilter.setOnClickListener(this)
        binding.btnClose.setOnClickListener(this)
        binding.btAdvanceFilter.setOnClickListener(this)
        binding.advanceFilterBox.visibility = View.GONE

        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        } else {
            getStateList()
            getCategoryList()
            getAllFilterList()
        }
    }


    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {

        when (view!!.id) {
            R.id.btnApplyFilter -> {
                dismiss()
                val bundle = Bundle()
                bundle.putString(AppConstant.JOB_TYPE, jobType)
                bundle.putString(AppConstant.CATEGORY_ID, categoryId)
                bundle.putString(AppConstant.SUB_CATEGORY_ID, subCategoryId)
                bundle.putString(AppConstant.PIN_CODE, binding.etZip.text.toString())
                bundle.putString(AppConstant.STATE_ID, stateId)
                bundle.putString(AppConstant.CITY_ID, cityId)
                bundle.putString(AppConstant.WORK_EXPERIENCE, experienceId)
                bundle.putString(AppConstant.PROFILE_TYPE, profileTypeId)
                bundle.putString(AppConstant.SUB_DISTRICT, binding.etSubDistrict.text.toString())
                bundle.putString(AppConstant.VILLAGE, binding.etVilage.text.toString())

                bundle.putString(AppConstant.GENDER, genderID)
                bundle.putString(AppConstant.SALARY_RANGE, selectedSalaryRange)
                bundle.putString(AppConstant.MARITAL_STATUS, selectedMaritalStatusId)
                bundle.putString(AppConstant.BUSINESS_TYPE, businessType)
                bundle.putString(AppConstant.COMPANY_LOOK, companyLookId)
                findNavController().navigate(R.id.openSearchJobScreen, bundle)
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

    // This Function is used for get all filter list form database
    private fun getAllFilterList() {
        lifecycleScope.launch {
            jobSeekerViewModel.getAllFilterList()
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        setDropdowns(jsonObjectData)
                    }
                }
        }
    }

    private fun setDropdowns(jsonObjectData: JsonObject) {
        try {
            val allFilterList = Gson().fromJson(jsonObjectData, AllFilterList::class.java)

            // Define dropdown data mapping
            val dropdownConfigs = listOf(
                DropdownConfig(
                    binding.spinnerJobType,
                    allFilterList.data.jobType,
                    "All",
                    "",
                    ::jobType
                ),
                DropdownConfig(
                    binding.spinnerProfileType,
                    allFilterList.data.profileType,
                    "All",
                    "",
                    ::profileTypeId
                ),
                DropdownConfig(
                    binding.spinnerExperience,
                    allFilterList.data.experiences,
                    "All",
                    "",
                    ::experienceId
                ),
                DropdownConfig(
                    binding.spinnerCompanyLook,
                    allFilterList.data.companyLook,
                    "All",
                    "",
                    ::companyLookId
                ),
                DropdownConfig(
                    binding.spinnerBusinessType,
                    allFilterList.data.businessType,
                    "All",
                    "",
                    ::selectedMaritalStatusId
                ),
                DropdownConfig(
                    binding.spinnerMaritalStatus,
                    allFilterList.data.marrital_status,
                    "All",
                    "",
                    ::selectedMaritalStatusId
                ),
                DropdownConfig(
                    binding.spinnerSalary,
                    allFilterList.data.salaryRange,
                    "All",
                    "",
                    ::selectedSalaryRange
                ),
                DropdownConfig(
                    binding.spinneGender,
                    allFilterList.data.gender,
                    "All",
                    "",
                    ::genderID
                ),
            )

            // Set up all spinners dynamically
            dropdownConfigs.forEach { (spinner, dataList, defaultLabel,preSelectedLabel, selectedIdRef) ->
                setupSpinner(requireContext(),spinner, dataList, defaultLabel, preSelectedLabel,selectedIdRef)
            }
        } catch (e: Exception) {
            AppHelper.alertErrorDialog(requireContext(), e)
        }
    }

    // This Function is used for get category list form database
    private fun getCategoryList() {
        lifecycleScope.launch {

            jobSeekerViewModel.getCategoryList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val categoryList =
                                Gson().fromJson(jsonObjectData, CategoryList::class.java)


                            val categoryName = mutableListOf("All Category")
                            categoryName.addAll(categoryList.data.map { it.name })

                            val adapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                categoryName
                            )
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.spinnerCategory.adapter = adapter

                            binding.spinnerCategory.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        parent: AdapterView<*>,
                                        view: View?,
                                        position: Int,
                                        id: Long,
                                    ) {
                                        if (position > 0) {
                                            categoryId = categoryList.data[position - 1].id
                                            getSubCategoryList(categoryList.data[position - 1].id)
                                        } else {
                                            categoryId = ""
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }


                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    // This Function is used for get sub category list form database
    private fun getSubCategoryList(stateId: String) {
        lifecycleScope.launch {

            jobSeekerViewModel.getSubCategoryList(sessionManager.getBearerToken(), stateId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val subCategoryList =
                                Gson().fromJson(jsonObjectData, SubCategoryList::class.java)


                            val subCategoryName = mutableListOf("All Sub Category")
                            subCategoryName.addAll(subCategoryList.data.map { it.name })
                            val adapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                subCategoryName
                            )

                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.spinnerSubCategory.adapter = adapter

                            binding.spinnerSubCategory.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        parent: AdapterView<*>,
                                        view: View?,
                                        position: Int,
                                        id: Long,
                                    ) {
                                        subCategoryId = if (position > 0) {
                                            subCategoryList.data[position - 1].id
                                        } else {
                                            ""
                                        }

                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }


                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    // This Function is used for get state list form database
    private fun getStateList() {
        lifecycleScope.launch {

            jobSeekerViewModel.getStateList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val stateList = Gson().fromJson(jsonObjectData, StateList::class.java)


                            val stateNames = mutableListOf("All State")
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
                                            stateId = stateList.data[position - 1].id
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
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    // This Function is used for get city list form database
    private fun getCityList(stateId: String) {
        lifecycleScope.launch {

            Log.e("State Id", stateId)

            jobSeekerViewModel.getCityList(sessionManager.getBearerToken(), stateId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val cityList = Gson().fromJson(jsonObjectData, CityList::class.java)


                            val cityNames = mutableListOf("All City")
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
                                            cityList.data[position - 1].id
                                        } else {
                                            ""
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }
                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    // This Function is used for check response of api
    fun checkResponse(jsonObject: BaseResponse<JsonObject>): JsonObject? {

        if (!jsonObject.isIsError) {
            if (jsonObject.response != null) {
                try {
                    val jsonObjectData: JsonObject = jsonObject.response!!
                    val status = jsonObjectData["success"].asBoolean

                    if (status) {
                        return jsonObjectData
                    } else {
                        alertErrorDialog(jsonObjectData["message"].asString)
                    }

                } catch (e: Exception) {
                    alertErrorDialog("Exception : $e")
                }

            }
        } else {
            Toast.makeText(requireContext(), jsonObject.message, Toast.LENGTH_SHORT).show()
            val sharedPreferences: SharedPreferences =
                requireActivity().getSharedPreferences("staffAppTempStorage", Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = sharedPreferences.edit()

            editor.clear()
            editor.apply()
            val intent = Intent(requireActivity(), IdentityActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
        return null
    }

    // This Function is used for open alert error dialog
    fun alertErrorDialog(msg: String?) {
        val alertErrorDialog = Dialog(requireActivity())
        alertErrorDialog.setCancelable(false)
        alertErrorDialog.setContentView(R.layout.alertbox_error)

        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(alertErrorDialog.window!!.attributes)

        Log.e("Error Message", msg.toString())
        alertErrorDialog.window!!.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        alertErrorDialog.window!!.attributes = layoutParams

        val tvTitle: TextView = alertErrorDialog.findViewById(R.id.tv_title)
        val btnOk: TextView = alertErrorDialog.findViewById(R.id.btn_ok)
        tvTitle.text = msg

        btnOk.setOnClickListener {
            alertErrorDialog.dismiss()
        }

        alertErrorDialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        alertErrorDialog.show()
    }

}