package com.staffrakho.fragment.businessScreen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.staffrakho.R
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.adapter.DashboardCounterAdapter
import com.staffrakho.adapter.UserProfileAdapter
import com.staffrakho.dataModel.DashboardCounterDataModel
import com.staffrakho.dataModel.UserProfileDataModel
import com.staffrakho.databinding.FragmentEmployerHomeBinding
import com.staffrakho.networkModel.employerNetworkPannel.EmployerViewModel
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch


class EmployerHomeFragment : BaseFragment() {

    lateinit var binding : FragmentEmployerHomeBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEmployerHomeBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        employerViewModel = ViewModelProvider(this)[EmployerViewModel::class.java]
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    requireActivity().finish()
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.profileBox.setOnClickListener{
            findNavController().navigate(R.id.openProfileScreen)
        }

        binding.recentProfileRecycleView.adapter = UserProfileAdapter(getProfiles() , requireActivity())
        binding.recentProfileRecycleView.layoutManager = LinearLayoutManager(requireContext())

        dashboardCounter()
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

    private fun dashboardCounter() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            employerViewModel.getUserEmployerDashBoard(
                sessionManager.getBearerToken(),
            ).observe(viewLifecycleOwner){ jsonObject ->

                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null){
                    try {
                        val jobList = Gson().fromJson(jsonObjectData , DashboardCounterDataModel::class.java)
                        binding.dashboardCounterRecycleView.layoutManager = GridLayoutManager(requireContext(),2,
                            GridLayoutManager.VERTICAL,false)
                        binding.dashboardCounterRecycleView.adapter = DashboardCounterAdapter(jobList.data , requireActivity())
                    }catch (e :Exception){
                        alertErrorDialog(e.message.toString())
                    }
                }

            }

        }
    }

}