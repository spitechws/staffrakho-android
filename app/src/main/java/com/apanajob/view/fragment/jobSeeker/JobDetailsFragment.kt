package com.apanajob.view.fragment.jobSeeker

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import com.apanajob.R
import com.apanajob.data.models.JobList
import com.apanajob.databinding.FragmentJobDetailsBinding
import com.apanajob.viewModel.JobSeekerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseFragment
import com.apanajob.utility.SessionManager
import com.apanajob.utility.ValidationData.isNetworkAvailable
import kotlinx.coroutines.launch
import kotlin.random.Random
import androidx.core.net.toUri
import com.apanajob.utility.AppHelper.openCall
import com.apanajob.utility.AppHelper.openEmail
import com.apanajob.utility.AppHelper.openWhatsApp
import com.apanajob.view.activity.ChatActivity
import com.apanajob.viewModel.EmployerViewModel
import com.google.gson.JsonObject


class JobDetailsFragment : BaseFragment() {

    lateinit var binding: FragmentJobDetailsBinding
    private lateinit var sessionManager: SessionManager
    lateinit var jobSeekerViewModel: JobSeekerViewModel
    private lateinit var employerViewModel: EmployerViewModel
    var employerId=""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentJobDetailsBinding.inflate(
            LayoutInflater.from(requireActivity()),
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        jobSeekerViewModel = ViewModelProvider(this)[JobSeekerViewModel::class.java]
        employerViewModel = ViewModelProvider(this)[EmployerViewModel::class.java]

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    val sourceFragment = sessionManager.getSourceFragment()
                    
                    // For search screens, use popBackStack to maintain search state
                    if (sourceFragment == AppConstant.SEARCH_JOB_SCREEN) {
                        try {
                            if (findNavController().previousBackStackEntry != null) {
                                findNavController().popBackStack()
                                return
                            }
                        } catch (e: Exception) {
                            // Fallback to navigate if popBackStack fails
                        }
                    }
                    
                    if (sourceFragment == AppConstant.HOME_SCREEN) {
                        findNavController().navigate(R.id.openHomeScreen)
                    } else if (sourceFragment == AppConstant.JOB_APPLIED_SCREEN) {
                        findNavController().navigate(R.id.openAppliedJobScreen)
                    } else if (sourceFragment == AppConstant.SEARCH_JOB_SCREEN) {
                        val bundle = Bundle()
                        bundle.putString(
                            AppConstant.CATEGORY_ID,
                            requireArguments().getString(AppConstant.CATEGORY_ID)
                        )
                        bundle.putString(
                            AppConstant.SUB_CATEGORY_ID,
                            requireArguments().getString(AppConstant.SUB_CATEGORY_ID)
                        )
                        bundle.putString(
                            AppConstant.JOB_TYPE,
                            requireArguments().getString(AppConstant.JOB_TYPE)
                        )
                        bundle.putString(
                            AppConstant.STATE_ID,
                            requireArguments().getString(AppConstant.STATE_ID)
                        )
                        bundle.putString(
                            AppConstant.CITY_ID,
                            requireArguments().getString(AppConstant.CITY_ID)
                        )
                        bundle.putString(
                            AppConstant.BUSINESS_TYPE,
                            requireArguments().getString(AppConstant.BUSINESS_TYPE)
                        )
                        findNavController().navigate(R.id.openSearchJobScreen, bundle)
                    } else {
                        alertErrorDialog("Path Not Found")
                    }
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        val arrayListJson = requireArguments().getString(AppConstant.JOB_DETAIL)
        
        if (arrayListJson.isNullOrEmpty()) {
            // Handle case when JOB_DETAIL is not provided
            // This can happen when navigating from nav_graph_open_profile context
            Log.e("JobDetailsFragment", "JOB_DETAIL argument is null or empty. Arguments: ${requireArguments().keySet()}")
            alertErrorDialog("Job details not available", Exception("Job details not provided. This fragment requires job details to function properly."))
            return
        }
        
        val arrayType = object : TypeToken<JobList>() {}.type
        val jobDetails: JobList = try {
            // Log the JSON for debugging
            Log.d("JobDetailsFragment", "Parsing job details JSON: $arrayListJson")
            
            val gson = GsonBuilder()
                .setLenient()
                .serializeNulls()
                .create()
            
            val parsed = gson.fromJson<JobList>(arrayListJson, arrayType)
            
            if (parsed == null) {
                Log.e("JobDetailsFragment", "Parsed job details is null")
                alertErrorDialog("Invalid job details", Exception("Failed to parse job details - result is null"))
                return
            }
            
            parsed
        } catch (e: com.google.gson.JsonSyntaxException) {
            Log.e("JobDetailsFragment", "JSON syntax error: ${e.message}", e)
            Log.e("JobDetailsFragment", "JSON content: $arrayListJson")
            alertErrorDialog("Error parsing JSON: ${e.message}", e)
            return
        } catch (e: Exception) {
            Log.e("JobDetailsFragment", "Error parsing job details: ${e.message}", e)
            Log.e("JobDetailsFragment", "JSON content: $arrayListJson")
            alertErrorDialog("Error parsing job details: ${e.message}", e)
            return
        }
        
        employerId = jobDetails.user_id
        setScreen(jobDetails)


        binding.btBack.setOnClickListener {
            if (sessionManager.getSourceFragment() == AppConstant.HOME_SCREEN) {
                findNavController().navigate(R.id.openHomeScreen)
            } else if (sessionManager.getSourceFragment() == AppConstant.JOB_APPLIED_SCREEN) {
                findNavController().navigate(R.id.openAppliedJobScreen)
            } else if (sessionManager.getSourceFragment() == AppConstant.SEARCH_JOB_SCREEN) {
                val bundle = Bundle()
                bundle.putString(
                    AppConstant.CATEGORY_ID,
                    requireArguments().getString(AppConstant.CATEGORY_ID)
                )
                bundle.putString(
                    AppConstant.SUB_CATEGORY_ID,
                    requireArguments().getString(AppConstant.SUB_CATEGORY_ID)
                )
                bundle.putString(
                    AppConstant.JOB_TYPE,
                    requireArguments().getString(AppConstant.JOB_TYPE)
                )
                bundle.putString(
                    AppConstant.STATE_ID,
                    requireArguments().getString(AppConstant.STATE_ID)
                )
                bundle.putString(
                    AppConstant.CITY_ID,
                    requireArguments().getString(AppConstant.CITY_ID)
                )
                bundle.putString(
                    AppConstant.BUSINESS_TYPE,
                    requireArguments().getString(AppConstant.BUSINESS_TYPE)
                )
                findNavController().navigate(R.id.openSearchJobScreen, bundle)
            } else {
                findNavController().navigate(R.id.openHomeScreen)
            }
        }

        binding.tvDefalutImage.setOnClickListener(){
            val bundle = Bundle()
            bundle.putString(AppConstant.JOB_DETAIL , requireArguments().getString(AppConstant.JOB_DETAIL))
            bundle.putString(AppConstant.USER_ID , employerId)
            findNavController().navigate(R.id.openCompanyDetailFragment, bundle)
        }

        binding.tvViewCompany.setOnClickListener(){
            val bundle = Bundle()
            bundle.putString(AppConstant.JOB_DETAIL , requireArguments().getString(AppConstant.JOB_DETAIL))
            bundle.putString(AppConstant.USER_ID , employerId)
            findNavController().navigate(R.id.openCompanyDetailFragment, bundle)
        }

        binding.tvPhone.setOnClickListener() {
            openCall(requireContext(),binding.tvPhone.text.toString())
        }

        binding.tvEmail.setOnClickListener() {
            openEmail(requireContext(),binding.tvEmail.text.toString())
        }
        binding.tvWhatsup.setOnClickListener() {
            openWhatsApp(requireContext(),binding.tvWhatsup.text.toString(),"Hi..")
        }
        binding.btMessage.setOnClickListener() {
            createChannelList(jobDetails)
        }


        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        } else {
            lifecycleScope.launch {
                jobSeekerViewModel.visitedJob(sessionManager.getBearerToken(), jobDetails.id)
                    .observe(viewLifecycleOwner) { jsonObject ->
                        // Handle response without triggering logout for this tracking call
                        // This is just a tracking call, so we don't want to interrupt the user
                        if (!jsonObject.isIsError) {
                            if (jsonObject.response != null) {
                                try {
                                    val jsonObjectData: JsonObject = jsonObject.response!!
                                    val status = jsonObjectData["success"].asBoolean
                                    if (!status) {
                                        // Log but don't show error for tracking call
                                        Log.d("JobDetailsFragment", "visitedJob tracking failed: ${jsonObjectData["message"].asString}")
                                    }
                                } catch (e: Exception) {
                                    Log.e("JobDetailsFragment", "Error parsing visitedJob response: ${e.message}")
                                }
                            }
                        } else {
                            // Log error but don't trigger logout for this non-critical tracking call
                            Log.e("JobDetailsFragment", "visitedJob API call failed: ${jsonObject.message}")
                            // Only trigger logout if it's a session-related error that requires immediate action
                            // For now, we'll silently fail this tracking call
                        }
                    }
            }
        }

    }

    private fun createChannelList(dataItem: JobList) {
        try {
        lifecycleScope.launch {
            employerViewModel.createChannelList(
                sessionManager.getBearerToken(),
                employerId
            )
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                            val data = checkFieldObject(jsonObjectData["data"])

                            if (data != null) {
                                val channelId = checkFieldSting(data.get("id"))
                                val intent = Intent(requireActivity(), ChatActivity::class.java)
                                intent.putExtra(AppConstant.CHANNEL_ID, channelId)
                                intent.putExtra(AppConstant.RECEIVER_NAME, dataItem.company_name)
                                intent.putExtra(AppConstant.RECEIVER_PROFILE_PICTURE, dataItem.company_logo)
                                intent.putExtra(AppConstant.USER_ROLE, AppConstant.USER_ROLE_EMPLOYER)
                                intent.putExtra(AppConstant.USER_ID, employerId)
                                requireActivity().startActivity(intent)
                            }
                    }
                }
        }
        } catch (e: Exception) {
            alertErrorDialog(e.message,e)
        }
    }
    // This Function is used for set screen
    private fun setScreen(dataItem: JobList) {

        binding.tvJobTitle.text = dataItem.title
        binding.tvCompanyName.text = dataItem.company_name
        binding.tvLocation.text = dataItem.address
        binding.tvSalary.text = dataItem.salary_label
        binding.tvPinCode.text = dataItem.pin_code
        binding.tvRequiredEducation.text = dataItem.required_education_label
        binding.tvPhone.text = dataItem.phone
        binding.tvEmail.text = dataItem.email
        binding.tvWhatsup.text = dataItem.whatsapp


        if (dataItem.company_logo == null || dataItem.company_logo == "") {
            binding.tvLogo.visibility = View.GONE
            binding.tvDefalutImage.visibility = View.VISIBLE

            if (dataItem.company_name != null) {
                if (dataItem.company_name.split(" ").filter { it.isNotEmpty() }
                        .joinToString("") { it[0].uppercase() }.length >= 2) {
                    binding.tvDefalutImage.text =
                        dataItem.company_name.split(" ").filter { it.isNotEmpty() }
                            .joinToString("") { it[0].uppercase() }.substring(0, 2)
                } else {
                    binding.tvDefalutImage.text =
                        dataItem.company_name.split(" ").filter { it.isNotEmpty() }
                            .joinToString("") { it[0].uppercase() }
                }
            } else {
                binding.tvDefalutImage.text = null
            }

            when (Random.nextInt(1, 11)) {
                1 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(requireContext(),
                            R.color.bgColor1
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(requireContext(),R.color.textColor1))
                }

                2 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(requireContext(),
                            R.color.bgColor2
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(requireContext(),R.color.textColor2))
                }

                3 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(requireContext(),
                            R.color.bgColor3
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(requireContext(),R.color.textColor3))
                }

                4 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(requireContext(),
                            R.color.bgColor4
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(requireContext(),R.color.textColor4))
                }

                5 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(requireContext(),
                            R.color.bgColor5
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(requireContext(),R.color.textColor5))
                }

                6 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(requireContext(),
                            R.color.bgColor6
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(requireContext(),R.color.textColor6))
                }

                7 -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(requireContext(),
                            R.color.bgColor7
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(requireContext(),R.color.textColor7))
                }

                else -> {
                    binding.tvDefalutImage.setBackgroundColor(
                        ContextCompat.getColor(requireContext(),
                            R.color.bgColor8
                        )
                    )
                    binding.tvDefalutImage.setTextColor(ContextCompat.getColor(requireContext(),R.color.textColor8))
                }
            }

        } else {
            binding.tvLogo.visibility = View.VISIBLE
            binding.tvDefalutImage.visibility = View.GONE

            Glide.with(requireActivity()).load(AppConstant.MEDIA_BASE_URL + dataItem.company_logo)
                .into(binding.tvLogo)
        }

        if (dataItem.already_applied == "0") {
            binding.btStatus.setBackgroundResource(R.drawable.btdark_blue_bg)
            binding.btStatus.setTextColor(ContextCompat.getColor(requireContext(),R.color.white))
            binding.btStatus.text = getString(R.string.Apply)
        }

        if (dataItem.already_applied == "1") {
            binding.btStatus.setBackgroundResource(R.drawable.btdark_blue_bg)
            binding.btStatus.setTextColor(ContextCompat.getColor(requireContext(),R.color.white))
            binding.btStatus.text = getString(R.string.Applied)
        }

        binding.btStatus.setOnClickListener {
            if (dataItem.already_applied == "0" && binding.btStatus.text == getString(R.string.Apply)) {
                if (!isNetworkAvailable(requireActivity())) {
                    alertErrorDialog(getString(R.string.no_internet))
                } else {
                    applyOnThisJob(dataItem.id)
                }

            } else {
                Toast.makeText(requireContext(), "Already Applied Job", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvLastDate.text = dataItem.last_date
        binding.tvBusinessType.text = dataItem.business_type_label
        binding.tvCompanyLook.text = dataItem.company_look_label
        binding.tvProfileType.text = dataItem.profile_type_label
        binding.tvSubCategory.text = dataItem.sub_category_name
        binding.tvJobDescription.text = dataItem.description
        binding.tvJobExprience.text = dataItem.experience_label
        binding.tvCategory.text = dataItem.category_name
        binding.tvTotalVacancy.text = dataItem.number_of_vacancy
        binding.tvType.text = dataItem.type_label
        binding.tvGender.text = dataItem.gender_label
        binding.tvState.text = dataItem.state_name
        binding.tvCity.text = dataItem.city_name
        binding.tvSubDistrict.text = dataItem.sub_district
        binding.tvVillage.text = dataItem.village

    }

    // This Function is used for apply the jobs
    private fun applyOnThisJob(id: Int) {
        binding.tvProgressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            jobSeekerViewModel.applyTheJob(sessionManager.getBearerToken(), id.toString())
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            binding.btStatus.setBackgroundResource(R.drawable.btdark_blue_bg)
                            binding.btStatus.setTextColor(ContextCompat.getColor(requireContext(),R.color.white))
                            binding.btStatus.text = getString(R.string.Applied)
                            Toast.makeText(
                                requireContext(),
                                jsonObjectData["message"].asString,
                                Toast.LENGTH_SHORT
                            ).show()
                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }

    }


}