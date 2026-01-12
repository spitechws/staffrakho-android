package com.apanajob.view.fragment.jobSeeker

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.apanajob.R
import com.apanajob.databinding.FragmentCompanyDetailBinding
import com.apanajob.viewModel.JobSeekerViewModel
import com.apanajob.utility.AppConstant
import com.apanajob.utility.AppHelper.showCallStack
import com.apanajob.utility.BaseFragment
import com.apanajob.utility.SessionManager
import kotlinx.coroutines.launch

class CompanyDetailFragment : BaseFragment() , View.OnClickListener {


    lateinit var binding : FragmentCompanyDetailBinding
    lateinit var sessionManager: SessionManager
    lateinit var jobSeekerViewModel: JobSeekerViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentCompanyDetailBinding.inflate(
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

        // Setup window insets to handle notch and system bars
        setupWindowInsets()

        // Check if we're in profile context (no job details) or job context (with job details)
        val isProfileContext = requireArguments().getString(AppConstant.JOB_DETAIL).isNullOrEmpty()
        Log.d("CompanyDetailFragment", "Context: ${if (isProfileContext) "Profile" else "Job"}, Arguments: ${requireArguments().keySet()}")

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    if (isProfileContext) {
                        // When accessed from profile context (nav_graph_open_profile), 
                        // just finish the activity since this is a standalone view
                        requireActivity().finish()
                    } else {
                        // Navigate back to job details screen when accessed from job context
                        val jobDetail = requireArguments().getString(AppConstant.JOB_DETAIL)
                        val bundle = Bundle()
                        bundle.putString(AppConstant.JOB_DETAIL, jobDetail)
                        findNavController().navigate(R.id.openJobDetailsScreen, bundle)
                    }
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.btBack.setOnClickListener(this)
        binding.btDetails.setOnClickListener(this)
        binding.btPhotos.setOnClickListener(this)

        getCompanyDetails()
        showDetails()
    }

    @SuppressLint("SetTextI18n")
    private fun getCompanyDetails(){
        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            jobSeekerViewModel.getCompanyDetails(sessionManager.getBearerToken() ,
                requireArguments().getString(AppConstant.USER_ID).toString()
            )
                .observe(viewLifecycleOwner) { jsonObject ->
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        binding.tvProgressBar.visibility = View.GONE
                        try {
                            Log.e("getCompanyDetails",jsonObjectData["data"].toString())
                            binding.etCompanyAndStoreName.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["company_name"])
                            binding.etCategory.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["category_name"])
                            binding.etSubCategory.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["sub_category_name"])
                            binding.etAddress.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["address"])

                            binding.etVillage.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["village"])

                            binding.etState.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["state_name"])
                            binding.etCity.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["city_name"])
                            binding.etZip.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["zip"])

                            binding.etOpeningHours.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["from_time"]) + " - " + checkFieldSting(
                                    jsonObjectData["data"].asJsonObject["to_time"]
                                )


                            binding.etWorkingHoursBoys.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["boys_from_time"]) + " - " + checkFieldSting(
                                    jsonObjectData["data"].asJsonObject["boys_to_time"]
                                )


                            binding.etWorkingHoursGirls.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["girls_from_time"]) + " - " + checkFieldSting(
                                    jsonObjectData["data"].asJsonObject["girls_to_time"]
                                )

                            if (checkFieldArray(jsonObjectData["data"].asJsonObject["opening_days"]) != null){
                                binding.etOpeningDays.text = checkFieldArray(jsonObjectData["data"].asJsonObject["opening_days"])!!.joinToString(",")
                            }



                            binding.etContactNo.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["mobile"])
                            binding.etNoOfFloor.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["floor"])
                            binding.etCompanyLook.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["company_look_label"])

                            binding.etTypeOfBusiness.text =
                                checkFieldSting(jsonObjectData["data"].asJsonObject["business_type"])


                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["logo"]))
                                .placeholder(R.drawable.company_icon).into(binding.tvProfile)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["banner"]))
                                .placeholder(R.drawable.no_image).into(binding.tvBannerImage)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo1"]))
                                .placeholder(R.drawable.no_image).into(binding.tvIp1)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo2"]))
                                .placeholder(R.drawable.no_image).into(binding.tvIp2)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo3"]))
                                .placeholder(R.drawable.no_image).into(binding.tvIp3)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo4"]))
                                .placeholder(R.drawable.no_image).into(binding.tvEp1)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo5"]))
                                .placeholder(R.drawable.no_image).into(binding.tvEp2)

                            Glide.with(requireActivity())
                                .load(AppConstant.MEDIA_BASE_URL + checkFieldSting(jsonObjectData["data"].asJsonObject["photo6"]))
                                .placeholder(R.drawable.no_image).into(binding.tvEp3)


                            showDetails()

                        } catch (e: Throwable) {
                            alertErrorDialog(e.toString(),e)
                        }
                    }
                }

        }

    }

    // This Function is used for display details screen
    private fun showDetails() {
        binding.btDetails.setTextColor(ContextCompat.getColor(requireContext(),R.color.blueTextColor))
        binding.btPhotos.setTextColor(ContextCompat.getColor(requireContext(),R.color.lightTextColor))
        binding.tvPersonalDetail.visibility = View.VISIBLE
        binding.tvPhotosBox.visibility = View.GONE
    }

    // This Function is used for display photos screen
    private fun showPhotos() {
        binding.btDetails.setTextColor(ContextCompat.getColor(requireContext(),R.color.lightTextColor))
        binding.btPhotos.setTextColor(ContextCompat.getColor(requireContext(),R.color.blueTextColor))
        binding.tvPhotosBox.visibility = View.VISIBLE
        binding.tvPersonalDetail.visibility = View.GONE
    }

    override fun onClick(p0: View?) {
        when (p0!!.id) {

            R.id.btBack -> {
                // Check if we're in profile context (no job details) or job context (with job details)
                val isProfileContext = requireArguments().getString(AppConstant.JOB_DETAIL).isNullOrEmpty()
                
                if (isProfileContext) {
                    // When accessed from profile context (nav_graph_open_profile), 
                    // just finish the activity since this is a standalone view
                    requireActivity().finish()
                } else {
                    // Navigate back to job details screen when accessed from job context
                    val jobDetail = requireArguments().getString(AppConstant.JOB_DETAIL)
                    val bundle = Bundle()
                    bundle.putString(AppConstant.JOB_DETAIL, jobDetail)
                    findNavController().navigate(R.id.openJobDetailsScreen, bundle)
                }
            }

            R.id.btDetails -> {
                showDetails()
            }

            R.id.btPhotos -> {
                showPhotos()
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