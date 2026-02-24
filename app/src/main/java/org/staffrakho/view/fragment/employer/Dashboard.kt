package org.staffrakho.view.fragment.employer

import android.annotation.SuppressLint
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
import com.bumptech.glide.Glide
import com.google.gson.Gson
import org.staffrakho.R
import org.staffrakho.view.activity.EmployerHomeActivity
import org.staffrakho.view.adapter.DashboardCounterAdapter
import org.staffrakho.view.adapter.UserProfileAdapter
import org.staffrakho.data.models.DashboardCounterDataModel
import org.staffrakho.data.models.UserProfileDataModel
import org.staffrakho.databinding.FragmentEmployerHomeBinding
import org.staffrakho.viewModel.EmployerViewModel
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.BaseFragment
import org.staffrakho.utility.SessionManager
import org.staffrakho.utility.ValidationData.isNetworkAvailable
import org.staffrakho.view.fragment.bottomSheet.CandidateFilterBottomSheet
import kotlinx.coroutines.launch


class Dashboard : BaseFragment() {

    lateinit var binding: FragmentEmployerHomeBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentEmployerHomeBinding.inflate(
            LayoutInflater.from(requireActivity()),
            container,
            false
        )
        return binding.root
    }


    private  fun findEmployee(){
        val bottomSheetFragment = CandidateFilterBottomSheet()
        bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        employerViewModel = ViewModelProvider(this)[EmployerViewModel::class.java]
        loadScreen()
    }

    private  fun loadScreen(){
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    closeAppAlertDialog()
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.marqueeText.isSelected = true
        binding.marqueeText.setOnClickListener{
            sessionManager.setSourceFragment(AppConstant.HOME_SCREEN)
            findNavController().navigate(R.id.openProfileScreen)
        }

        binding.btFindEmployee.setOnClickListener {
            findEmployee()
        }
        binding.imgFindEmployee.setOnClickListener {
            findEmployee()
        }

        binding.profileBox.setOnClickListener {
            sessionManager.setSourceFragment(AppConstant.HOME_SCREEN)
            findNavController().navigate(R.id.openProfileScreen)
        }


        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        }else{
            getUserProfile()
            dashboardCounter()
            getRecentProfile()
        }
    }

    override fun onResume() {
        super.onResume()
        val activity = requireActivity() as EmployerHomeActivity
        activity.openHomeScreen()
    }

    // This Function is used for get dashboard counter from database
    private fun dashboardCounter() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            employerViewModel.getUserEmployerDashBoard(
                sessionManager.getBearerToken(),
            ).observe(viewLifecycleOwner) { jsonObject ->

                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {
                    try {
                        val jobList =
                            Gson().fromJson(jsonObjectData, DashboardCounterDataModel::class.java)
                        binding.dashboardCounterRecycleView.layoutManager = GridLayoutManager(
                            requireContext(), 2,
                            GridLayoutManager.VERTICAL, false
                        )
                        binding.dashboardCounterRecycleView.adapter =
                            DashboardCounterAdapter(jobList.data, requireActivity())
                    } catch (e: Exception) {
                        alertErrorDialog(e.message.toString())
                    }
                }

            }

        }
    }

    // This Function is used for get recent profile from database
    private fun getRecentProfile() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            employerViewModel.getRecentProfiles(
                sessionManager.getBearerToken(),
            ).observe(viewLifecycleOwner) { jsonObject ->

                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {
                    try {
                        val jobList = Gson().fromJson(jsonObjectData, UserProfileDataModel::class.java)

                        if (jobList.data.isEmpty()) {
                            binding.recentProfileRecycleView.visibility = View.GONE
                            binding.tvEmptyProfileMessage.visibility = View.VISIBLE
                        } else {
                            binding.tvEmptyProfileMessage.visibility = View.GONE
                            binding.recentProfileRecycleView.visibility = View.VISIBLE

                            binding.recentProfileRecycleView.adapter =
                                UserProfileAdapter(
                                    jobList.data,
                                    requireActivity(),
                                    AppConstant.HOME_SCREEN
                                )
                            binding.recentProfileRecycleView.layoutManager =
                                LinearLayoutManager(requireContext())
                        }

                    } catch (e: Exception) {
                        alertErrorDialog(e.message.toString())
                    }
                }
            }
        }
    }


    // This Function is used for get user profile from database
    @SuppressLint("SetTextI18n")
    private fun getUserProfile() {

        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            employerViewModel.getUserEmployerProfile(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        binding.tvProgressBar.visibility = View.GONE
                        try {

                            sessionManager.setUserEmail(checkFieldSting(jsonObjectData["data"].asJsonObject["email"]))
                            sessionManager.setUserPhone(checkFieldSting(jsonObjectData["data"].asJsonObject["mobile"]))

                            binding.tvCompanyName.text =
                                jsonObjectData["data"].asJsonObject["company_name"].asString + " \uD83D\uDC4B"

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + jsonObjectData["data"].asJsonObject["logo"].asString)
                                .placeholder(R.drawable.company_icon)
                                .into(binding.tvProfile)

                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }

        }
    }

}