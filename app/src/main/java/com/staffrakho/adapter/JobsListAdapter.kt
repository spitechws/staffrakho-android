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
import com.staffrakho.databinding.ItemAppliedJobBinding
import com.staffrakho.utility.AppConstant

class JobsListAdapter(
    private var attorneyList: ArrayList<AppliedJobDataModel>,
    var requireContext: Context,
    private val sourceFragment : String
) : RecyclerView.Adapter<JobsListAdapter.Holder>() {




    class Holder(val binding: ItemAppliedJobBinding) : RecyclerView.ViewHolder(binding.root) {


        @SuppressLint("SetTextI18n")
        fun bind(dataItem: AppliedJobDataModel, requireContext: Context ,sourceFragment :String) {

            binding.btOpenProfile.setOnClickListener {
                val bundle = Bundle()
                bundle.putString(AppConstant.JOB_DETAIL, Gson().toJson(dataItem))
                bundle.putString(AppConstant.SOURCE_FRAGMENT,sourceFragment)
                Navigation.findNavController(binding.root).navigate(R.id.openJobDetailsScreen, bundle)

            }

            binding.tvJobTitle.text = dataItem.jobTitle
            binding.tvCompanyName.text = dataItem.companyName
            binding.tvLoaction.text = dataItem.location
            binding.tvSalary.text = dataItem.minSalary + " - " + dataItem.maxSalary
            binding.jobType.text = "Full Time"


            Glide.with(requireContext)
                .load(dataItem.jobImage)
                .placeholder(R.drawable.demo_user)
                .into(binding.ImageAttorney)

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