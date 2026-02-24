package org.staffrakho.view.fragment.jobSeeker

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
import com.google.gson.Gson
import org.staffrakho.R
import org.staffrakho.view.adapter.JobsListAdapter
import org.staffrakho.data.models.AppliedJobDataModel
import org.staffrakho.data.models.JobList
import org.staffrakho.databinding.FragmentFavouriteBinding
import org.staffrakho.viewModel.JobSeekerViewModel
import org.staffrakho.utility.AppConstant
import org.staffrakho.utility.BaseFragment
import org.staffrakho.utility.SessionManager
import org.staffrakho.utility.ValidationData.isNetworkAvailable
import kotlinx.coroutines.launch


class FavouriteFragment : BaseFragment() {


    lateinit var binding: FragmentFavouriteBinding
    private lateinit var sessionManager: SessionManager
    lateinit var jobSeekerViewModel: JobSeekerViewModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentFavouriteBinding.inflate(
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

        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openHomeScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.btBack.setOnClickListener() {
            findNavController().navigate(R.id.openHomeScreen)
        }


        if (!isNetworkAvailable(requireActivity())) {
            alertErrorDialog(getString(R.string.no_internet))
        } else {
            getFavouriteJobs()
        }

    }


    private fun getFavouriteJobs() {
        binding.tvProgressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            jobSeekerViewModel.getFavouriteJobs(
                sessionManager.getBearerToken(),
            ).observe(viewLifecycleOwner) { jsonObject ->

                binding.tvProgressBar.visibility = View.GONE

                val jsonObjectData = checkResponse(jsonObject)
                if (jsonObjectData != null) {
                    try {
                        val jobList =
                            Gson().fromJson(jsonObjectData, AppliedJobDataModel::class.java)
                        binding.recycleView.layoutManager =
                            LinearLayoutManager(requireContext())
                        val jobAdapter =
                            JobsListAdapter(jobList.data, requireContext())
                        binding.recycleView.adapter = jobAdapter
                        jobAdapter.setOnRequestAction(object : JobsListAdapter.OnRequestAction {
                            override fun viewJobs(item: JobList) {
                                showJobDetailsPage(item)
                            }

                            override fun savedJob(item: JobList) {
                                TODO("Not yet implemented")
                            }


                            override fun unSavedJob(item: JobList) {
                                if (!isNetworkAvailable(requireActivity())) {
                                    alertErrorDialog(getString(R.string.no_internet))
                                } else {
                                    unSavedTheJob(item)
                                }

                            }
                        })

                    } catch (e: Exception) {
                        alertErrorDialog(e.message.toString())
                    }
                }

            }

        }
    }


    private fun showJobDetailsPage(item: JobList){
        sessionManager.setSourceFragment(AppConstant.FAVORITE_JOBS)
        val bundle = Bundle()
        bundle.putString(AppConstant.JOB_DETAIL, Gson().toJson(item))
        findNavController().navigate(R.id.openJobDetailsScreen, bundle)
    }



    private fun unSavedTheJob(item: JobList) {
        lifecycleScope.launch {
            binding.tvProgressBar.visibility = View.VISIBLE

            jobSeekerViewModel.unSavedJob(sessionManager.getBearerToken(), item.id)
                .observe(viewLifecycleOwner) { jsonObject ->
                    binding.tvProgressBar.visibility = View.GONE
                    val jsonObjectData = checkResponse(jsonObject)
                    if (jsonObjectData != null) {
                        try {

                            Toast.makeText(
                                requireContext(),
                                jsonObjectData["message"].asString,
                                Toast.LENGTH_SHORT
                            ).show()

                            getFavouriteJobs()


                        } catch (e: Exception) {
                            alertErrorDialog(e.toString())
                        }
                    }
                }

        }

    }


}