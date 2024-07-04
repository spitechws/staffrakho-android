package com.urwayittech.staffrakho.fragment.businessScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.activity.EmployerActivity
import com.urwayittech.staffrakho.databinding.FragmentEmployerHomeBinding
import com.urwayittech.staffrakho.databinding.FragmentPostJobBinding


class PostJobFragment : Fragment() {

    lateinit var binding : FragmentPostJobBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPostJobBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        val activity =   requireActivity() as EmployerActivity
        activity.openMyJobScreen()
    }
}