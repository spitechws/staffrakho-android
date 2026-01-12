package com.apanajob.view.fragment.bottomSheet

import android.annotation.SuppressLint
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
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
import android.widget.TimePicker
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.apanajob.R
import com.apanajob.view.activity.IdentityActivity
import com.apanajob.data.models.AllFilterList
import com.apanajob.data.models.CityList
import com.apanajob.data.models.StateList
import com.apanajob.databinding.FragmentBottomSheetEmployerProfileEdittDialogBinding
import com.apanajob.data.models.BaseResponse
import com.apanajob.viewModel.EmployerViewModel
import com.apanajob.utility.SessionManager
import kotlinx.coroutines.launch
import java.util.Calendar
import androidx.core.graphics.drawable.toDrawable
import com.apanajob.data.models.CategoryList
import com.apanajob.data.models.EmployerData
import com.apanajob.data.models.MyJobs
import com.apanajob.data.models.SubCategoryList
import com.apanajob.utility.AppHelper
import com.apanajob.utility.ValidationData.isNetworkAvailable


class EmployerProfileEditBottomSheet(private var employerDataModel: EmployerData?) : BottomSheetDialogFragment(), View.OnClickListener {

    lateinit var binding: FragmentBottomSheetEmployerProfileEdittDialogBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel
    var selectBusinessTypeId: String? = null
    var companyLookId: String? = null
    var selectedStateId: String? = null
    var selectCityId: String? = null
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
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentBottomSheetEmployerProfileEdittDialogBinding.inflate(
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
        loadData()
    }

    private fun loadData(){
        getCategoryList()

        binding.etName.setText(employerDataModel!!.name)
        binding.etCompanyName.setText(employerDataModel!!.companyName)
        binding.etContactNumber.text = employerDataModel!!.contactNumber
        binding.etAddress.setText(employerDataModel!!.address)
        binding.etZip.setText(employerDataModel!!.zip)
        binding.etFloor.setText(employerDataModel!!.floor)
        binding.etFromTime.text = employerDataModel!!.fromTime
        binding.etToTime.text = employerDataModel!!.toTime
        binding.etFromTimeBoys.text = employerDataModel!!.fromTimeBoys
        binding.etToTimeBoys.text = employerDataModel!!.toTimeBoys
        binding.etFromTimeGirls.text = employerDataModel!!.fromTimeGirls
        binding.etToTimeGirls.text = employerDataModel!!.toTimeGirls
        binding.etVillage.setText(employerDataModel!!.village)

        if (employerDataModel!!.openingDays.isNotEmpty() && employerDataModel!!.openingDays != "null") {
            setOpeningDays(employerDataModel!!.openingDays)
        }

        binding.btnApplyFilter.setOnClickListener(this)
        binding.btCloseFilter.setOnClickListener(this)
        binding.btnClose.setOnClickListener(this)
        binding.etFromTime.setOnClickListener(this)
        binding.etToTime.setOnClickListener(this)
        binding.etFromTimeBoys.setOnClickListener(this)
        binding.etToTimeBoys.setOnClickListener(this)
        binding.etFromTimeGirls.setOnClickListener(this)
        binding.etToTimeGirls.setOnClickListener(this)


        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        }else{
            getAllFilterList()
            getStateList()
        }
        binding.isSameAsBoy.setOnCheckedChangeListener { _, isChecked ->
            setSameAsBoy(isChecked)
        }
    }

    private  fun setSameAsBoy(isChecked: Boolean){
        if (isChecked) {
            binding.etFromTimeGirls.text = binding.etFromTimeBoys.text
            binding.etToTimeGirls.text = binding.etToTimeBoys.text
        } else {
            binding.etFromTimeGirls.text = employerDataModel!!.fromTimeGirls
            binding.etToTimeGirls.text = employerDataModel!!.toTimeGirls
        }
    }

    // This Function is used for get category list form database
    private fun getCategoryList() {
        lifecycleScope.launch {
            employerViewModel.getCategoryList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val categoryList =
                                Gson().fromJson(jsonObjectData, CategoryList::class.java)

                            AppHelper.setupSpinnerWithData(
                                context = requireContext(),
                                spinner = binding.spinnerCategory,
                                dataList = categoryList.data,
                                getDisplayText = { it.name },
                                getId = { it.id },
                                selectedValue = employerDataModel?.categoryName ?: "",
                                onItemSelected = { selectedId ->
                                    selectedCategoryId = selectedId?.toString()
                                    selectedCategoryId?.let {
                                        getSubCategoryList(
                                            it
                                        )
                                    }

                                })

                        } catch (e: Exception) {

                            AppHelper.alertErrorDialog(requireContext(), e)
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
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val subCategoryList =
                                Gson().fromJson(jsonObjectData, SubCategoryList::class.java)

                            AppHelper.setupSpinnerWithData(
                                context = requireContext(),
                                spinner = binding.spinnerSubCategory,
                                dataList = subCategoryList.data,
                                getDisplayText = { it.name },
                                getId = { it.id },
                                selectedValue = employerDataModel?.subCategoryName?:"",
                                onItemSelected = { selectedId ->
                                    selectedSubCategoryId = selectedId?.toString()
                                })

                        } catch (e: Exception) {
                            AppHelper.alertErrorDialog(requireContext(), e)
                        }
                    }
                }
        }
    }

    private fun setOpeningDays(days:String) {
        val arr = days.split(",")

        Log.e("Opening Days", arr.toString())

        for (day in arr) {

            when (day) {
                "SUN" -> {
                    binding.btDaySun.isChecked = true
                }

                "MON" -> {
                    binding.btDayMon.isChecked = true
                }

                "TUE" -> {
                    binding.btDayTue.isChecked = true
                }

                "WED" -> {
                    binding.btDayWed.isChecked = true
                }

                "THU" -> {
                    binding.btDayThu.isChecked = true
                }

                "FRI" -> {
                    binding.btDayFri.isChecked = true
                }

                "SAT" -> {
                    binding.btDaySat.isChecked = true
                }


            }

        }

    }

    override fun onClick(p0: View?) {
        when (p0!!.id) {
            R.id.btnApplyFilter -> {
                if (checkValidation()) {
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    }else{
                        updateProfile()
                    }

                }
            }

            R.id.btCloseFilter -> {
                dismiss()
            }

            R.id.btnClose -> {
                dismiss()
            }

            R.id.etFromTime -> {
                openTimePicker { selectedTime ->
                    binding.etFromTime.text = selectedTime
                }
            }

            R.id.etToTime -> {
                openTimePicker { selectedTime ->
                    binding.etToTime.text = selectedTime
                }
            }

            R.id.etFromTimeBoys -> {
                openTimePicker { selectedTime ->
                    binding.etFromTimeBoys.text = selectedTime
                }
            }

            R.id.etToTimeBoys -> {
                openTimePicker { selectedTime ->
                    binding.etToTimeBoys.text = selectedTime
                }
            }

            R.id.etFromTimeGirls -> {
                openTimePicker { selectedTime ->
                    binding.etFromTimeGirls.text = selectedTime
                }
            }

            R.id.etToTimeGirls -> {
                openTimePicker { selectedTime ->
                    binding.etToTimeGirls.text = selectedTime
                }
            }

        }
    }

    @SuppressLint("DefaultLocale")
    private fun openTimePicker(callback: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val hour = calendar[Calendar.HOUR_OF_DAY]
        val minute = calendar[Calendar.MINUTE]

        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { _: TimePicker?, selectedHour: Int, selectedMinute: Int ->
                val amPm = if (selectedHour < 12) "AM" else "PM"
                val hourIn12Format = if (selectedHour % 12 == 0) 12 else selectedHour % 12
                val formattedTime =
                    String.format("%02d:%02d %s", hourIn12Format, selectedMinute, amPm)
                callback(formattedTime)
            }, hour, minute, false // Set is24HourView to false
        )

        timePickerDialog.show()
    }


    // This Function is used for check all filed validation
    private fun checkValidation(): Boolean {
        if (binding.etCompanyName.text.isEmpty()) {
            alertErrorDialog(getString(R.string.please_fill_the_company_name))
            return false
        } else {
            return true
        }

    }

    // This Function is used for show error alert box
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

    // This Function is used for update user profile
    private fun updateProfile() {
        try{
            lifecycleScope.launch {
                employerViewModel.editEmployerProfile(
                    sessionManager.getBearerToken(),
                    binding.etCompanyName.text.toString(),
                    binding.etName.text.toString(),
                    binding.etAddress.text.toString(),
                    selectCityId,
                    binding.etZip.text.toString(),
                    selectBusinessTypeId,
                    selectedStateId,
                    binding.etFloor.text.toString(),
                    binding.etFromTime.text.toString(),
                    binding.etToTime.text.toString(),
                    binding.etFromTimeBoys.text.toString(),
                    binding.etToTimeBoys.text.toString(),
                    binding.etFromTimeGirls.text.toString(),
                    binding.etToTimeGirls.text.toString(),
                    binding.etContactNumber.text.toString(),
                    companyLookId,
                    getOpeningDays(),
                    binding.etVillage.text.toString(),
                    selectedCategoryId.toString(),
                    selectedSubCategoryId.toString(),
                )
                    .observe(viewLifecycleOwner) { jsonObject ->
                        val jsonObjectData = checkResponse(jsonObject)
                        if (jsonObjectData != null) {
                            try {
                                Toast.makeText(requireContext(), jsonObjectData["message"].asString, Toast.LENGTH_SHORT).show()
                                dismiss()
                                findNavController().navigate(R.id.openProfileScreen)
                            } catch (e: Exception) {
                                alertErrorDialog(e.toString())
                            }
                        }
                    }
            }
        }catch (ex: Exception){
            alertErrorDialog(ex.message)
        }


    }

    private fun getOpeningDays(): List<String> {
        val daysArray = mutableListOf<String>()

        if (binding.btDaySun.isChecked) {
            daysArray.add("SUN")
        }
        if (binding.btDayMon.isChecked) {
            daysArray.add("MON")
        }
        if (binding.btDayTue.isChecked) {
            daysArray.add("TUE")
        }
        if (binding.btDayWed.isChecked) {
            daysArray.add("WED")
        }
        if (binding.btDayThu.isChecked) {
            daysArray.add("THU")
        }
        if (binding.btDayFri.isChecked) {
            daysArray.add("FRI")
        }
        if (binding.btDaySat.isChecked) {
            daysArray.add("SAT")
        }

        return daysArray
    }


    // This Function is used for check api response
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
            val sharedPreferences: SharedPreferences = requireActivity().getSharedPreferences("staffAppTempStorage", Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = sharedPreferences.edit()

            editor.clear()
            editor.apply()
            val intent = Intent(requireActivity() , IdentityActivity::class.java)
            startActivity(intent)
            requireActivity().finish()

        }
        return null
    }

    // This Function is used for get All Filter List from database
    private fun getAllFilterList() {
        lifecycleScope.launch {

            employerViewModel.getAllFilterList()
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val allFilterList =
                                Gson().fromJson(jsonObjectData, AllFilterList::class.java)

                            // Set Business Type
                            val businessTypeList = mutableListOf("Select")
                            businessTypeList.addAll(allFilterList.data.businessType.map { it.name.toString() })
                            val adapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                businessTypeList
                            )
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.spinnerBusinessType.adapter = adapter
                            binding.spinnerBusinessType.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        parent: AdapterView<*>,
                                        view: View?,
                                        position: Int,
                                        id: Long,
                                    ) {
                                        selectBusinessTypeId = if (position > 0) {
                                            allFilterList.data.businessType[position - 1].id
                                        } else {
                                            ""
                                        }

                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }


                            val defaultIndex = businessTypeList.indexOf(employerDataModel!!.businessType)
                            if (defaultIndex != -1) {
                                binding.spinnerBusinessType.setSelection(defaultIndex)
                                selectBusinessTypeId = if (defaultIndex > 0) ({
                                    allFilterList.data.businessType[defaultIndex - 1].id
                                }).toString() else {
                                    null
                                }
                            }


                            // Set Company Look
                            val companyLookName = mutableListOf("Select")
                            companyLookName.addAll(allFilterList.data.companyLook.map { it.name.toString() })
                            val companyLookAdapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                companyLookName
                            )
                            companyLookAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.spinnerCompanyLook.adapter = companyLookAdapter
                            binding.spinnerCompanyLook.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        parent: AdapterView<*>,
                                        view: View?,
                                        position: Int,
                                        id: Long,
                                    ) {
                                        companyLookId = if (position > 0) {
                                            allFilterList.data.companyLook[position - 1].id
                                        } else {
                                            ""
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }


                            val defaultIndex2 = companyLookName.indexOf(employerDataModel!!.companyLook)
                            if (defaultIndex2 != -1) {
                                binding.spinnerCompanyLook.setSelection(defaultIndex2)
                                companyLookId = if (defaultIndex2 > 0) ({
                                    allFilterList.data.companyLook[defaultIndex2 - 1].id
                                }).toString() else {
                                    null
                                }
                            }

                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    // This Function is used for get state List from database
    private fun getStateList() {
        var start = 0

        lifecycleScope.launch {

            employerViewModel.getStateList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val stateList = Gson().fromJson(jsonObjectData, StateList::class.java)

                            val stateNames = mutableListOf("Select")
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
                                            selectedStateId = stateList.data[position - 1].id
                                            if (start == 0) {
                                                start = 1
                                                getCityList(stateList.data[position - 1].id, 1)
                                            } else {
                                                getCityList(stateList.data[position - 1].id, 0)
                                            }
                                        } else {
                                            selectedStateId = null
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }


                            if (employerDataModel!!.state != "") {
                                val defaultIndex = stateNames.indexOf(employerDataModel!!.state)
                                if (defaultIndex != -1) {
                                    binding.spinnerState.setSelection(defaultIndex)
                                    selectedStateId = if (defaultIndex > 0) {
                                        stateList.data[defaultIndex - 1].id
                                    } else {
                                        null
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }

    // This Function is used for get city List from database
    private fun getCityList(stateId: String, start: Int) {
        lifecycleScope.launch {

            Log.e("State Id", stateId)

            employerViewModel.getCityList(sessionManager.getBearerToken(), stateId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val cityList = Gson().fromJson(jsonObjectData, CityList::class.java)


                            val cityNames = mutableListOf("Select")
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
                                        if (position > 0) {
                                            selectCityId = cityList.data[position - 1].id
                                        } else {
                                            selectCityId != null
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }

                            if (employerDataModel!!.city != "" && start == 1) {
                                Log.e("city", employerDataModel!!.city)
                                Log.e("Sub Category List", cityNames.toString())

                                val defaultIndex = cityNames.indexOf(employerDataModel!!.city)
                                Log.e("Position", defaultIndex.toString())
                                if (defaultIndex != -1) {
                                    binding.spinnerCity.setSelection(defaultIndex)
                                    selectCityId = if (defaultIndex > 0) {
                                        cityList.data[defaultIndex - 1].id
                                    } else {
                                        null
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }
        }

    }


}