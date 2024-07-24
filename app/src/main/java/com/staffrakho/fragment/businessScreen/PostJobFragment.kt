package com.staffrakho.fragment.businessScreen

import android.annotation.SuppressLint
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.staffrakho.R
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.adapter.PostJobAdapter
import com.staffrakho.adapter.UserProfileAdapter
import com.staffrakho.dataModel.MyJobs
import com.staffrakho.dataModel.PostJobDataModel
import com.staffrakho.dataModel.UserProfileDataModel
import com.staffrakho.databinding.FragmentPostJobBinding
import com.staffrakho.fragment.bottomSheetFilter.BottomSheetEmployerProfileEditDialog
import com.staffrakho.fragment.bottomSheetFilter.BottomSheetJobDialog
import com.staffrakho.networkModel.employerNetworkPannel.EmployerViewModel
import com.staffrakho.utility.BaseFragment
import com.staffrakho.utility.SessionManager
import kotlinx.coroutines.launch


class PostJobFragment : BaseFragment() , View.OnClickListener {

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


        binding.appliedJobRefresh.setOnRefreshListener {
            getPostJobs()
        }

        binding.applicantRefresh.setOnRefreshListener {
            binding.applicantRefresh.isRefreshing = false
        }

        binding.btAddJob.setOnClickListener(this)
        binding.btShowPostJobs.setOnClickListener(this)
        binding.btShowApplicants.setOnClickListener(this)

        showPostJobs()


        binding.applicantRecyclerView.adapter = UserProfileAdapter(getProfiles() , requireActivity())
        binding.applicantRecyclerView.layoutManager = LinearLayoutManager(requireContext())

    }

    private fun getProfiles(): ArrayList<UserProfileDataModel> {

        val demoList = ArrayList<UserProfileDataModel>()

        for (i in 0..10){
            demoList.add(UserProfileDataModel("Fazil Mark",null))
        }

        return demoList

    }
   /* private fun getApplicants() {
        binding.tvProgressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            employerViewModel.getAllMyJobs(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    binding.applicantRefresh.isRefreshing = false
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val jobList =
                                Gson().fromJson(jsonObjectData, ProfileDataModel::class.java)

                            Log.e("Applied Job",jobList.toString())

                            val adapter = UserProfileAdapter(jobList.data, requireActivity())
                            binding.applicantRecyclerView.adapter = adapter
                            binding.applicantRecyclerView.layoutManager = LinearLayoutManager(requireContext())


                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }


    }
*/
    override fun onClick(p0: View?) {
        when(p0!!.id){
            R.id.btAddJob ->{
                val bottomSheetFragment = BottomSheetJobDialog(null)
                bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
            }

            R.id.btShowPostJobs ->{
                showPostJobs()
            }

            R.id.btShowApplicants ->{
                showApplicant()
            }

        }

    }

    private fun getPostJobs() {
        binding.tvProgressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            employerViewModel.getAllMyJobs(sessionManager.getBearerToken())
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    binding.appliedJobRefresh.isRefreshing = false
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {
                            val jobList =
                                Gson().fromJson(jsonObjectData, PostJobDataModel::class.java)

                            Log.e("Applied Job",jobList.toString())

                            val adapter = PostJobAdapter(jobList.data, requireActivity())
                            binding.postJobRecyclerView.adapter = adapter
                            binding.postJobRecyclerView.layoutManager = LinearLayoutManager(requireContext())

                            adapter.setOnRequestAction(object : PostJobAdapter.OnRequestAction  {
                                override fun editItem(item: MyJobs) {
                                    editJobs(item)
                                }

                                override fun deleteItem(item: MyJobs) {
                                    deleteAccountAlertBox(item)
                                }

                                override fun viewItem(item: MyJobs) {
                                    viewJobs(item)
                                }

                            } )

                        } catch (e: Exception) {
                            alertErrorDialog(e.message)
                        }
                    }
                }
        }

    }

    @SuppressLint("SetTextI18n")
    private fun deleteAccountAlertBox(item: MyJobs) {
        val deleteAccountDialog = Dialog(requireContext())
        deleteAccountDialog.setContentView(R.layout.delete_item_alert_dialog)
        deleteAccountDialog.setCancelable(true)

        val btYes: TextView = deleteAccountDialog.findViewById(R.id.yes)
        val btNo: TextView = deleteAccountDialog.findViewById(R.id.no)
        val title: TextView = deleteAccountDialog.findViewById(R.id.title)

        title.text = "Are you want to delete this job"

        btNo.setOnClickListener {
            deleteAccountDialog.dismiss()
        }

        btYes.setOnClickListener {
            deleteAccountDialog.dismiss()
            if (!isNetworkAvailable()) {
                alertErrorDialog(getString(R.string.no_internet))
            } else {
                if (!isNetworkAvailable()) {
                    alertErrorDialog(getString(R.string.no_internet))
                } else {
                    deleteJobs(item)
                }

            }

        }

        deleteAccountDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        deleteAccountDialog.show()
    }

    private fun viewJobs(item: MyJobs) {

    }

    private fun editJobs(item: MyJobs) {
        val bottomSheetFragment = BottomSheetJobDialog(item)
        bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
    }

    private fun deleteJobs(item: MyJobs) {
        lifecycleScope.launch {
            employerViewModel.deleteMyJobs(
                sessionManager.getBearerToken(),
                item.id
            ).observe(viewLifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(jsonObject)
                Log.e("Edit Profile", "True")
                if (jsonObjectData != null) {
                    try {
                        Toast.makeText(requireContext(), "Job Deleted Successfully", Toast.LENGTH_SHORT).show()
                        getPostJobs()
                    } catch (e: Exception) {
                        alertErrorDialog(e.toString())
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

    private fun showPostJobs(){
        binding.showJobsText.setTextColor(resources.getColor(R.color.blueTextColor))
        binding.showJobsLines.visibility = View.VISIBLE
        binding.showApplicantsText.setTextColor(resources.getColor(R.color.lightTextColor))
        binding.showApplicantsLine.visibility = View.GONE

        binding.subHeader.visibility = View.VISIBLE
        binding.appliedJobRefresh.visibility = View.VISIBLE
        binding.applicantRefresh.visibility = View.GONE

        getPostJobs()
    }

    private fun showApplicant(){
        binding.showJobsText.setTextColor(resources.getColor(R.color.lightTextColor))
        binding.showJobsLines.visibility = View.GONE
        binding.showApplicantsText.setTextColor(resources.getColor(R.color.blueTextColor))
        binding.showApplicantsLine.visibility = View.VISIBLE

        binding.subHeader.visibility = View.GONE
        binding.appliedJobRefresh.visibility = View.GONE
        binding.applicantRefresh.visibility = View.VISIBLE
    }


}