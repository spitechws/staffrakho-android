package com.apanajob.view.fragment.employer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.apanajob.R
import com.apanajob.view.adapter.UserProfileAdapter
import com.apanajob.data.models.UserProfileDataModel
import com.apanajob.databinding.FragmentVistedProfileBinding
import com.apanajob.viewModel.EmployerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseFragment
import com.apanajob.utility.SessionManager
import kotlinx.coroutines.launch
import com.apanajob.utility.ValidationData.isNetworkAvailable

class VisitedProfileFragment : BaseFragment() {


    lateinit var binding: FragmentVistedProfileBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentVistedProfileBinding.inflate(
            LayoutInflater.from(requireActivity()),
            container,
            false
        )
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


        binding.btBack.setOnClickListener{
            findNavController().navigate(R.id.openHomeScreen)
        }

        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        }else{
            getVisitedProfile()
        }

    }

    private fun getVisitedProfile() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            employerViewModel.getVisitedProfile(
                sessionManager.getBearerToken(),
            ).observe(viewLifecycleOwner) { jsonObject ->

                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {
                    try {
                        val jobList =
                            Gson().fromJson(jsonObjectData, UserProfileDataModel::class.java)

                        if (jobList.data.isEmpty()){
                            binding.noRecordDataBox.visibility = View.VISIBLE
                        }else{
                            binding.noRecordDataBox.visibility = View.GONE

                        }

                        binding.visitedProfileRecycleView.adapter =
                            UserProfileAdapter(jobList.data, requireActivity(), AppConstant.VISITED_PROFILE_SCREEN)
                        binding.visitedProfileRecycleView.layoutManager = LinearLayoutManager(requireContext())

                    } catch (e: Exception) {
                        binding.noRecordDataBox.visibility = View.VISIBLE
                        alertErrorDialog(e.message.toString())
                    }
                }else{
                    binding.noRecordDataBox.visibility = View.VISIBLE
                }

            }

        }
    }


}