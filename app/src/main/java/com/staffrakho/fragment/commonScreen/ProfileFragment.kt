package com.staffrakho.fragment.commonScreen

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.staffrakho.R
import com.staffrakho.databinding.FragmentMenuBinding
import com.staffrakho.databinding.FragmentProfileBinding
import com.staffrakho.networkModel.jobSeekerNetworkPanel.JobSeekerViewModel
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch


class ProfileFragment : BaseFragment() , View.OnClickListener {

    lateinit var binding : FragmentProfileBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var jobSeekerViewModel: JobSeekerViewModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentProfileBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                findNavController().navigate(R.id.openMenuScreen)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.btBack.setOnClickListener(this)
        getUserProfile()
    }

    override fun onClick(v: View?) {
        when(v!!.id){

            R.id.btBack ->{
                findNavController().navigate(R.id.openMenuScreen)
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun getUserProfile() {
        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            jobSeekerViewModel.getUserProfile(sessionManager.getBearerToken()).observe(viewLifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {
                    binding.tvProgressBar.visibility = View.GONE
                    try {
                        binding.etName.setText(jsonObjectData["data"].asJsonObject["name"].asString)
                        binding.etEmail.setText(jsonObjectData["data"].asJsonObject["email"].asString)
                        binding.etPhone.setText(jsonObjectData["data"].asJsonObject["mobile"].asString)
                        if (jsonObjectData["data"].asJsonObject["gender"].asString == "male"){
                            binding.btMale.isChecked = true
                        }else{
                            binding.btFemale.isChecked = true
                        }
                        binding.etDob.setText(jsonObjectData["data"].asJsonObject["dob"].asString)
                        binding.etBio.setText(jsonObjectData["data"].asJsonObject["bio"].asString)
                        binding.etSkill.setText(jsonObjectData["data"].asJsonObject["skills"].asString)
                        binding.etTransport.setText(jsonObjectData["data"].asJsonObject["transport_facility"].asString)
                        binding.etPhysically.setText(jsonObjectData["data"].asJsonObject["physically_fit"].asString)
                        binding.etProfileType.setText(jsonObjectData["data"].asJsonObject["profile_type"].asString)
                        binding.etDisability.setText(jsonObjectData["data"].asJsonObject["disability"].asString)


                        Glide.with(requireActivity())
                            .load(AppConstant.IMAGE_BASE_URL + jsonObjectData["data"].asJsonObject["avatar"].asString)
                            .placeholder(R.drawable.demo_user)
                            .into(binding.tvProfile)


                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
                    }
                }
            }

        }
    }



}