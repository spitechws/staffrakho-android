package com.urwayittech.staffrakho.fragment.commonScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.databinding.FragmentPrivacyAndPolicyBinding
import com.urwayittech.staffrakho.databinding.FragmentTermAndConditionBinding
import com.urwayittech.staffrakho.utility.SessionManager


class PrivacyAndPolicyFragment : Fragment() {

    private lateinit var binding : FragmentPrivacyAndPolicyBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPrivacyAndPolicyBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                findNavController().navigate(R.id.openMenuScreen)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

    }

}