package com.staffrakho.fragment.businessScreen

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.staffrakho.R
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.adapter.JobsListAdapter
import com.staffrakho.adapter.PostJobAdapter
import com.staffrakho.dataModel.AppliedJobDataModel
import com.staffrakho.dataModel.PostJobDataModel
import com.staffrakho.databinding.FragmentPostJobBinding
import com.staffrakho.networkModel.employerNetworkPannel.EmployerViewModel
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch


class PostJobFragment : BaseFragment() {

    lateinit var binding: FragmentPostJobBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding =
            FragmentPostJobBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        employerViewModel = ViewModelProvider(this)[EmployerViewModel::class.java]
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openHomeScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
        getPostJobs()
    }


    private fun getPostJobs() {
        binding.tvProgressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            employerViewModel.getAllMyJobs(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val jobList =
                                Gson().fromJson(jsonObjectData, PostJobDataModel::class.java)

                            Log.e("Applied Job",jobList.toString())

                            binding.postJobRecyclerView.layoutManager = LinearLayoutManager(requireContext())
                            binding.postJobRecyclerView.adapter = PostJobAdapter(jobList.data, requireActivity())
                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }

    }

    override fun onResume() {
        super.onResume()
        val activity = requireActivity() as EmployerActivity
        activity.openMyJobScreen()
    }
}