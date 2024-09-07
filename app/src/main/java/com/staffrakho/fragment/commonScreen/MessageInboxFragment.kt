package com.staffrakho.fragment.commonScreen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.staffrakho.R
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.activity.JobActivity
import com.staffrakho.adapter.MessageInboxAdapter
import com.staffrakho.dataModel.MessageInboxList
import com.staffrakho.databinding.FragmentMessageInboxBinding
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager


class MessageInboxFragment : BaseFragment() {

    private lateinit var binding : FragmentMessageInboxBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMessageInboxBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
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

        binding.notificationRefresh.setOnRefreshListener{
            binding.notificationRefresh.isRefreshing = false
        }

        binding.btBack.setOnClickListener{
            findNavController().navigate(R.id.openHomeScreen)
        }

        binding.notificationRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.notificationRecyclerView.adapter = MessageInboxAdapter(getNotification(), requireActivity())
    }

    private fun getNotification(): ArrayList<MessageInboxList> {
        val notificationList = ArrayList<MessageInboxList>()

        for (i in 0..5){
            notificationList.add(
                MessageInboxList(
                    "Pronero Consultancy Pvt Ltd",
                    null,
                    "Hii Rishabh"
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