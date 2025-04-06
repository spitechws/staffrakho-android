package com.apanajob.view.fragment.bottomSheet


import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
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
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.apanajob.R
import com.apanajob.data.api.ApiRequestRetrofitInterface
import com.apanajob.data.models.AllFilterList
import com.apanajob.data.models.BaseResponse
import com.apanajob.data.models.CityList
import com.apanajob.data.models.StateList
import com.apanajob.databinding.BottomSheetProfileEditBinding
import com.apanajob.utility.AppHelper
import com.apanajob.utility.SessionManager
import com.apanajob.viewModel.JobSeekerViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class JobSeekerProfileEditBottomSheet(
    private val dob: String,
    val gender: String,
    private val skill: String,
    private val transportFacility: String,
    private val physicalFit: String,
    private val disability: String,
    private val profileType: String,
    private val about: String,
    private val name: String,
    private val state: String,
    private val city: String,
    private val address: String,
    private val zip: String,
    private val phone: String,
    private val role: String,
    private val subDistrict: String,
    private val village: String,
    private val age: String,
    private val disabilityDetails: String,
    private val maritalStatus: String,
    private val readyForShortTerm: String,
    private val currentJobStatus: String,
    private val workExperience: String,
    private val salaryExpectation: String,
    private val jobPreference: String,
    private val experiencedBusinessType: String,
) : BottomSheetDialogFragment(), View.OnClickListener {

    lateinit var binding: BottomSheetProfileEditBinding
    lateinit var sessionManager: SessionManager
    private lateinit var jobSeekerViewModel: JobSeekerViewModel
    var selectedTransportId: String? = null
    var selectedGenderId: String? = null
    var profileTypeId: String? = null
    var physicalFitId: String? = null
    var selectedStateId: String? = null
    var selectCityId: String? = null
    var selectedDebilityId: String? = null
    var ageRangeID: String? = null
    var selectedMaritalStatusId: String? = null
    var selectedCurrentJobStatusId: String? = null
    var readyForShortTermId: String? = null
    var workExperienceId: String? = null
    var salaryExpectationId: String? = null
    var jobPreferenceId: String? = null
    var experiencedBusinessTypeId: String? = null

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
        binding = BottomSheetProfileEditBinding.inflate(
            LayoutInflater.from(requireActivity()), container, false
        )
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.setCanceledOnTouchOutside(false)
        loadScreen()
    }

    private fun loadScreen() {

        if (!isNetworkAvailable()) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.no_internet))
        } else {
            sessionManager = SessionManager(requireContext())
            jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]

            binding.tvDate.setOnClickListener(this)
            binding.btnApplyFilter.setOnClickListener(this)
            binding.btCloseFilter.setOnClickListener(this)
            binding.btnClose.setOnClickListener(this)
            binding.tvDate.text = dob
            binding.etSkill.setText(skill)
            binding.etBio.setText(about)
            binding.etFullName.setText(name)
            binding.etAddress.setText(address)
            binding.etZip.setText(zip)
            binding.etRole.setText(role)
            binding.etSubDistrict.setText(subDistrict)
            binding.etVilage.setText(village)
            binding.etDetailofDisability.setText(disabilityDetails)
            binding.etContactNumber.text = phone

            AppHelper.getAllDataDropdown<AllFilterList>(
                context = requireContext(),
                lifecycleOwner = viewLifecycleOwner,
                scope = lifecycleScope,
                token = sessionManager.getBearerToken(),
                fetcher = { token -> jobSeekerViewModel.getAllFilterList(token) },
                onSuccess = { filterList ->
                    setDataSpinner(filterList)
                },
                onError = {
                    AppHelper.alertErrorDialog(requireContext(),it)
                }
            )
            getStateList()
        }
    }

    private fun setDataSpinner(allFilterList: AllFilterList) {
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerMaritalStatus,
            dataList = allFilterList.data.marrital_status,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = maritalStatus,
            onItemSelected = { selectedId ->
                selectedMaritalStatusId = selectedId?.toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerAge,
            dataList = allFilterList.data.age_range,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = age,
            onItemSelected = { selectedId ->
                ageRangeID = selectedId?.toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerShortTermJob,
            dataList = allFilterList.data.yes_no_array,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = readyForShortTerm,
            onItemSelected = { selectedId ->
                readyForShortTermId = selectedId?.toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerProfileType,
            dataList = allFilterList.data.profileType,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = profileType,
            onItemSelected = { selectedId ->
                profileTypeId = selectedId?.toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerPhysicallyFit,
            dataList = allFilterList.data.physicalFit,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = physicalFit,
            onItemSelected = { selectedId ->
                physicalFitId = selectedId?.toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerTransportFacility,
            dataList = allFilterList.data.transportFacility,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = transportFacility,
            onItemSelected = { selectedId ->
                selectedTransportId = selectedId?.toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerGender,
            dataList = allFilterList.data.gender,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = gender,
            onItemSelected = { selectedId ->
                selectedGenderId = selectedId?.toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerCurrentJobStatus,
            dataList = allFilterList.data.job_looking_status,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = currentJobStatus,
            onItemSelected = { selectedId ->
                selectedCurrentJobStatusId = selectedId?.toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerWorkExperience,
            dataList = allFilterList.data.experiences,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = workExperience,
            onItemSelected = { selectedId ->
                workExperienceId = selectedId?.toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerJobPreferences,
            dataList = allFilterList.data.jobType,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = jobPreference,
            onItemSelected = { selectedId ->
                jobPreferenceId = selectedId?.toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerExpectedBusinessType,
            dataList = allFilterList.data.businessType,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = experiencedBusinessType,
            onItemSelected = { selectedId ->
                experiencedBusinessTypeId = selectedId?.toString()
            })
        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerExpectedSalary,
            dataList = allFilterList.data.salaryRange,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = salaryExpectation,
            onItemSelected = { selectedId ->
                salaryExpectationId = selectedId?.toString()
            })

        AppHelper.setupSpinnerWithData(
            context = requireContext(),
            spinner = binding.spinnerDisability,
            dataList = allFilterList.data.yes_no_array,
            getDisplayText = { it.name },
            getId = { it.id },
            selectedValue = disability,
            onItemSelected = { selectedId ->
                selectedDebilityId = selectedId?.toString()
                if (selectedDebilityId == "Yes") {
                    binding.DetailofDisabilityHead.visibility = View.VISIBLE
                    binding.etDetailofDisability.visibility = View.VISIBLE
                    binding.etDetailofDisability.text = null
                } else {
                    binding.DetailofDisabilityHead.visibility = View.GONE
                    binding.etDetailofDisability.visibility = View.GONE
                    binding.etDetailofDisability.text = null
                }
            })
    }



    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {
        when (view!!.id) {
            R.id.btnApplyFilter -> {
                if (checkValidation()) {
                    if (!isNetworkAvailable()) {
                        AppHelper.alertErrorDialog(requireContext(),getString(R.string.no_internet))
                    } else {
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

            R.id.tvDate -> {
                openDatePicker { selectedDate ->
                    binding.tvDate.text = selectedDate
                }
            }
        }

    }

    // This Function is used for check validation in all field
    private fun checkValidation(): Boolean {
        if (binding.tvDate.text.isEmpty()) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.fill_the_date_of_birth))
            return false
        } else if (binding.etRole.text.isEmpty()) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.fill_user_role))
            return false
        } else if (selectedGenderId == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.select_gender))
            return false
        } else if (selectedStateId == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.please_select_the_state))
            return false
        } else if (selectCityId == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.please_select_the_city))
            return false
        } else if (binding.etAddress.text.isEmpty()) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.fill_the_address))
            return false
        } else if (binding.etZip.text.isEmpty()) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.please_fill_the_zip_code))
            return false
        } else if (binding.etSkill.text.isEmpty()) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.fill_the_skills))
            return false
        } else if (selectedTransportId == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.please_select_transport_facility))
            return false
        } else if (selectedMaritalStatusId == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.please_select_the_marital_status))
            return false
        } else if (ageRangeID == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.please_select_the_age_range))
            return false
        } else if (physicalFitId == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.select_the_physically_fit))
            return false
        } else if (selectedDebilityId == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.select_the_disability))
            return false
        } else if (profileTypeId == null) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.select_the_profile_type))
            return false
        } else if (binding.etBio.text.isEmpty()) {
            AppHelper.alertErrorDialog(requireContext(),getString(R.string.fill_the_bio))
            return false
        } else {
            return true
        }


    }


    private fun updateProfile() {
        jobSeekerViewModel.editProfile(
            sessionManager.getBearerToken(),
            binding.etFullName.text.toString(),
            binding.tvDate.text.toString(),
            selectedGenderId,
            selectedStateId,
            selectCityId,
            binding.etAddress.text.toString(),
            binding.etZip.text.toString(),
            binding.etSkill.text.toString(),
            selectedTransportId,
            physicalFitId,
            selectedDebilityId,
            profileTypeId,
            binding.etBio.text.toString(),
            binding.etRole.text.toString(),
            binding.etSubDistrict.text.toString(),
            binding.etDetailofDisability.text.toString(),
            ageRangeID,
            binding.etVilage.text.toString(),
            selectedMaritalStatusId,
            selectedCurrentJobStatusId,
            readyForShortTerm,
            workExperienceId,
            salaryExpectationId,
            jobPreferenceId,
            experiencedBusinessTypeId
        )
        jobSeekerViewModel.userProfile.observe(viewLifecycleOwner) { response ->
            if (response.success==true) {
                // Success response
                val json = response.data
                val message = json?.get("message")?.asString ?: "Profile updated!"
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                dismiss()
                findNavController().navigate(R.id.openProfileScreen)
            } else {
                // Error case
                Toast.makeText(requireContext(), response?.message ?: "Something went wrong", Toast.LENGTH_SHORT).show()
            }
        }
    }




    // This Function is used for get state list from database
    private fun getStateList() {
        var start = 0
        lifecycleScope.launch {

            jobSeekerViewModel.getStateList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = AppHelper.checkResponse(
                        context = requireContext(),
                        jsonObject = jsonObject,
                        onError = {  AppHelper.alertErrorDialog(requireContext(),it) }
                    )
                    if (jsonObjectData != null) {
                        try {

                            val stateList = Gson().fromJson(jsonObjectData, StateList::class.java)

                            val stateNames = mutableListOf("Select")
                            stateNames.addAll(stateList.data.map { it.state_name.toString() })

                            val adapter = ArrayAdapter(
                                requireContext(), android.R.layout.simple_spinner_item, stateNames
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

                            if (state != "") {
                                val defaultIndex = stateNames.indexOf(state)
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
                            AppHelper.alertErrorDialog(requireContext(),e.toString())
                        }
                    }
                }
        }

    }

    // This Function is used for get city list from database
    private fun getCityList(stateId: String, start: Int) {
        lifecycleScope.launch {

            Log.e("State Id", stateId)

            jobSeekerViewModel.getCityList(sessionManager.getBearerToken(), stateId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = AppHelper.checkResponse(
                        context = requireContext(),
                        jsonObject = jsonObject,
                        onError = {  AppHelper.alertErrorDialog(requireContext(),it) }
                    )
                    if (jsonObjectData != null) {
                        try {

                            val cityList = Gson().fromJson(jsonObjectData, CityList::class.java)


                            val cityNames = mutableListOf("Select")
                            cityNames.addAll(cityList.data.map { it.city_name.toString() })
                            val adapter = ArrayAdapter(
                                requireContext(), android.R.layout.simple_spinner_item, cityNames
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

                            if (city != "" && start == 1) {
                                val defaultIndex = cityNames.indexOf(city)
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
                            AppHelper.alertErrorDialog(requireContext(),e.toString())
                        }
                    }
                }
        }

    }

    // This Function is used for open date picker dialog
    private fun openDatePicker(callback: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(selectedYear, selectedMonth, selectedDay)
                val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val formattedDate = dateFormatter.format(selectedDate.time)
                callback(formattedDate)
            }, year, month, day
        )

        datePickerDialog.show()
    }



    fun isNetworkAvailable(): Boolean {
        val connectivityManager =
            requireActivity().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val capabilities =
                connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
            if (capabilities != null) {
                when {
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                        return true
                    }

                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                        return true
                    }

                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                        return true
                    }
                }
            }
        } else {
            val activeNetworkInfo = connectivityManager.activeNetworkInfo
            if (activeNetworkInfo != null && activeNetworkInfo.isConnected) {
                return true
            }
        }
        return false
    }

}