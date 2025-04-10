package com.apanajob.view.fragment.employer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.apanajob.R
import com.apanajob.view.activity.ChatActivity
import com.apanajob.view.adapter.FamilyRelationAdapter
import com.apanajob.view.adapter.WorkExperienceAdapter
import com.apanajob.data.models.UserData
import com.apanajob.databinding.FragmentUserProfileViewBinding
import com.apanajob.viewModel.EmployerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseFragment
import com.apanajob.utility.SessionManager
import com.apanajob.utility.ValidationData.isNetworkAvailable
import kotlinx.coroutines.launch


class UserProfileViewFragment : BaseFragment(), View.OnClickListener {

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

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    if (sessionManager.getSourceFragment() == AppConstant.HOME_SCREEN) {
                        findNavController().navigate(R.id.openHomeScreen)
                    } else if (sessionManager.getSourceFragment() == AppConstant.APPLICANTS_SCREEN) {
                        findNavController().navigate(R.id.openApplicantsScreen)
                    } else if (sessionManager.getSourceFragment() == AppConstant.POST_JOB_SCREEN) {
                        findNavController().navigate(R.id.openPostJobsScreen)
                    } else if (sessionManager.getSourceFragment() == AppConstant.NEW_PROFILE_SCREEN) {
                        findNavController().navigate(R.id.openNewProfileFragment)
                    } else if (sessionManager.getSourceFragment() == AppConstant.VISITED_PROFILE_SCREEN) {
                        findNavController().navigate(R.id.openVisitedProfileFragment)
                    } else if (sessionManager.getSourceFragment() == AppConstant.SHORTLISTED_PROFILE_SCREEN) {
                        findNavController().navigate(R.id.openShortListedProfileFragment)
                    } else if (sessionManager.getSourceFragment() == AppConstant.SEARCH_EMPLOYEE_SCREEN) {
                        findNavController().navigate(R.id.openHomeScreen)
                    } else {
                        alertErrorDialog("Path Not Found")
                    }
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        val arrayListJson = requireArguments().getString(AppConstant.USER_DETAIL)
        val type = object : TypeToken<UserData>() {}.type
        val userData: UserData = Gson().fromJson(arrayListJson, type)

        isShortListed = userData.is_shortlisted
        userId = userData.id

        if (isShortListed == 1) {
            binding.btStatus.text = getString(R.string.already_shortlist)
        } else {
            binding.btStatus.text = getString(R.string.shortlist)
        }

        setProfile(userData)

        binding.btBack.setOnClickListener(this)
        binding.btViewResume.setOnClickListener(this)
        binding.btStatus.setOnClickListener(this)
        binding.btMessage.setOnClickListener(this)

        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        } else {
            lifecycleScope.launch {
                employerViewModel.visitedUser(sessionManager.getBearerToken(), userId)
            }
        }


    }

    // This Function is used for set screen
    private fun setProfile(userData: UserData) {
        userName = userData.name
        userProfielPicture = userData.avatar

        binding.etName.text = userData.name

        binding.etGender.text = userData.gender_label
        binding.txtMaritalStatus.text = userData.marrital_status_label
        binding.etDob.text = userData.dob
        binding.txtAge.text = userData.age_range_label
        binding.etEmail.text = userData.email
        binding.etPhone.text = userData.mobile
        binding.txtState.text = userData.state_name
        binding.txtCity.text = userData.city_name
        binding.txtZip.text = userData.zip
        binding.txtSubDistrict.text = userData.sub_district
        binding.txtVillage.text = userData.village
        binding.txtAddress.text = userData.address

        binding.etBio.text = userData.bio
        binding.etTransport.text = userData.transport_facility
        binding.etSkill.text = userData.skills
        binding.etPhysically.text = userData.physically_fit
        binding.etDisability.text = userData.disability
        binding.etProfileType.text = userData.profile_type
        binding.etRole.text = userData.role
        binding.txtShortTermJob.text = userData.interested_for_short_term_jobs
        binding.txtCurrentJobStatus.text = userData.job_looking_status_label

        binding.txtWorkExperience.text = userData.work_experience_label
        binding.txtExpectedSalary.text = userData.salary_expectation_label
        binding.txtJobPreference.text = userData.job_preference_label
        binding.txtExperiencedBusinessType.text = userData.experienced_business_type_label

        resumeUrl = userData.resume

        Glide.with(requireActivity())
            .load(AppConstant.MEDIA_BASE_URL + userProfielPicture)
            .placeholder(R.drawable.demo_user).into(binding.tvProfile)


        if (userData.workExperience != null) {
            if (userData.workExperience.isEmpty()) {
                binding.tvNoWorkExperience.visibility = View.VISIBLE
                binding.workExprienceRecycleView.visibility = View.GONE
            } else {
                binding.workExprienceRecycleView.adapter =
                    WorkExperienceAdapter(userData.workExperience, requireContext(), 0)
                binding.workExprienceRecycleView.layoutManager =
                    LinearLayoutManager(requireContext())
                binding.tvNoWorkExperience.visibility = View.GONE
                binding.workExprienceRecycleView.visibility = View.VISIBLE
            }

        } else {
            binding.tvNoWorkExperience.visibility = View.VISIBLE
            binding.workExprienceRecycleView.visibility = View.GONE
        }


        if (userData.family != null) {
            if (userData.family.isEmpty()) {
                binding.tvNoFamilyRecord.visibility = View.VISIBLE
                binding.familyBackgroundRecycleView.visibility = View.GONE

            } else {
                binding.familyBackgroundRecycleView.adapter =
                    FamilyRelationAdapter(userData.family, requireContext(), 0)
                binding.familyBackgroundRecycleView.layoutManager =
                    LinearLayoutManager(requireContext())

                binding.tvNoFamilyRecord.visibility = View.GONE
                binding.familyBackgroundRecycleView.visibility = View.VISIBLE
            }

        } else {
            binding.tvNoFamilyRecord.visibility = View.VISIBLE
            binding.familyBackgroundRecycleView.visibility = View.GONE
        }

    }

    private fun showJobDetailsPage(){
        createChannelList()
    }

    override fun onClick(v: View?) {
        when (v!!.id) {

            R.id.btMessage -> {
                showJobDetailsPage()
            }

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
                if (sessionManager.getSourceFragment() == AppConstant.HOME_SCREEN) {
                    findNavController().navigate(R.id.openHomeScreen)
                } else if (sessionManager.getSourceFragment() == AppConstant.APPLICANTS_SCREEN) {
                    findNavController().navigate(R.id.openApplicantsScreen)
                } else if (sessionManager.getSourceFragment() == AppConstant.NEW_PROFILE_SCREEN) {
                    findNavController().navigate(R.id.openNewProfileFragment)
                } else if (sessionManager.getSourceFragment() == AppConstant.VISITED_PROFILE_SCREEN) {
                    findNavController().navigate(R.id.openVisitedProfileFragment)
                } else if (sessionManager.getSourceFragment() == AppConstant.SHORTLISTED_PROFILE_SCREEN) {
                    findNavController().navigate(R.id.openShortListedProfileFragment)
                } else if (sessionManager.getSourceFragment() == AppConstant.SEARCH_EMPLOYEE_SCREEN) {
                    findNavController().navigate(R.id.openHomeScreen)
                } else {
                    alertErrorDialog("Path Not Found")
                }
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
                            binding.btStatus.setTextColor(resources.getColor(R.color.white))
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
                                intent.putExtra(
                                    AppConstant.RECEIVER_PROFILE_PICTURE,
                                    userProfielPicture
                                )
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
                            binding.btStatus.setTextColor(resources.getColor(R.color.white))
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




}