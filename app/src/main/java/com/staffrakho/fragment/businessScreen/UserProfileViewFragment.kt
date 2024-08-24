package com.staffrakho.fragment.businessScreen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.staffrakho.R
import com.staffrakho.adapter.FamilyRelationAdapter
import com.staffrakho.adapter.WorkExperienceAdapter
import com.staffrakho.dataModel.UserData
import com.staffrakho.databinding.FragmentUserProfileViewBinding
import com.staffrakho.utility.AppConstant
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager


class UserProfileViewFragment : BaseFragment(), View.OnClickListener {

    lateinit var binding: FragmentUserProfileViewBinding
    private var resumeUrl: String? = null

    lateinit var sessionManager: SessionManager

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

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    if (sessionManager.getSourceFragment() == AppConstant.HOME_SCREEN) {
                        findNavController().navigate(R.id.openHomeScreen)
                    } else if (sessionManager.getSourceFragment() == AppConstant.APPLICANTS_SCREEN) {
                        findNavController().navigate(R.id.openApplicantsScreen)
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


        setProfile(userData)

        binding.btBack.setOnClickListener(this)
        binding.btPersonal.setOnClickListener(this)
        binding.btProfessional.setOnClickListener(this)
        binding.btViewResume.setOnClickListener(this)
    }

    // This Function is used for set screen
    private fun setProfile(userData: UserData) {
        binding.etName.text = userData.name
        binding.etEmail.text = userData.email
        binding.etPhone.text = userData.mobile
        binding.etGender.text = userData.gender_label
        binding.etRole.text = userData.role
        binding.etDob.text = userData.dob
        binding.etBio.text = userData.bio
        binding.etSkill.text = userData.skills
        binding.etTransport.text = userData.transport_facility
        binding.etPhysically.text = userData.physically_fit
        binding.etProfileType.text = userData.profile_type
        binding.etDisability.text = userData.disability

        resumeUrl = userData.resume

        if (userData.workExperience != null) {
            if (userData.workExperience.isEmpty()){
                binding.tvNoWorkExperience.visibility = View.VISIBLE
                binding.workExprienceRecycleView.visibility = View.GONE
            }else{
                binding.workExprienceRecycleView.adapter =
                    WorkExperienceAdapter(userData.workExperience, requireContext(), 0)
                binding.workExprienceRecycleView.layoutManager = LinearLayoutManager(requireContext())
                binding.tvNoWorkExperience.visibility = View.GONE
                binding.workExprienceRecycleView.visibility = View.VISIBLE
            }

        }else{
            binding.tvNoWorkExperience.visibility = View.VISIBLE
            binding.workExprienceRecycleView.visibility = View.GONE
        }


        if (userData.family != null) {
            if (userData.family.isEmpty()){
                binding.tvNoFamilyRecord.visibility = View.VISIBLE
                binding.familyBackgroundRecycleView.visibility = View.GONE

            }else{
                binding.familyBackgroundRecycleView.adapter =
                    FamilyRelationAdapter(userData.family, requireContext(), 0)
                binding.familyBackgroundRecycleView.layoutManager =
                    LinearLayoutManager(requireContext())

                binding.tvNoFamilyRecord.visibility = View.GONE
                binding.familyBackgroundRecycleView.visibility = View.VISIBLE
            }

        }else{
            binding.tvNoFamilyRecord.visibility = View.VISIBLE
            binding.familyBackgroundRecycleView.visibility = View.GONE
        }


        showPersonal()
    }

    override fun onClick(v: View?) {
        when (v!!.id) {

            R.id.btBack -> {
                if (sessionManager.getSourceFragment() == AppConstant.HOME_SCREEN) {
                    findNavController().navigate(R.id.openHomeScreen)
                } else if (sessionManager.getSourceFragment() == AppConstant.APPLICANTS_SCREEN) {
                    findNavController().navigate(R.id.openApplicantsScreen)
                } else if (sessionManager.getSourceFragment() == AppConstant.SEARCH_EMPLOYEE_SCREEN) {
                    findNavController().navigate(R.id.openHomeScreen)
                } else {
                    alertErrorDialog("Path Not Found")
                }
            }

            R.id.btPersonal -> {
                showPersonal()
            }

            R.id.btProfessional -> {
                showProfessional()
            }

            R.id.btViewResume -> {
                if (resumeUrl != null) {
                    val bundle = Bundle()
                    bundle.putString(AppConstant.PDF_URL, AppConstant.MEDIA_BASE_URL + resumeUrl)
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

    // This Function is used for display personal screen
    private fun showPersonal() {
        binding.btPersonal.setTextColor(resources.getColor(R.color.blueTextColor))
        binding.btProfessional.setTextColor(resources.getColor(R.color.lightTextColor))
        binding.tvPersonalDetail.visibility = View.VISIBLE
        binding.tvProfessionalDeatils.visibility = View.GONE
    }

    // This Function is used for display Professional screen
    private fun showProfessional() {
        binding.btPersonal.setTextColor(resources.getColor(R.color.lightTextColor))
        binding.btProfessional.setTextColor(resources.getColor(R.color.blueTextColor))
        binding.tvProfessionalDeatils.visibility = View.VISIBLE
        binding.tvPersonalDetail.visibility = View.GONE
    }


}