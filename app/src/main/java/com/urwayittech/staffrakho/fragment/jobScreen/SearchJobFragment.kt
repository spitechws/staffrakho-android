package com.urwayittech.staffrakho.fragment.jobScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.adapter.JobsListAdapter
import com.urwayittech.staffrakho.dataModel.AppliedJobDataModel
import com.urwayittech.staffrakho.databinding.FragmentSearchJobBinding
import com.urwayittech.staffrakho.fragment.bottomSheetFilter.BottomSheetJobFilterDialog
import com.urwayittech.staffrakho.utility.AppConstant
import com.urwayittech.staffrakho.utility.SessionManager


class SearchJobFragment : Fragment() {

    lateinit var binding: FragmentSearchJobBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSearchJobBinding.inflate(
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
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.openHomeScreen)
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.btFilter.setOnClickListener(){
            val bottomSheetFragment = BottomSheetJobFilterDialog()
            bottomSheetFragment.show(childFragmentManager, bottomSheetFragment.tag)
        }

        binding.searchJobJobRecycleView.layoutManager = LinearLayoutManager(requireContext())
        binding.searchJobJobRecycleView.adapter =
            JobsListAdapter(getJobList(), requireContext(), AppConstant.HOME_SCREEN)

    }

    private fun getJobList(): ArrayList<AppliedJobDataModel> {
        val appliedJobList = ArrayList<AppliedJobDataModel>()

        for (i in 0..5) {

            appliedJobList.add(
                AppliedJobDataModel(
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
                    0,
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "BCA , BTech",
                    "35000",
                    "50000",
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "https://www.urwayitttech.com",
                    "rhishabhgupta123456@gmail.com",
                    "+91 9517401302",
                    "Noida Sec 60 Uttar Pradesh  , India"
                )
            )

            appliedJobList.add(
                AppliedJobDataModel(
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
                    1,
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "BCA , BTech",
                    "35000",
                    "50000",
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "https://www.urwayitttech.com",
                    "rhishabhgupta123456@gmail.com",
                    "+91 9517401302",
                    "Noida Sec 60 Uttar Pradesh  , India"
                )
            )

            appliedJobList.add(
                AppliedJobDataModel(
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
                    2,
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "BCA , BTech",
                    "35000",
                    "50000",
                    "We are seeking a highly skilled and experienced Senior Android Developer to join our dynamic team. The ideal candidate will have a deep understanding of Android development and a passion for creating innovative and high-quality mobile applications. You will work closely with our product and design teams to deliver top-notch Android applications that provide an exceptional user experience.",
                    "https://www.urwayitttech.com",
                    "rhishabhgupta123456@gmail.com",
                    "+91 9517401302",
                    "Noida Sec 60 Uttar Pradesh  , India"
                )
            )
        }

        return appliedJobList
    }


}