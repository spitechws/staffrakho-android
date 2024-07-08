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
import com.urwayittech.staffrakho.activity.EmployerActivity
import com.urwayittech.staffrakho.activity.IdentityActivity
import com.urwayittech.staffrakho.activity.JobActivity
import com.urwayittech.staffrakho.databinding.FragmentSignInBinding
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.SessionManager
import com.urwayittech.staffrakho.utility.ValidationData

class SignInFragment : Fragment() , View.OnClickListener {

    private lateinit var binding : FragmentSignInBinding
    private lateinit var sessionManager: SessionManager
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View{
        binding = FragmentSignInBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                findNavController().navigate(R.id.openRegistrationScreen)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.btBack.setOnClickListener(this)
        binding.btOpenForgetPasswordScreen.setOnClickListener(this)
        binding.btGmailLogin.setOnClickListener(this)
        binding.btLogin.setOnClickListener(this)

        screenText()
        registerButtonClickable()
    }

    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {

        when(view!!.id){

            R.id.btBack ->{
                findNavController().navigate(R.id.openRegistrationScreen)
            }

            R.id.btOpenForgetPasswordScreen ->{
                findNavController().navigate(R.id.openForgetPasswordScreen)
            }

            R.id.btGmailLogin ->{

            }

            R.id.btLogin ->{
                if (checkValidation()){
                    openHomeScreen()
                }
            }

        }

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
           sessionManager.sessionEndDialog(requireActivity(), getString(R.string.userType_not_found))
        }
    }


    private fun screenText(){
        when (sessionManager.getUserType()){
            AppConstant.JOB_PERSON -> {
                binding.tvPageDescription.text = getString(R.string.jobLogInText)
            }

            AppConstant.BUSINESS_PERSON -> {
                binding.tvPageDescription.text = getString(R.string.businessLogInText)
            }
            else ->{
                val intent = Intent(requireContext(),IdentityActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
        }
    }

    // This function is used for register button Clickable
    private fun registerButtonClickable() {

        val spannedString = SpannableString(getString(R.string.register_account))

        val registerPageStart = object : ClickableSpan() {

            override fun onClick(p0: View) {
                findNavController().navigate(R.id.openRegistrationScreen)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = ContextCompat.getColor(requireContext(), R.color.blueTextColor)
                ds.isUnderlineText = false
            }

        }


        val registerPageStartIndex = spannedString.toString().indexOf("Register")
        val registerPageEndIndex = registerPageStartIndex + "Register`".length -1

        Log.e("Start",registerPageStartIndex.toString())
        Log.e("End",registerPageEndIndex.toString())

        spannedString.setSpan(
            registerPageStart,
            registerPageStartIndex,
            registerPageEndIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.btOpenRegisterScreen.text = spannedString
        binding.btOpenRegisterScreen.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun checkValidation() : Boolean{
        if (binding.etMail.text.isEmpty()) {
            sessionManager.alertErrorDialog(getString(R.string.fill_email))
            binding.etMail.requestFocus()
            return false
        } else if (!ValidationData.isEmail(binding.etMail.text.toString())) {
            sessionManager.alertErrorDialog(getString(R.string.fill_valid_email))
            binding.etMail.requestFocus()
            return false
        } else if (binding.etPassword.text.isEmpty()) {
            sessionManager.alertErrorDialog(getString(R.string.fill_email))
            binding.etPassword.requestFocus()
            return false
        } else if (!sessionManager.isNetworkAvailable()) {
            sessionManager.alertErrorDialog(getString(R.string.no_internet))
            return false
        }else{
            return true
        }
    }


}