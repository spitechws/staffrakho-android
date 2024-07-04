package com.urwayittech.staffrakho.fragment.commonScreen

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.activity.EmployerActivity
import com.urwayittech.staffrakho.activity.JobActivity
import com.urwayittech.staffrakho.databinding.FragmentMenuBinding
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.SessionManager


class MenuFragment : Fragment(), View.OnClickListener {

    lateinit var binding: FragmentMenuBinding
    private lateinit var sessionManager: SessionManager


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentMenuBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openHomeScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.btAboutUS.setOnClickListener(this)
        binding.btPrivacyAndPolicy.setOnClickListener(this)
        binding.btTermAndCondition.setOnClickListener(this)


        setScreen()
    }

    @SuppressLint("UseRequireInsteadOfGet")
    override fun onClick(view: View?) {

        when (view!!.id) {

            R.id.btAboutUS -> {
                findNavController().navigate(R.id.openAboutUsScreen)
            }

            R.id.btPrivacyAndPolicy -> {
                findNavController().navigate(R.id.openPrivacyAndPolicyScreen)
            }

            R.id.btTermAndCondition -> {
                findNavController().navigate(R.id.openTermAndConditionScreen)
            }

        }

    }

    override fun onResume() {
        super.onResume()
        if (sessionManager.getUserType() == AppConstant.JOB_PERSON) {
            val activity = requireActivity() as JobActivity
            activity.openMenuScreen()
        } else {
            val activity = requireActivity() as EmployerActivity
            activity.openMenuScreen()
        }
    }


    private fun setScreen() {
        if (sessionManager.getUserType() == AppConstant.JOB_PERSON) {
            binding.btMySubcription.visibility = View.GONE
            binding.btMyTransaction.visibility = View.GONE
            binding.btBecomeAJobSeeker.visibility = View.GONE
            binding.btBecomeAEmployer.visibility = View.VISIBLE
        } else {
            binding.btMySubcription.visibility = View.VISIBLE
            binding.btMyTransaction.visibility = View.VISIBLE
            binding.btBecomeAJobSeeker.visibility = View.VISIBLE
            binding.btBecomeAEmployer.visibility = View.GONE
        }
    }


}