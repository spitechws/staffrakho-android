package com.staffrakho.adapter

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.staffrakho.R
import com.staffrakho.dataModel.PopularCategoryList
import com.staffrakho.dataModel.PostJobDataModel
import com.staffrakho.databinding.ItemCategoriesBinding
import com.staffrakho.databinding.ItemPostJobBinding
import com.staffrakho.utility.AppConstant


class PostJobAdapter(
    private var dataList: ArrayList<PostJobDataModel>,
    var requireContext: Activity
) : RecyclerView.Adapter<PostJobAdapter.Holder>() {

    class Holder(val binding: ItemPostJobBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(dataItem: PostJobDataModel, requireContext: Activity) {

            binding.jobTitle.text = dataItem.title
            binding.jobType.text = dataItem.jobType
            binding.jobPosted.text = dataItem.postTime
            binding.jobStatus.text = dataItem.jobStatus

        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding =
            ItemPostJobBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val dataItem = dataList[position]


        holder.bind(dataItem, requireContext)
    }
}