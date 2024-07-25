package com.staffrakho.fragment.commonScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.staffrakho.R
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.activity.JobActivity
import com.staffrakho.adapter.NotificationAdapter
import com.staffrakho.dataModel.NotificationData
import com.staffrakho.databinding.FragmentMessageBinding
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager


class MessageFragment : BaseFragment() {

    lateinit var binding : FragmentMessageBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMessageBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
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

        binding.notificationRefresh.setOnRefreshListener(){
            binding.notificationRefresh.isRefreshing = false
        }

        binding.btBack.setOnClickListener(){
            findNavController().navigate(R.id.openHomeScreen)
        }

        binding.notificationRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.notificationRecyclerView.adapter = NotificationAdapter(getNotification(), requireActivity())
    }

    private fun getNotification(): ArrayList<NotificationData> {
        val notificationList = ArrayList<NotificationData>()

        for (i in 0..5){
            notificationList.add(
                NotificationData(
                "I got new notification",
                "photo-1494790108377-be9c29b29330",
                "2024-07-04T09:02:34Z"
            )
            )
        }

        return notificationList
    }

    override fun onResume() {
        super.onResume()
       if (sessionManager.getUserType() == AppConstant.JOB_PERSON){
           val activity =    requireActivity() as JobActivity
           activity.openMessageScreen()
        }else{
           val activity =   requireActivity() as EmployerActivity
           activity.openMessageScreen()
        }
    }

}