package com.staffrakho.fragment.authScreens

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.staffrakho.R
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.activity.IdentityActivity
import com.staffrakho.activity.JobActivity
import com.staffrakho.databinding.FragmentRegisterBinding
import com.staffrakho.networkModel.authNetworkPannel.AuthViewModel
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager
import com.staffrakho.utility.ValidationData
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : BaseFragment(), View.OnClickListener {

    private lateinit var binding: FragmentRegisterBinding
    private lateinit var sessionManager: SessionManager

    private lateinit var authViewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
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

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    val intent = Intent(requireContext(), IdentityActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.etDob.setOnClickListener(){
            openDatePicker { selectedDate ->
                binding.etDob.text = selectedDate
            }
        }

        binding.btBack.setOnClickListener(this)
        binding.btRegisterAccount.setOnClickListener(this)
        binding.btGmailLogin.setOnClickListener(this)

        screenText()
        logInButtonClickable()
    }

    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {

        when (view!!.id) {

            R.id.btBack -> {
                val intent = Intent(requireContext(), IdentityActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }

            R.id.btRegisterAccount -> {
                if (checkValidation()) {
                    signUpAccount()
                }
            }

            R.id.btGmailLogin -> {

            }

        }

    }

    private fun signUpAccount() {

        val gender = if (binding.btMale.isChecked){
            "Male"
        }else{
            "Female"
        }

        lifecycleScope.launch {

            authViewModel.register(
                binding.etName.text.toString(),
                binding.etEmail.text.toString(),
                binding.etPhone.text.toString(),
                binding.etPassword.text.toString(),
                gender,
                binding.etDob.text.toString(),
            ).observe(viewLifecycleOwner) { jsonObject ->


                val jsonObjectData = checkResponse(jsonObject)

                if (jsonObjectData != null){
                    try {
                        Log.e("Sign Up Response",jsonObjectData.toString())
                        sessionManager.setBearerToken(jsonObjectData["data"].asJsonObject.get("token").asString)
                        Log.e("Bearer Token", sessionManager.getBearerToken())
                        userRegisterSuccessFullAlertBox()
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }

                }

            }


        }

    }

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

    private fun openHomeScreen() {
        if (sessionManager.getUserType() == AppConstant.JOB_PERSON){
            val intent = Intent(requireContext() , JobActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }else if (sessionManager.getUserType() == AppConstant.BUSINESS_PERSON){
            val intent = Intent(requireContext() , EmployerActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }else{
            sessionEndDialog(getString(R.string.userType_not_found))
        }
    }


    private fun screenText() {
        when (sessionManager.getUserType()) {
            AppConstant.JOB_PERSON -> {
                binding.tvPageDescription.text = getString(R.string.jobRegisterText)
            }

            AppConstant.BUSINESS_PERSON -> {
                binding.tvPageDescription.text = getString(R.string.businessRegisterText)
            }

            else -> {
                val intent = Intent(requireContext(), IdentityActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
        }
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


        val loginPageStartIndex = spannedString.toString().indexOf("Log in")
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

    private fun checkValidation(): Boolean {
        if (binding.etName.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_name))
            binding.etName.requestFocus()
            return false
        } else if (binding.etEmail.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_email))
            binding.etEmail.requestFocus()
            return false
        } else if (!ValidationData.isEmail(binding.etEmail.text.toString())) {
            alertErrorDialog(getString(R.string.fill_valid_email))
            return false
        } else if (binding.etPhone.text.isEmpty()) {
            alertErrorDialog(getString(R.string.fill_phone))
            binding.etEmail.requestFocus()
            return false
        } else if (!ValidationData.isPhoneNumber(binding.etPhone.text.toString())) {
            alertErrorDialog(getString(R.string.fill_valid_phone))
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
        } else if (!binding.checkbox.isChecked) {
            alertErrorDialog(getString(R.string.accept_term_condition))
            return false
        } else if (!isNetworkAvailable()) {
            alertErrorDialog(getString(R.string.no_internet))
            return false
        } else {
            return true
        }
    }


}