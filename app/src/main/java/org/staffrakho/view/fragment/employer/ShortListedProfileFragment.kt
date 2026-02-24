package org.staffrakho.view.fragment.employer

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
import org.staffrakho.R
import org.staffrakho.view.adapter.UserProfileAdapter
import org.staffrakho.data.models.UserProfileDataModel
import org.staffrakho.databinding.FragmentShortListedProfileBinding
import org.staffrakho.viewModel.EmployerViewModel
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.BaseFragment
import org.staffrakho.utility.SessionManager
import org.staffrakho.utility.ValidationData.isNetworkAvailable
import kotlinx.coroutines.launch

class ShortListedProfileFragment : BaseFragment() {

    lateinit var binding: FragmentShortListedProfileBinding
    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentShortListedProfileBinding.inflate(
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
            getShortListedProfile()
        }

    }

    private fun getShortListedProfile() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            employerViewModel.getShortListedProfile(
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

                        binding.shortListedRecyclerView.adapter =
                            UserProfileAdapter(jobList.data, requireActivity(), AppConstant.SHORTLISTED_PROFILE_SCREEN)
                        binding.shortListedRecyclerView.layoutManager = LinearLayoutManager(requireContext())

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