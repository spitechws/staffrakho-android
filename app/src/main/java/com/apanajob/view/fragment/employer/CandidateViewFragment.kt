package com.apanajob.view.fragment.employer

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.apanajob.R
import com.apanajob.data.models.FamilyDataModel
import com.apanajob.view.activity.ChatActivity
import com.apanajob.view.activity.OpenProfileActivity
import com.apanajob.view.adapter.FamilyRelationAdapter
import com.apanajob.view.adapter.WorkExperienceAdapter
import com.apanajob.data.models.UserData
import com.apanajob.data.models.WorkExperienceDataModel
import com.apanajob.databinding.FragmentUserProfileViewBinding
import com.apanajob.viewModel.EmployerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.AppHelper.openCall
import com.apanajob.utility.AppHelper.openEmail
import com.apanajob.utility.BaseFragment
import com.apanajob.utility.SessionManager
import com.apanajob.utility.ValidationData.isNetworkAvailable
import kotlinx.coroutines.launch


class CandidateViewFragment : BaseFragment(), View.OnClickListener {

    lateinit var binding: FragmentUserProfileViewBinding
    private var resumeUrl: String? = null

    lateinit var sessionManager: SessionManager
    private lateinit var employerViewModel: EmployerViewModel

    private var isShortListed: Int = 0
    private var userId: Int = 0
    private var userName: String? = ""
    private var userProfielPicture: String? = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding =
            FragmentUserProfileViewBinding.inflate(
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

        // Setup window insets to handle notch and system bars
        setupWindowInsets()

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                goBack()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
        userId = requireArguments().getString(AppConstant.USER_ID)?.toInt() ?: 0
        if (isShortListed == 1) {
            binding.btStatus.text = getString(R.string.already_shortlist)
        } else {
            binding.btStatus.text = getString(R.string.shortlist)
        }

        loadProfile(userId)

        binding.btBack.setOnClickListener(this)
        binding.btViewResume.setOnClickListener(this)
        binding.btStatus.setOnClickListener(this)
        binding.btMessage.setOnClickListener{
           createChannelList()
        }

        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        } else {
            lifecycleScope.launch {
                employerViewModel.visitedUser(sessionManager.getBearerToken(), userId)
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun loadProfile(userId: Int) {

        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            employerViewModel.candidateProfileView(sessionManager.getBearerToken(),userId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        binding.tvProgressBar.visibility = View.GONE
                        try {

                            val data = jsonObjectData["data"].asJsonObject

                            userName =  checkFieldSting(data["name"])
                            userProfielPicture = checkFieldSting(data["avatar"])
                            resumeUrl = checkFieldSting(data["resume"])
                            val fieldMappings = listOf(
                                binding.etName to "name",
                                binding.etGender to "gender_label",
                                binding.txtMaritalStatus to "marrital_status_label",
                                binding.etDob to "dob",
                                binding.txtAge to "age_range_label",
                                binding.etEmail to "email",
                                binding.etPhone to "mobile",
                                binding.txtState to "state_name",
                                binding.txtCity to "city_name",
                                binding.txtZip to "zip",
                                binding.txtSubDistrict to "sub_district",
                                binding.txtVillage to "village",
                                binding.txtAddress to "address",
                                binding.etBio to "bio",
                                binding.etTransport to "transport_facility",
                                binding.etSkill to "skills",
                                binding.etPhysically to "physically_fit",
                                binding.etDisability to "disability",
                                binding.etProfileType to "profile_type",
                                binding.etRole to "role",
                                binding.txtShortTermJob to "interested_for_short_term_jobs",
                                binding.txtCurrentJobStatus to "job_looking_status_label",
                                binding.txtWorkExperience to "work_experience_label",
                                binding.txtExpectedSalary to "salary_expectation_label",
                                binding.txtJobPreference to "job_preference_label",
                                binding.txtExperiencedBusinessType to "experienced_business_type_label",
                            )

                            fieldMappings.forEach { (view, key) ->
                                view.text = checkFieldSting(data[key])
                            }

                            binding.etPhone.setOnClickListener() {
                                openCall(requireContext(),binding.etPhone.text.toString())
                            }

                            binding.etEmail.setOnClickListener() {
                                openEmail(requireContext(),binding.etEmail.text.toString())
                            }

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + userProfielPicture)
                                .placeholder(R.drawable.demo_user).into(binding.tvProfile)


                            // work_experience
                            val workExperienceJsonElement = data["work_experience"]
                            if (workExperienceJsonElement != null && workExperienceJsonElement.isJsonArray) {
                                val workExperienceArray = workExperienceJsonElement.asJsonArray

                                if (workExperienceArray.size() == 0) {
                                    binding.tvNoWorkExperience.visibility = View.VISIBLE
                                    binding.workExprienceRecycleView.visibility = View.GONE
                                } else {
                                    // Convert JsonArray to ArrayList<WorkExperienceDataModel>
                                    val type = object : TypeToken<ArrayList<WorkExperienceDataModel>>() {}.type
                                    val workExperienceList: ArrayList<WorkExperienceDataModel> = Gson().fromJson(workExperienceArray, type)

                                    binding.workExprienceRecycleView.adapter = WorkExperienceAdapter(workExperienceList, requireContext(), 0)
                                    binding.workExprienceRecycleView.layoutManager = LinearLayoutManager(requireContext())
                                    binding.tvNoWorkExperience.visibility = View.GONE
                                    binding.workExprienceRecycleView.visibility = View.VISIBLE
                                }
                            } else {
                                binding.tvNoWorkExperience.visibility = View.VISIBLE
                                binding.workExprienceRecycleView.visibility = View.GONE
                            }

                            // family
                            val familyJsonElement = data["family"]
                            if (familyJsonElement != null && familyJsonElement.isJsonArray) {
                                val familyArray = familyJsonElement.asJsonArray

                                if (familyArray.size() == 0) {
                                    binding.tvNoFamilyRecord.visibility = View.VISIBLE
                                    binding.familyBackgroundRecycleView.visibility = View.GONE
                                } else {
                                    // Convert JsonArray to ArrayList<WorkExperienceDataModel>
                                    val type = object : TypeToken<ArrayList<FamilyDataModel>>() {}.type
                                    val familyList: ArrayList<FamilyDataModel> = Gson().fromJson(familyArray, type)

                                    binding.familyBackgroundRecycleView.adapter = FamilyRelationAdapter(familyList, requireContext(), 0)
                                    binding.familyBackgroundRecycleView.layoutManager = LinearLayoutManager(requireContext())
                                    binding.tvNoFamilyRecord.visibility = View.GONE
                                    binding.familyBackgroundRecycleView.visibility = View.VISIBLE
                                }
                            } else {
                                binding.tvNoFamilyRecord.visibility = View.VISIBLE
                                binding.familyBackgroundRecycleView.visibility = View.GONE
                            }


                        } catch (e: Throwable) {
                            alertErrorDialog(e.toString(),e)
                        }
                    }
                }

        }
    }


    private fun goBack() {
        // Check if we're in OpenProfileActivity (standalone activity opened from Chat)
        // If so, just finish the activity instead of trying to navigate
        if (requireActivity() is OpenProfileActivity) {
            requireActivity().finish()
            return
        }

        // For search screens, use popBackStack to maintain search state
        val sourceFragment = sessionManager.getSourceFragment()
        if (sourceFragment == AppConstant.SEARCH_EMPLOYEE_SCREEN) {
            // Use popBackStack to go back to search results with all filters preserved
            try {
                if (findNavController().previousBackStackEntry != null) {
                    findNavController().popBackStack()
                    return
                }
            } catch (e: Exception) {
                // Fallback to navigate if popBackStack fails
            }
        }

        val sourceToDestinationMap = mapOf(
            AppConstant.HOME_SCREEN to R.id.openHomeScreen,
            AppConstant.APPLICANTS_SCREEN to R.id.openApplicantsScreen,
            AppConstant.POST_JOB_SCREEN to R.id.openPostJobsScreen,
            AppConstant.NEW_PROFILE_SCREEN to R.id.openNewProfileFragment,
            AppConstant.VISITED_PROFILE_SCREEN to R.id.openVisitedProfileFragment,
            AppConstant.SHORTLISTED_PROFILE_SCREEN to R.id.openShortListedProfileFragment,
            AppConstant.SEARCH_EMPLOYEE_SCREEN to R.id.openSearchEmployeeScreen,

            )
        val destination = sourceToDestinationMap[sourceFragment]
        if (destination != null) {
            try {
                findNavController().navigate(destination)
            } catch (e: IllegalArgumentException) {
                alertErrorDialog("Navigation path invalid or not found.")
            }
        } else {
            // If no source fragment is set and we're not in OpenProfileActivity,
            // try to navigate back using the navigation controller's back stack
            try {
                if (findNavController().previousBackStackEntry != null) {
                    findNavController().popBackStack()
                } else {
                    // If there's no back stack, finish the activity
                    requireActivity().finish()
                }
            } catch (e: Exception) {
                // Fallback: finish the activity if navigation fails
                requireActivity().finish()
            }
        }


    }

    override fun onClick(v: View?) {
        when (v!!.id) {

            R.id.btStatus -> {
                if (isShortListed == 0 && binding.btStatus.text == getString(R.string.shortlist)) {
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        shortListUser()
                    }
                } else if (isShortListed == 1 && binding.btStatus.text == getString(R.string.already_shortlist)) {
                    if (!isNetworkAvailable(requireActivity())) {
                        alertErrorDialog(getString(R.string.no_internet))
                    } else {
                        deleteShortListUser()
                    }
                }
            }


            R.id.btBack -> {
                goBack()
            }


            R.id.btViewResume -> {
                if (resumeUrl != null) {
                    val bundle = Bundle()
                    bundle.putString(
                        AppConstant.PDF_URL,
                        AppConstant.MEDIA_BASE_URL + resumeUrl
                    )
                    bundle.putString(
                        AppConstant.USER_DETAIL,
                        requireArguments().getString(AppConstant.USER_DETAIL)
                    )
                    bundle.putString(
                        AppConstant.SOURCE_FRAGMENT,
                        AppConstant.USER_PROFILE_VIEW_SCREEN
                    )
                    findNavController().navigate(R.id.openPDFScreen, bundle)
                } else {
                    Toast.makeText(requireContext(), "Resume is not found", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    }


    // This Function is used for apply the jobs
    private fun shortListUser() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            employerViewModel.shortListUser(sessionManager.getBearerToken(), userId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            binding.btStatus.setBackgroundResource(R.drawable.btdark_blue_bg)
                            binding.btStatus.setTextColor(ContextCompat.getColor(requireContext(),R.color.white))
                            binding.btStatus.text = getString(R.string.already_shortlist)
                            isShortListed = 1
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

    private fun createChannelList() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            employerViewModel.createChannelList(
                sessionManager.getBearerToken(),
                userId.toString()
            )
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            val data = checkFieldObject(jsonObjectData["data"])

                            if (data != null) {
                                val channelId = checkFieldSting(data.get("id"))
                                val intent = Intent(requireActivity(), ChatActivity::class.java)
                                intent.putExtra(AppConstant.CHANNEL_ID, channelId)
                                intent.putExtra(AppConstant.RECEIVER_NAME, userName)
                                intent.putExtra(AppConstant.USER_ID, userId)
                                intent.putExtra(
                                    AppConstant.RECEIVER_PROFILE_PICTURE,
                                    userProfielPicture
                                )
                                intent.putExtra(AppConstant.USER_ROLE, AppConstant.USER_ROLE_SEEKER)
                                requireActivity().startActivity(intent)
                            }

                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }

    }


    private fun deleteShortListUser() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {

            employerViewModel.deleteShortListUser(sessionManager.getBearerToken(), userId)
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            binding.btStatus.setBackgroundResource(R.drawable.btdark_blue_bg)
                            binding.btStatus.setTextColor(ContextCompat.getColor(requireContext(),R.color.white))
                            binding.btStatus.text = getString(R.string.shortlist)
                            isShortListed = 0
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

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Convert 20dp to pixels (approximately 20 * density)
            val extraPadding = (20 * resources.displayMetrics.density).toInt()
            
            // Add top padding to header to avoid notch/status bar
            binding.header.updatePadding(
                top = systemBars.top + extraPadding
            )
            
            insets
        }
    }

}