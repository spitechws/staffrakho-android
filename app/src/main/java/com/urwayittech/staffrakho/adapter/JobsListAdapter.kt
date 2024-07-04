package com.urwayittech.staffrakho.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.urwayittech.staffrakho.R
import com.urwayittech.staffrakho.dataModel.AppliedJobDataModel
import com.urwayittech.staffrakho.databinding.AppliedJobItemBinding
import com.urwayittech.staffrakho.utility.AppConstant

class JobsListAdapter(
    private var attorneyList: ArrayList<AppliedJobDataModel>,
    var requireContext: Context,
    private val sourceFragment : String
) : RecyclerView.Adapter<JobsListAdapter.Holder>() {




    class Holder(val binding: AppliedJobItemBinding) : RecyclerView.ViewHolder(binding.root) {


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

            if (dataItem.jobStatus == 0){
                binding.jobStatus.setBackgroundResource(R.drawable.btdark_blue_bg)
                binding.jobStatus.setTextColor(requireContext.resources.getColor(R.color.white))
                binding.jobStatus.text = "Apply"

                binding.jobStatus.setOnClickListener {
                    Toast.makeText(requireContext, "Apply SuccessFully", Toast.LENGTH_SHORT).show()
                }
            }
            
            if (dataItem.jobStatus == 1){
                binding.jobStatus.setBackgroundResource(R.color.white)
                binding.jobStatus.setTextColor(requireContext.resources.getColor(R.color.blueTextColor))
                binding.jobStatus.text = "Applied"
            }
            
            if (dataItem.jobStatus == 2){
                binding.jobStatus.setBackgroundResource(R.color.white)
                binding.jobStatus.setTextColor(requireContext.resources.getColor(R.color.blueTextColor))
                binding.jobStatus.text = "In Review"
            }
           
            
            Glide.with(requireContext)
                .load(dataItem.jobImage)
                .placeholder(R.drawable.demo_user)
                .into(binding.ImageAttorney)

        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = AppliedJobItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)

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


    @SuppressLint("NotifyDataSetChanged")
    fun updateData(filterList: ArrayList<AppliedJobDataModel>) {
        attorneyList = filterList
        notifyDataSetChanged()
    }

}