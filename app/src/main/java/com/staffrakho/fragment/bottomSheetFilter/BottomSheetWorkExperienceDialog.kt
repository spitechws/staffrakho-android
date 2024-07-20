package com.staffrakho.fragment.bottomSheetFilter


import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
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
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.staffrakho.R
import com.staffrakho.dataModel.CategoryList
import com.staffrakho.dataModel.SubCategoryList
import com.staffrakho.dataModel.WorkExperienceDataModel
import com.staffrakho.databinding.BottomSheetWorkExprienceBinding
import com.staffrakho.networkModel.BaseResponse
import com.staffrakho.networkModel.jobSeekerNetworkPanel.JobSeekerViewModel
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BottomSheetWorkExperienceDialog(private var workExperienceDataModel: WorkExperienceDataModel?) :
    BottomSheetDialogFragment(), View.OnClickListener {

    lateinit var binding: BottomSheetWorkExprienceBinding

    lateinit var sessionManager: SessionManager
    private lateinit var jobSeekerViewModel: JobSeekerViewModel

    private var selectedCategoryId: String? = null
    private var selectedSubCategoryId: String? = null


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
        binding = BottomSheetWorkExprienceBinding.inflate(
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
        binding.tvFromDate.setOnClickListener(this)
        binding.tvToDate.setOnClickListener(this)
        binding.btnApplyFilter.setOnClickListener(this)
        binding.btCloseFilter.setOnClickListener(this)
        binding.btnClose.setOnClickListener(this)

        if (workExperienceDataModel != null) {
            binding.etShopName.setText(workExperienceDataModel!!.shop_name)
            binding.etReasonForLeave.setText(workExperienceDataModel!!.reason_for_change)
            binding.etRolesResponsibilities.setText(workExperienceDataModel!!.role)
            binding.tvFromDate.text = workExperienceDataModel!!.from_date
            binding.tvToDate.text = workExperienceDataModel!!.to_date
        }

        getCategoryList()
    }


    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {
        when (view!!.id) {
            R.id.btnApplyFilter -> {
                if (checkValidation()) {
                    if (workExperienceDataModel != null) {
                        updateWorkExperience()
                    } else {
                        addWorkExperience()
                    }

                }

            }

            R.id.btCloseFilter -> {
                dismiss()
            }

            R.id.btnClose -> {
                dismiss()
            }

            R.id.tvFromDate -> {
                openDatePicker { selectedDate ->
                    binding.tvFromDate.text = selectedDate
                }
            }

            R.id.tvToDate -> {
                openDatePicker { selectedDate ->
                    binding.tvToDate.text = selectedDate
                }
            }
        }

    }

    private fun checkValidation(): Boolean {

        if (selectedCategoryId == null) {
            alertErrorDialog("Select the Category")
            return false
        } else if (selectedSubCategoryId == null) {
            alertErrorDialog("Select the Sub Category")
            return false
        } else if (binding.etShopName.text.toString().isEmpty()) {
            alertErrorDialog("Fill the Shop Name")
            return false
        } else if (binding.etReasonForLeave.text.toString().isEmpty()) {
            alertErrorDialog("Fill the Reason from leave")
            return false
        } else if (binding.etRolesResponsibilities.text.toString().isEmpty()) {
            alertErrorDialog("Fill the Roles & Responsibility")
            return false
        } else if (binding.tvFromDate.text.toString().isEmpty()) {
            alertErrorDialog("Fill the Job Start Date")
            return false
        } else if (binding.tvToDate.text.toString().isEmpty()) {
            alertErrorDialog("Fill the Job End Date")
            return false
        } else {
            return true
        }

    }

    private fun addWorkExperience() {
        lifecycleScope.launch {

            jobSeekerViewModel.addWorkExperience(
                sessionManager.getBearerToken(),
                selectedCategoryId!!,
                selectedSubCategoryId!!,
                binding.tvFromDate.text.toString(),
                binding.tvToDate.text.toString(),
                binding.etReasonForLeave.text.toString(),
                binding.etShopName.text.toString(),
                binding.etRolesResponsibilities.text.toString(),
            )
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            alertErrorDialog(jsonObjectData["message"].asString)
                            dismiss()
                            findNavController().navigate(R.id.openProfileScreen)
                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    private fun updateWorkExperience() {
        lifecycleScope.launch {

            jobSeekerViewModel.updateWorkExperience(
                sessionManager.getBearerToken(),
                workExperienceDataModel!!.id,
                selectedCategoryId!!,
                selectedSubCategoryId!!,
                binding.tvFromDate.text.toString(),
                binding.tvToDate.text.toString(),
                binding.etReasonForLeave.text.toString(),
                binding.etShopName.text.toString(),
                binding.etRolesResponsibilities.text.toString(),
            )
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            alertErrorDialog(jsonObjectData["message"].asString)
                            dismiss()
                            findNavController().navigate(R.id.openProfileScreen)
                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }


    private fun openDatePicker(callback: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(selectedYear, selectedMonth, selectedDay)
                val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val formattedDate = dateFormatter.format(selectedDate.time)
                callback(formattedDate)
            },
            year,
            month,
            day
        )

        datePickerDialog.show()
    }

    private fun getCategoryList() {
        lifecycleScope.launch {

            jobSeekerViewModel.getCategoryList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val categoryList =
                                Gson().fromJson(jsonObjectData, CategoryList::class.java)


                            val categoryName = mutableListOf("Select")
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
                                            selectedCategoryId = categoryList.data[position].id
                                            getSubCategoryList(categoryList.data[position].id)
                                        } else {
                                            selectedCategoryId = null
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {

                                    }
                                }

                            if (workExperienceDataModel != null) {
                                val defaultRelation = workExperienceDataModel!!.category
                                val defaultIndex = categoryName.indexOf(defaultRelation)
                                if (defaultIndex != -1) {
                                    binding.spinnerCategory.setSelection(defaultIndex)
                                    selectedCategoryId = defaultIndex.toString()
                                }
                            }


                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    private fun getSubCategoryList(stateId: String) {
        lifecycleScope.launch {

            Log.e("State Id", stateId)

            jobSeekerViewModel.getSubCategoryList(sessionManager.getBearerToken(), stateId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val subCategoryList =
                                Gson().fromJson(jsonObjectData, SubCategoryList::class.java)


                            val subCategoryName = mutableListOf("Select")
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
                                        if (position > 0) {
                                            selectedSubCategoryId =
                                                subCategoryList.data[position].id
                                        } else {
                                            selectedSubCategoryId = null
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }

                            if (workExperienceDataModel != null) {
                                val defaultRelation = workExperienceDataModel!!.sub_category
                                val defaultIndex = subCategoryName.indexOf(defaultRelation)
                                if (defaultIndex != -1) {
                                    binding.spinnerSubCategory.setSelection(defaultIndex)
                                    selectedSubCategoryId = defaultIndex.toString()
                                }
                            }

                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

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

        alertErrorDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertErrorDialog.show()
    }

    private fun checkResponse(jsonObject: BaseResponse<JsonObject>): JsonObject? {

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
                    alertErrorDialog(e.toString())
                }

            }
        } else {
            alertErrorDialog(jsonObject.message)
        }
        return null
    }

}