package com.urwayittech.staffrakho.fragment.jobScreen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.activity.JobActivity
import com.urwayittech.staffrakho.adapter.JobsListAdapter
import com.urwayittech.staffrakho.dataModel.AppliedJobDataModel
import com.urwayittech.staffrakho.databinding.FragmentAppliedJobBinding
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.SessionManager


class AppliedJobFragment : Fragment(){

    lateinit var binding : FragmentAppliedJobBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAppliedJobBinding.inflate(LayoutInflater.from(requireActivity()), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                findNavController().navigate(R.id.openHomeScreen)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.appliedJobRefresh.setOnRefreshListener{
            binding.appliedJobRefresh.isRefreshing = false
        }

        binding.btAppliedJob.setOnClickListener(){
            showAppliedJob()
        }

        binding.btInReviewJob.setOnClickListener(){
            showInReviewJob()
        }


        showAppliedJob()
     }

    private fun getJobList(jobType: Int): ArrayList<AppliedJobDataModel> {
    val appliedJobList  = ArrayList<AppliedJobDataModel>()

        for (i in 0..5){
            appliedJobList.add(AppliedJobDataModel(
                1,
                "https://miro.medium.com/v2/resize:fit:750/1*aUT1pcBqSFsq-cNvKK3UHg.jpeg",
                "Android Developer",
                "IT and Software",
                "3 Year",
                "5 Year",
                "Pronero Consultancy Services Pvt. Ltd.",
                "Work Form Home",
                "+91 9517401302",
                "Mon",
                "Fri",
                "10:00AM",
                "08:00PM",
                 jobType,
                "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                "BCA , BTech",
                "35000",
                "50000",
                "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                "https://www.urwayitttech.com",
                "rhishabhgupta123456@gmail.com",
                "+91 9517401302",
                "Noida Sec 60 Uttar Pradesh  , India"
            ))

            appliedJobList.add(AppliedJobDataModel(
                1,
                "https://miro.medium.com/v2/resize:fit:750/1*aUT1pcBqSFsq-cNvKK3UHg.jpeg",
                "Android Developer",
                "IT and Software",
                "3 Year",
                "5 Year",
                "Pronero Consultancy Services Pvt. Ltd.",
                "Work Form Home",
                "+91 9517401302",
                "Mon",
                "Fri",
                "10:00AM",
                "08:00PM",
                jobType,
                "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                "BCA , BTech",
                "35000",
                "50000",
                "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                "https://www.urwayitttech.com",
                "rhishabhgupta123456@gmail.com",
                "+91 9517401302",
                "Noida Sec 60 Uttar Pradesh  , India"
            ))
        }

        return appliedJobList
    }

    private fun showAppliedJob(){
        binding.appliedText.setTextColor( resources.getColor(R.color.blueTextColor) )
        binding.inReviewText.setTextColor( resources.getColor(R.color.lightTextColor) )

        binding.tvAppliedLine.visibility = View.VISIBLE
        binding.tvInReviewLine.visibility = View.GONE

        binding.appliedJobRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.appliedJobRecyclerView.adapter = JobsListAdapter(getJobList(1), requireActivity() , AppConstant.JOB_APPLIED_SCREEN)

    }

    private fun showInReviewJob(){
        binding.appliedText.setTextColor( resources.getColor(R.color.lightTextColor) )
        binding.inReviewText.setTextColor( resources.getColor(R.color.blueTextColor) )

        binding.tvAppliedLine.visibility = View.GONE
        binding.tvInReviewLine.visibility = View.VISIBLE
        binding.appliedJobRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.appliedJobRecyclerView.adapter = JobsListAdapter(getJobList(2), requireActivity() , AppConstant.JOB_APPLIED_SCREEN)

    }



    override fun onResume() {
        super.onResume()
        val activity = requireActivity() as JobActivity
        activity.openAppliedJobScreen()
    }
}