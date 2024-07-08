package com.urwayittech.staffrakho.fragment.authScreens

import android.annotation.SuppressLint
import android.content.Intent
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
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.activity.IdentityActivity
import com.urwayittech.staffrakho.databinding.FragmentRegisterBinding
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.SessionManager
import com.urwayittech.staffrakho.utility.ValidationData

class RegisterFragment : Fragment(), View.OnClickListener {

    private lateinit var binding: FragmentRegisterBinding
    private lateinit var sessionManager: SessionManager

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

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    val intent = Intent(requireContext(), IdentityActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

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
                    val bundle = Bundle()
                    bundle.putString(AppConstant.SOURCE_FRAGMENT, AppConstant.REGISTRATION_SCREEN)
                    bundle.putString(AppConstant.EMAIL, binding.etEmail.text.toString())
                    bundle.putString(AppConstant.OTP, "1234")
                    findNavController().navigate(R.id.openOtpVerificationScreen, bundle)
                }
            }

            R.id.btGmailLogin -> {

            }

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
            sessionManager.alertErrorDialog(getString(R.string.fill_name))
            binding.etName.requestFocus()
            return false
        } else if (binding.etEmail.text.isEmpty()) {
            sessionManager.alertErrorDialog(getString(R.string.fill_email))
            binding.etEmail.requestFocus()
            return false
        } else if (!ValidationData.isEmail(binding.etEmail.text.toString())) {
            sessionManager.alertErrorDialog(getString(R.string.fill_valid_email))
            return false
        } else if (binding.etPassword.text.isEmpty()) {
            sessionManager.alertErrorDialog(getString(R.string.fill_password))
            binding.etPassword.requestFocus()
            return false
        } else if (!ValidationData.passCheck(binding.etPassword.text.toString())) {
            sessionManager.alertErrorDialog(getString(R.string.password_validation_text))
            return false
        } else if (binding.etPassword.text.toString() != binding.etConfirmPassword.text.toString()) {
            sessionManager.alertErrorDialog(getString(R.string.confirm_password_validation_text))
            return false
        } else if (!binding.checkbox.isChecked) {
            sessionManager.alertErrorDialog(getString(R.string.accept_term_condition))
            return false
        } else if (!sessionManager.isNetworkAvailable()) {
            sessionManager.alertErrorDialog(getString(R.string.no_internet))
            return false
        } else {
            return true
        }
    }


}