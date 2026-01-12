package com.apanajob.view.fragment.auth

// Note: Google Sign-In classes show deprecation warnings but are still functional.
// Google has not provided a replacement API yet. These warnings will be addressed
// when Google releases the migration path.

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.HideReturnsTransformationMethod
import android.text.method.LinkMovementMethod
import android.text.method.PasswordTransformationMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.apanajob.R
import com.apanajob.view.activity.EmployerHomeActivity
import com.apanajob.view.activity.IdentityActivity
import com.apanajob.view.activity.JobseekerHomeActivity
import com.apanajob.databinding.FragmentRegisterBinding
import com.apanajob.viewModel.AuthViewModel
import com.apanajob.viewModel.CommonViewModel
import com.apanajob.viewModel.JobSeekerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.AppHelper
import com.apanajob.utility.BaseFragment
import com.apanajob.utility.SessionManager
import com.apanajob.utility.ValidationData
import com.apanajob.utility.ValidationData.isNetworkAvailable
import com.apanajob.view.BaseApplication
import com.apanajob.data.models.CityList
import com.apanajob.data.models.StateList
import com.google.gson.Gson
import kotlinx.coroutines.launch

class RegisterFragment : BaseFragment(), View.OnClickListener {

    private lateinit var binding: FragmentRegisterBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var authViewModel: AuthViewModel
    private lateinit var commonViewModel: CommonViewModel
    private lateinit var jobSeekerViewModel: JobSeekerViewModel
    private var confirmEye = false
    private var eye = false
    private lateinit var activityResultLauncher: ActivityResultLauncher<Intent>
    private var selectedStateId: String? = null
    private var selectedCityId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentRegisterBinding.inflate(
            LayoutInflater.from(requireActivity()),
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        commonViewModel = ViewModelProvider(this)[CommonViewModel::class.java]
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]
        loadScreen()
    }

    private fun loadScreen() {
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openSignInScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        activityResultLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                try {
                    when (result.resultCode) {
                        Activity.RESULT_OK -> {
                            result.data?.let { data ->
                                Log.e("Result Code ", result.toString())
                                val task = GoogleSignIn.getSignedInAccountFromIntent(data)
                                val account: GoogleSignInAccount? =
                                    task.getResult(ApiException::class.java)

                                if (account != null) {
                                    if (isNetworkAvailable(requireActivity())) {
                                        Log.e("Google Sign In Email", account.email.toString())
                                        getDeviceToken(account.displayName!!, account.email!!)
                                    } else {
                                        alertErrorDialog(getString(R.string.no_internet))
                                    }
                                } else {
                                    alertErrorDialog("Gmail Not Found !")
                                }
                            } ?: run {
                                alertErrorDialog("Gmail Not Found !")
                            }
                        }
                        Activity.RESULT_CANCELED -> {
                            alertErrorDialog("Sign in failed !")
                            Log.e("Social Login", "User canceled autocomplete")
                        }
                        else -> {
                            alertErrorDialog("Sign in failed !")
                            Log.e("Auth Error", result.resultCode.toString())
                        }
                    }
                } catch (e: Exception) {
                    alertErrorDialog(e.toString())
                    Log.e("Auth Error", result.resultCode.toString())
                }
            }


        //set hint text
        AppHelper.setTextViewHint(
            requireContext(),
            binding.txtComponentConfirmPassword,
            getString(R.string.confirmPassword),
            true,
            getString(R.string.fill_password)
        )

        AppHelper.setTextViewHint(
            requireContext(),
            binding.txtComponentPassword,
            getString(R.string.password),
            true,
            getString(R.string.fill_password)
        )


        binding.etDob.setOnClickListener(this)
        binding.btBack.setOnClickListener(this)
        binding.btRegisterAccount.setOnClickListener(this)
        binding.btGmailLogin.setOnClickListener(this)
        binding.confirmEye.setOnClickListener(this)
        binding.Eye.setOnClickListener(this)
        screenText()
        setupLocationDropdowns()
        logInButtonClickable()
        setupTermsAndConditionsText()
    }

    private fun setupLocationDropdowns() {
        // State/City should be available for both Job Seeker and Employer signup
        getStateListForRegister()
    }

    private fun getStateListForRegister() {
        var start = 0
        lifecycleScope.launch {
            jobSeekerViewModel.getStateList(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = AppHelper.checkResponse(
                        context = requireContext(),
                        jsonObject = jsonObject,
                        onError = { AppHelper.alertErrorDialog(requireContext(), it) }
                    )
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
                                            selectedCityId = null
                                            if (start == 0) {
                                                start = 1
                                                getCityListForRegister(stateList.data[position - 1].id)
                                            } else {
                                                getCityListForRegister(stateList.data[position - 1].id)
                                            }
                                        } else {
                                            selectedStateId = null
                                            selectedCityId = null
                                            // Clear city spinner
                                            val emptyCityAdapter = ArrayAdapter(
                                                requireContext(),
                                                android.R.layout.simple_spinner_item,
                                                listOf("Select")
                                            )
                                            emptyCityAdapter.setDropDownViewResource(
                                                android.R.layout.simple_spinner_dropdown_item
                                            )
                                            binding.spinnerCity.adapter = emptyCityAdapter
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }
                        } catch (e: Exception) {
                            AppHelper.alertErrorDialog(requireContext(), e)
                        }
                    }
                }
        }
    }

    private fun getCityListForRegister(stateId: String) {
        lifecycleScope.launch {
            jobSeekerViewModel.getCityList(sessionManager.getBearerToken(), stateId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = AppHelper.checkResponse(
                        context = requireContext(),
                        jsonObject = jsonObject,
                        onError = { AppHelper.alertErrorDialog(requireContext(), it) }
                    )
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
                                        selectedCityId = if (position > 0) {
                                            cityList.data[position - 1].id
                                        } else {
                                            null
                                        }
                                    }

                                    override fun onNothingSelected(parent: AdapterView<*>) {
                                        // Do nothing
                                    }
                                }
                        } catch (e: Exception) {
                            AppHelper.alertErrorDialog(requireContext(), e)
                        }
                    }
                }
        }
    }

    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {

        when (view!!.id) {

            R.id.etDob -> {
                openDatePicker { selectedDate ->
                    binding.etDob.text = selectedDate
                }
            }

            R.id.btBack -> {
                findNavController().navigate(R.id.openSignInScreen)
            }

            R.id.btRegisterAccount -> {
                if (sessionManager.getUserType() == AppConstant.JOB_PERSON) {
                    if (checkValidation()) {
                        signUpAccount()
                    }
                } else {
                    if (checkValidationForEmployer()) {
                        employerRegister()
                    }
                }
            }

            R.id.btGmailLogin -> {
                if (!isNetworkAvailable(requireActivity())) {
                    alertErrorDialog(getString(R.string.no_internet))
                } else {
                    binding.tvProgressBar.visibility = View.VISIBLE
                    val mGoogleSignInClient = GoogleSignIn.getClient(
                        requireActivity(),
                        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                            .requestEmail()
                            .build()
                    )

                    mGoogleSignInClient.signOut().addOnCompleteListener(requireActivity()) {
                        val signInIntent: Intent = mGoogleSignInClient.signInIntent
                        activityResultLauncher.launch(signInIntent)
                    }
                }
            }

            R.id.Eye -> {
                if (eye) {
                    eye = false
                    binding.Eye.setImageResource(R.drawable.hidepass_icon)
                    binding.etPassword.transformationMethod =
                        PasswordTransformationMethod.getInstance()
                } else {
                    eye = true
                    binding.Eye.setImageResource(R.drawable.showpass_icon)
                    binding.etPassword.transformationMethod =
                        HideReturnsTransformationMethod.getInstance()
                }

            }

            R.id.confirmEye -> {
                if (confirmEye) {
                    confirmEye = false
                    binding.confirmEye.setImageResource(R.drawable.hidepass_icon)
                    binding.etConfirmPassword.transformationMethod =
                        PasswordTransformationMethod.getInstance()

                } else {
                    confirmEye = true
                    binding.confirmEye.setImageResource(R.drawable.showpass_icon)
                    binding.etConfirmPassword.transformationMethod =
                        HideReturnsTransformationMethod.getInstance()
                }

            }


        }
    }

    // This function is use for check validation in all screen field of Employer
    private fun checkValidationForEmployer(): Boolean {
        if (binding.etName.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_name))
            binding.etName.requestFocus()
            return false
        } else if (binding.etEmail.text.isNotEmpty() && !ValidationData.isEmail(binding.etEmail.text.toString())) {
            alertErrorDialog(getString(R.string.fill_valid_email))
            binding.etEmail.requestFocus()
            return false
        } else if (binding.etPhone.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_phone))
            binding.etEmail.requestFocus()
            return false
        } else if (!ValidationData.isPhoneNumber(binding.etPhone.text.toString())) {
            alertErrorDialog(getString(R.string.fill_valid_phone))
            return false
        } else if (selectedStateId == null) {
            alertErrorDialog(getString(R.string.please_select_the_state))
            return false
        } else if (selectedCityId == null) {
            alertErrorDialog(getString(R.string.please_select_the_city))
            return false
        } else if (binding.etCompnayName.text.toString().isEmpty()) {
            alertErrorDialog("Please enter the company name ")
            return false
        } else if (binding.etPassword.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_password))
            binding.etPassword.requestFocus()
            return false
        } else if (binding.etPassword.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_password))
            return false
        } else if (binding.etPassword.text.toString() != binding.etConfirmPassword.text.toString()) {
            alertErrorDialog(getString(R.string.confirm_password_validation_text))
            return false
        } else if (!binding.cbTermsConditions.isChecked) {
            alertErrorDialog(getString(R.string.accept_term_condition))
            return false
        } else if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
            return false
        } else {
            return true
        }

    }

    // This function is used for get otp for register and open verification screeen
    private fun signUpAccount() {
        val gender = if (binding.btMale.isChecked) {
            "male"
        } else {
            "female"
        }

        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            authViewModel.register(
                binding.etName.text.toString(),
                binding.etEmail.text.toString(),
                binding.etPhone.text.toString(),
                binding.etPassword.text.toString(),
                gender,
                binding.etDob.text.toString(),
                binding.etOTP.text.toString(),
                selectedStateId,
                selectedCityId,
            ).observe(viewLifecycleOwner) { jsonObject ->

                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)             
                    if (jsonObjectData != null) {
                        try {
                            binding.otpBox.visibility = View.VISIBLE
                            Log.e("Sign Up Response", jsonObjectData.toString())
                            
                            if (jsonObjectData.has("data") && !jsonObjectData["data"].isJsonNull) {
                                val data = jsonObjectData["data"].asJsonObject
                                sessionManager.setUserID(data["id"].asString)
                                sessionManager.setBearerToken(data["token"].asString)
                                sessionManager.setUserType(data["user_type"].asString)
                                Log.e("Token", sessionManager.getBearerToken())
                                
                                userRegisterSuccessFullAlertBox()
                            } else {
                                alertErrorDialog(jsonObjectData["message"].asString)
                            }
                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                            binding.otpBox.visibility = View.GONE
                        }
                    }

            }


        }

    }

    // This function is used for get otp for register and open verification screeen
    private fun employerRegister() {

        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            authViewModel.employerRegister(
                binding.etName.text.toString(),
                binding.etEmail.text.toString(),
                binding.etPhone.text.toString(),
                binding.etPassword.text.toString(),
                binding.etCompnayName.text.toString(),
                binding.etOTP.text.toString(),
                selectedStateId,
                selectedCityId
            ).observe(viewLifecycleOwner) { jsonObject ->

                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)

                if (jsonObjectData != null) {
                    try {
                        binding.otpBox.visibility=View.VISIBLE
                        Log.e("Sign Up Response", jsonObjectData.toString())
                        if (jsonObjectData.has("data") && !jsonObjectData["data"].isJsonNull) {
                            val data = jsonObjectData["data"].asJsonObject
                            sessionManager.setUserID(data["id"].asString)
                            sessionManager.setBearerToken(data["token"].asString)
                            sessionManager.setUserType(data["user_type"].asString)
                            Log.e("Token", sessionManager.getBearerToken())
                            
                            userRegisterSuccessFullAlertBox()
                        } else {
                            alertErrorDialog(jsonObjectData["message"].asString)
                        }
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                        binding.otpBox.visibility=View.GONE
                    }

                }

            }

        }

        }

    // This function is used to show Terms and Conditions dialog
    private fun showTermsAndConditionsDialog() {
        val termsDialog = Dialog(requireContext())
        termsDialog.setContentView(R.layout.dialog_terms_conditions)
        termsDialog.setCancelable(true)

        termsDialog.window?.let { window ->
            val layoutParams = window.attributes
            layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT
            layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            window.attributes = layoutParams
        }

        val tvTitle: TextView = termsDialog.findViewById(R.id.tv_title)
        val tvContent: TextView = termsDialog.findViewById(R.id.tv_content)
        val btnClose: TextView = termsDialog.findViewById(R.id.btn_close)

        btnClose.setOnClickListener {
            termsDialog.dismiss()
        }

        termsDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        termsDialog.show()

        // Load CMS content
        lifecycleScope.launch {
            commonViewModel.getCMSByPageName("terms_conditions")
                .observe(viewLifecycleOwner) { jsonObject ->
                    if (!jsonObject.isIsError) {
                        if (jsonObject.response != null) {
                            try {
                                val jsonObjectData: com.google.gson.JsonObject = jsonObject.response!!
                                val status = jsonObjectData["success"].asBoolean
                                if (status) {
                                    val data = jsonObjectData["data"].asJsonObject
                                    tvTitle.text = data["page_title"].asString
                                    // Display HTML content using htmlToPlainText helper
                                    tvContent.text = htmlToPlainText(data["page_content"].asString)
                                } else {
                                    alertErrorDialog(jsonObjectData["message"].asString)
                                    termsDialog.dismiss()
                                }
                            } catch (e: Exception) {
                                alertErrorDialog("Failed to load terms and conditions: ${e.message}")
                                termsDialog.dismiss()
                            }
                        } else {
                            alertErrorDialog("Failed to load terms and conditions")
                            termsDialog.dismiss()
                        }
                    } else {
                        alertErrorDialog(jsonObject.message)
                        termsDialog.dismiss()
                    }
                }
        }
    }

    // This function is used for register successFull Alert Box
    private fun userRegisterSuccessFullAlertBox() {
        val postDialog = Dialog(requireContext())
        postDialog.setContentView(R.layout.alert_dialog_successful_sign_up)
        postDialog.setCancelable(true)

        val submit: TextView = postDialog.findViewById(R.id.btn_okay)

        submit.setOnClickListener {
            postDialog.dismiss()
            openHomeScreen()
        }

        postDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        postDialog.show()
    }

    // This function is used for open Home Panel
    private fun openHomeScreen() {
        if (sessionManager.getUserType() == AppConstant.JOB_PERSON) {
            val intent = Intent(requireContext(), JobseekerHomeActivity::class.java)
            intent.putExtra(AppConstant.OPEN_PROFILE_ON_START, true)
            startActivity(intent)
            requireActivity().finish()
        } else if (sessionManager.getUserType() == AppConstant.BUSINESS_PERSON) {
            val intent = Intent(requireContext(), EmployerHomeActivity::class.java)
            intent.putExtra(AppConstant.OPEN_PROFILE_ON_START, true)
            startActivity(intent)
            requireActivity().finish()
        } else {
            sessionEndDialog(getString(R.string.userType_not_found))
        }
    }

    // This function is used for Set Screen
    private fun screenText() {
        when (sessionManager.getUserType()) {
            AppConstant.JOB_PERSON -> {
                binding.genderLable.visibility = View.VISIBLE
                binding.genderBox.visibility = View.VISIBLE
                binding.dobLable.visibility = View.VISIBLE
                binding.dobBox.visibility = View.VISIBLE
                binding.tvCompanyHead.visibility = View.GONE
                binding.companyBox.visibility = View.GONE
                binding.btGmailLogin.visibility = View.GONE
                binding.tvPageDescription.text = getString(R.string.jobRegisterText)
            }

            AppConstant.BUSINESS_PERSON -> {
                binding.genderLable.visibility = View.GONE
                binding.genderBox.visibility = View.GONE
                binding.dobLable.visibility = View.GONE
                binding.dobBox.visibility = View.GONE
                binding.tvCompanyHead.visibility = View.VISIBLE
                binding.companyBox.visibility = View.VISIBLE
                binding.btGmailLogin.visibility = View.GONE
                binding.tvPageDescription.text = getString(R.string.businessRegisterText)
            }

            else -> {
                val intent = Intent(requireContext(), IdentityActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
        }
    }

    // This function is used to setup Terms and Conditions text with clickable link
    private fun setupTermsAndConditionsText() {
        val termsText = getString(R.string.i_agree_to_accept_terms_and_conditions)
        val clickHereText = getString(R.string.click_here)
        val fullText = "$termsText $clickHereText"
        
        val spannedString = SpannableString(fullText)
        
        val clickableSpan = object : ClickableSpan() {
            override fun onClick(p0: View) {
                if (isNetworkAvailable(requireActivity())) {
                    showTermsAndConditionsDialog()
                } else {
                    alertErrorDialog(getString(R.string.no_internet))
                }
            }
            
            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = ContextCompat.getColor(requireContext(), R.color.blueTextColor)
                ds.isUnderlineText = false
                ds.typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
        }
        
        val linkStartIndex = fullText.indexOf(clickHereText)
        val linkEndIndex = linkStartIndex + clickHereText.length
        
        spannedString.setSpan(
            clickableSpan,
            linkStartIndex,
            linkEndIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        
        binding.tvTermsText.text = spannedString
        binding.tvTermsText.movementMethod = LinkMovementMethod.getInstance()
    }

    // This function is used for log in button Clickable
    private fun logInButtonClickable() {

        val spannedString = SpannableString(getString(R.string.login_account))

        val loginPageStart = object : ClickableSpan() {

            override fun onClick(p0: View) {
                findNavController().navigate(R.id.openSignInScreen)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = ContextCompat.getColor(requireContext(), R.color.blueTextColor)
                ds.isUnderlineText = false
            }

        }


        val loginPageStartIndex = spannedString.toString().indexOf(getString(R.string.login))
        val loginPageEndIndex = loginPageStartIndex + "Log in".length



        spannedString.setSpan(
            loginPageStart,
            loginPageStartIndex,
            loginPageEndIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.btOpenLoginScreen.text = spannedString
        binding.btOpenLoginScreen.movementMethod = LinkMovementMethod.getInstance()
    }

    // This function is use for check validation in all screen field for jobSkeer
    private fun checkValidation(): Boolean {
        if (binding.etName.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_name))
            binding.etName.requestFocus()
            return false
        } else if (binding.etEmail.text.isNotEmpty() && !ValidationData.isEmail(binding.etEmail.text.toString())) {
            alertErrorDialog(getString(R.string.fill_valid_email))
            binding.etName.requestFocus()
            return false
        } else if (binding.etPhone.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_phone))
            binding.etPhone.requestFocus()
            return false
        } else if (!ValidationData.isPhoneNumber(binding.etPhone.text.toString())) {
            alertErrorDialog(getString(R.string.fill_valid_phone))
            return false
        } else if (selectedStateId == null) {
            alertErrorDialog(getString(R.string.please_select_the_state))
            return false
        } else if (selectedCityId == null) {
            alertErrorDialog(getString(R.string.please_select_the_city))
            return false
        } else if (!binding.btMale.isChecked && !binding.btFemale.isChecked) {
            alertErrorDialog(getString(R.string.select_gender))
            return false
        } else if (binding.etDob.text.toString().isEmpty()) {
            alertErrorDialog(getString(R.string.select_dob))
            return false
        } else if (binding.etPassword.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_password))
            binding.etPassword.requestFocus()
            return false
        } else if (!ValidationData.passCheck(binding.etPassword.text.toString())) {
            alertErrorDialog(getString(R.string.password_validation_text))
            return false
        } else if (binding.etPassword.text.toString() != binding.etConfirmPassword.text.toString()) {
            alertErrorDialog(getString(R.string.confirm_password_validation_text))
            return false
        } else if (!binding.cbTermsConditions.isChecked) {
            alertErrorDialog(getString(R.string.accept_term_condition))
            return false
        } else if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
            return false
        } else {
            return true
        }
    }

    // This function is used for get device token of firebase
    private fun getDeviceToken(displayName: String, email: String) {
        // Firebase Messaging removed - calling social login directly with empty token
        // If your backend requires a device token, you may need to add Firebase Messaging back
        socialLogIn(displayName, email, "")
    }

    // This function is used for social login
    private fun socialLogIn(name: String, email: String, token: String) {
        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            authViewModel.socialLogIn(
                name,
                email,
                "google",
                token,
                "seeker",
            ).observe(viewLifecycleOwner) { jsonObject ->
                binding.tvProgressBar.visibility = View.GONE
                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {
                    try {
                        val data = jsonObjectData["data"].asJsonObject
                        sessionManager.setUserID(data["id"].asString)
                        sessionManager.setBearerToken(data["token"].asString)
                        sessionManager.setUserType(data["user_type"].asString)
                        Log.e("Token", sessionManager.getBearerToken())
                        
                        userRegisterSuccessFullAlertBox()
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }
            }

        }
    }

}