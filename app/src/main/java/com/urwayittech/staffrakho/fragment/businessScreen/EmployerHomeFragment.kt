package com.urwayittech.staffrakho.fragment.businessScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.activity.EmployerActivity
import com.urwayittech.staffrakho.activity.JobActivity
import com.urwayittech.staffrakho.databinding.FragmentEmployerHomeBinding
import com.urwayittech.staffrakho.databinding.FragmentJobHomeBinding
import com.urwayittech.staffrakho.databinding.FragmentPostJobBinding
import com.urwayittech.staffrakho.utility.AppConstant


class EmployerHomeFragment : Fragment() {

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