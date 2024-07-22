package com.staffrakho.fragment.businessScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.staffrakho.R
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.adapter.UserProfileAdapter
import com.staffrakho.dataModel.UserProfileDataModel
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


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.profileBox.setOnClickListener(){
            findNavController().navigate(R.id.openProfileScreen)
        }

        binding.recentProfileRecycleView.adapter = UserProfileAdapter(getProfiles() , requireActivity())
    }

    private fun getProfiles(): ArrayList<UserProfileDataModel> {

        val demoList = ArrayList<UserProfileDataModel>()

        for (i in 0..10){
            demoList.add(UserProfileDataModel("Fazil Mark",null))
        }

        return demoList

    }

    override fun onResume() {
        super.onResume()
        val activity =   requireActivity() as EmployerActivity
        activity.openHomeScreen()
    }
}