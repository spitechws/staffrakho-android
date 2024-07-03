package com.urwayittech.staffrakho.fragment.authScreens

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.databinding.FragmentResetPasswordScreenBinding
import com.urwayittech.staffrakho.utility.SessionManager


class ResetPasswordScreen : Fragment()  {

    private lateinit var binding : FragmentResetPasswordScreenBinding
    private lateinit var sessionManager: SessionManager


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentResetPasswordScreenBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())


        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                findNavController().navigate(R.id.openForgetPasswordScreen)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.btBack.setOnClickListener{
            findNavController().navigate(R.id.openForgetPasswordScreen)
        }

        binding.btResetPassword.setOnClickListener{
            passwordChangeAlertBox()
        }
    }

    // This function is used for open change password alert box
    private fun passwordChangeAlertBox() {
        val postDialog = Dialog(requireContext())
        postDialog.setContentView(R.layout.alert_dialog_password_change)
        postDialog.setCancelable(true)

        val submitBtn: TextView = postDialog.findViewById(R.id.pass_btn_okay)

        submitBtn.setOnClickListener {
            postDialog.dismiss()
            findNavController().navigate(R.id.openSignInScreen)
        }
        postDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        postDialog.show()

    }


}