package com.staffrakho.fragment.businessScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.databinding.FragmentEmployerHomeBinding
import com.staffrakho.utility.BaseFragment


class EmployerHomeFragment : BaseFragment() {

    lateinit var binding : FragmentEmployerHomeBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEmployerHomeBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        val activity =   requireActivity() as EmployerActivity
        activity.openHomeScreen()
    }
}