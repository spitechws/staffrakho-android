package com.urwayittech.staffrakho.fragment.authScreens

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.activity.IdentityActivity
import com.urwayittech.staffrakho.databinding.FragmentForgetPasswordBinding
import com.urwayittech.staffrakho.databinding.FragmentRegisterBinding
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.SessionManager
import com.urwayittech.staffrakho.utility.ValidationData


class ForgetPasswordFragment : Fragment() , View.OnClickListener{

    private lateinit var binding : FragmentForgetPasswordBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentForgetPasswordBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                findNavController().navigate(R.id.openSignInScreen)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

    }

    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {

        when(view!!.id){

            R.id.btBack ->{
                findNavController().navigate(R.id.openSignInScreen)
            }

            R.id.btSendCode ->{
                if (binding.etEmail.text.toString().isEmpty()){
                    sessionManager.alertErrorDialog(getString(R.string.fill_email))
                }else if (!ValidationData.isEmail(binding.etEmail.text.toString())){
                    sessionManager.alertErrorDialog(getString(R.string.fill_valid_email))
                }else{
                    val bundle = Bundle()
                    bundle.putString(AppConstant.SOURCE_FRAGMENT , AppConstant.FORGET_PASSWORD_SCREEN)
                    findNavController().navigate(R.id.openOtpVerificationScreen,bundle)
                }

            }


        }

    }

}