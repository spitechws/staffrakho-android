package com.staffrakho.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.staffrakho.R
import com.staffrakho.dataModel.AppliedJobDataModel
import com.staffrakho.dataModel.JobList
import com.staffrakho.databinding.ItemAppliedJobBinding
import com.staffrakho.utility.AppConstant

class JobsListAdapter(
    private var attorneyList: ArrayList<JobList>,
    var requireContext: Context,
    private val sourceFragment : String
) : RecyclerView.Adapter<JobsListAdapter.Holder>() {




    class Holder(val binding: ItemAppliedJobBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(dataItem: JobList, requireContext: Context ,sourceFragment :String) {

            binding.btOpenProfile.setOnClickListener {
                val bundle = Bundle()
                bundle.putString(AppConstant.JOB_DETAIL, Gson().toJson(dataItem))
                bundle.putString(AppConstant.SOURCE_FRAGMENT,sourceFragment)
                Navigation.findNavController(binding.root).navigate(R.id.openJobDetailsScreen, bundle)
            }

            binding.tvJobTitle.text = dataItem.roles
            binding.tvCompanyName.text = dataItem.company_name
            binding.tvLoaction.text = dataItem.address
            binding.tvSalary.text = dataItem.salary
            binding.jobType.text = dataItem.type


            Glide.with(requireContext)
                .load(AppConstant.MEDIA_BASE_URL + dataItem.company_logo)
                .into(binding.tvLogo)

        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemAppliedJobBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return Holder(binding)

    }

    override fun getItemCount(): Int {
        return attorneyList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val dataItem = attorneyList[position]


        holder.bind(dataItem, requireContext , sourceFragment)
    }


}