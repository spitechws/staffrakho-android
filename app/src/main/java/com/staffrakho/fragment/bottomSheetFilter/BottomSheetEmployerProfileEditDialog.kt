package com.staffrakho.fragment.bottomSheetFilter

import android.annotation.SuppressLint
import android.app.Dialog
import android.app.TimePickerDialog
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
import android.widget.TimePicker
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.staffrakho.R
import com.staffrakho.dataModel.AllFilterList
import com.staffrakho.dataModel.CityList
import com.staffrakho.dataModel.StateList
import com.staffrakho.databinding.FragmentBottomSheetEmployerProfileEdittDialogBinding
import com.staffrakho.networkModel.BaseResponse
import com.staffrakho.networkModel.employerNetworkPannel.EmployerViewModel
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch
import java.util.Calendar


class BottomSheetEmployerProfileEditDialog : BottomSheetDialogFragment(), View.OnClickListener {

    lateinit var binding: FragmentBottomSheetEmployerProfileEdittDialogBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel



    var selectBusinessTypeId: String? = null
    var companyLookId: String? = null
    var selectedFloorId: String? = null
    var selectedStateId: String? = null
    var selectCityId: String? = null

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
       
        binding.btnApplyFilter.setOnClickListener(this)
        binding.btCloseFilter.setOnClickListener(this)
        binding.btnClose.setOnClickListener(this)
        binding.etFromTime.setOnClickListener(this)
        binding.etToTime.setOnClickListener(this)
        binding.etFromTimeBoys.setOnClickListener(this)
        binding.etToTimeBoys.setOnClickListener(this)
        binding.etFromTimeGirls.setOnClickListener(this)
        binding.etToTimeGirls.setOnClickListener(this)

        getAllFilterList()
        getStateList()
    }

    override fun onClick(p0: View?) {
        when (p0!!.id) {
            R.id.btnApplyFilter -> {
                if (checkValidation()) {
                    updateProfile()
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
                val formattedTime =
                    String.format("%02d:%02d", selectedHour, selectedMinute)
                callback(formattedTime)
            }, hour, minute, true
        )

        timePickerDialog.show()
    }

    private fun checkValidation(): Boolean {
        if (binding.etCompanyName.text.isEmpty()) {
         alertErrorDialog("Please fill the company name")
            return false
        } else if (binding.etContactNumber.text.isEmpty()) {
         alertErrorDialog("Please fill the Contact Number")
            return false
        } else if (binding.etAddress.text.isEmpty()) {
         alertErrorDialog("Please fill the Address")
            return false
        } else if (selectedStateId != null) {
         alertErrorDialog("Please select the state")
            return false
        } else if (selectCityId != null) {
         alertErrorDialog("Please select the city")
            return false
        } else if (binding.etZip.text.isEmpty()) {
         alertErrorDialog("Please fill the zip code")
            return false
        } else  if (selectBusinessTypeId != null) {
         alertErrorDialog("Please select the business type")
            return false
        } else  if (selectedFloorId != null) {
         alertErrorDialog("Please select the floor")
            return false
        } else  if (companyLookId != null) {
         alertErrorDialog("Please select the company look")
            return false
        } else if (binding.etFromTime.text.isEmpty()) {
         alertErrorDialog("Please fill the office opening time")
            return false
        } else if (binding.etToTime.text.isEmpty()) {
         alertErrorDialog("Please fill the office close time")
            return false
        } else if (binding.etFromTimeBoys.text.isEmpty()) {
         alertErrorDialog("Please fill the office opening time for boys")
            return false
        } else if (binding.etToTimeBoys.text.isEmpty()) {
         alertErrorDialog("Please fill the office close time for boys")
            return false
        } else if (binding.etFromTimeGirls.text.isEmpty()) {
         alertErrorDialog("Please fill the office opening time for girls")
            return false
        } else if (binding.etToTimeGirls.text.isEmpty()) {
         alertErrorDialog("Please fill the office close time girls")
            return false
        } else {
            return true
        }

    }
    
    fun  alertErrorDialog(msg:String?){
        val alertErrorDialog= Dialog(requireActivity())
        alertErrorDialog.setCancelable(false)
        alertErrorDialog.setContentView(R.layout.alertbox_error)

        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(alertErrorDialog.window!!.attributes)

        Log.e("Error Message",msg.toString())
        alertErrorDialog.window!!.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        alertErrorDialog.window!!.attributes = layoutParams

        val tvTitle: TextView =alertErrorDialog.findViewById(R.id.tv_title)
        val btnOk: TextView =alertErrorDialog.findViewById(R.id.btn_ok)
        tvTitle.text=msg

        btnOk.setOnClickListener {
            alertErrorDialog.dismiss()
        }

        alertErrorDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertErrorDialog.show()
    }

    private fun updateProfile() {
        lifecycleScope.launch {
            employerViewModel.editEmployerProfile(
                sessionManager.getBearerToken(),
                binding.etCompanyName.text.toString(),
                selectCityId,
                binding.etZip.text.toString(),
                selectBusinessTypeId,
                selectedStateId,
                selectedFloorId,
                binding.etFromTime.text.toString(),
                binding.etToTime.text.toString(),
                binding.etFromTimeBoys.text.toString(),
                binding.etToTimeBoys.text.toString(),
                binding.etFromTimeGirls.text.toString(),
                binding.etToTimeGirls.text.toString(),
                binding.etContactNumber.text.toString(),
                companyLookId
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

    fun checkResponse(jsonObject : BaseResponse<JsonObject>): JsonObject? {

        if (!jsonObject.isIsError) {
            if (jsonObject.response != null) {
                try {
                    val jsonObjectData: JsonObject = jsonObject.response!!
                    val status = jsonObjectData["success"].asBoolean

                    if (status){
                        return jsonObjectData
                    }else{
                        alertErrorDialog(jsonObjectData["message"].asString)
                    }

                }catch (e:Exception){
                    alertErrorDialog("Exception : $e")
                }

            }
        } else {
            alertErrorDialog(jsonObject.message)
        }
        return null
    }

    private fun getAllFilterList() {
        lifecycleScope.launch {

            employerViewModel.getAllFilterList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val allFilterList =
                                Gson().fromJson(jsonObjectData, AllFilterList::class.java)

                            // Set Business Type
                            val businessType = mutableListOf("Select")
                            businessType.addAll(allFilterList.data.businessType.map { it.name.toString() })
                            val adapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                businessType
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
                                            allFilterList.data.businessType[position-1].id
                                        } else {
                                            null
                                        }

                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }


                            // Set Floor
                            val floorName = mutableListOf("Select")
                            floorName.addAll(allFilterList.data.floors.map { it.name.toString() })
                            val transportAdapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_item,
                                floorName
                            )
                            transportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.spinnerFloor.adapter = transportAdapter
                            binding.spinnerFloor.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        parent: AdapterView<*>,
                                        view: View?,
                                        position: Int,
                                        id: Long,
                                    ) {
                                        selectedFloorId = if (position > 0) {
                                            allFilterList.data.floors[position-1].id
                                        } else {
                                            null
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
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
                                            allFilterList.data.companyLook[position-1].id
                                        } else {
                                            null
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

    private fun getStateList() {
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
                                            selectedStateId = stateList.data[position-1].id
                                            getCityList(selectedStateId!!)
                                        } else {
                                            selectedStateId = null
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

    private fun getCityList(stateId: String) {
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
                                            selectCityId = cityList.data[position-1].id
                                        } else {
                                            selectCityId != null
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

}