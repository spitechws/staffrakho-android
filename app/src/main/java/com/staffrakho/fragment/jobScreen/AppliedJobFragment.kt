package com.staffrakho.fragment.jobScreen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.staffrakho.R
import com.staffrakho.activity.JobActivity
import com.staffrakho.adapter.JobsListAdapter
import com.staffrakho.dataModel.AppliedJobDataModel
import com.staffrakho.databinding.FragmentAppliedJobBinding
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager


class AppliedJobFragment : BaseFragment(){

    lateinit var binding : FragmentAppliedJobBinding
    private lateinit var sessionManager: SessionManager



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAppliedJobBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                findNavController().navigate(R.id.openHomeScreen)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.appliedJobRefresh.setOnRefreshListener{
            binding.appliedJobRefresh.isRefreshing = false
        }

        binding.btBack.setOnClickListener(){
            findNavController().navigate(R.id.openHomeScreen)
        }

        getAppliedJob()

     }

    private fun getAppliedJob() {


    }


    override fun onResume() {
        super.onResume()
        val activity = requireActivity() as JobActivity
        activity.openAppliedJobScreen()
    }
}