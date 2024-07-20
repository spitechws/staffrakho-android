package com.staffrakho.fragment.businessScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.staffrakho.activity.EmployerActivity
import com.staffrakho.adapter.PostJobAdapter
import com.staffrakho.dataModel.PostJobDataModel
import com.staffrakho.databinding.FragmentPostJobBinding
import com.staffrakho.utility.BaseFragment


class PostJobFragment : BaseFragment() {

    lateinit var binding: FragmentPostJobBinding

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


        binding.postJobRecyclerView.adapter = PostJobAdapter(getPostJobs(), requireActivity())
        binding.postJobRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun getPostJobs(): ArrayList<PostJobDataModel> {
        val postJobList = ArrayList<PostJobDataModel>()

        for (i in 0..5) {
            postJobList.add(
                PostJobDataModel(
                    "Android developer",
                    "IT Department",
                    "8 Sec Ago",
                    "Active"
                )
            )

        }

        return postJobList
    }


    override fun onResume() {
        super.onResume()
        val activity = requireActivity() as EmployerActivity
        activity.openMyJobScreen()
    }
}