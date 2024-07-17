package com.staffrakho.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.staffrakho.dataModel.FamilyDataModel
import com.staffrakho.dataModel.WorkExperienceDataModel
import com.staffrakho.databinding.ItemFamillyBackgroundBinding
import com.staffrakho.databinding.ItemWorkExprienceBinding

class WorkExprienceAdapter(
    private var dataList: ArrayList<WorkExperienceDataModel>,
    var requireContext: Context,
) : RecyclerView.Adapter<WorkExprienceAdapter.Holder>() {


    interface OnRequestAction {
        fun editItem(item: WorkExperienceDataModel)
        fun deleteItem(item: WorkExperienceDataModel)
    }

    private var listener: OnRequestAction? = null

    fun setOnRequestAction(listener: OnRequestAction) {
        this.listener = listener
    }

    class Holder(val binding: ItemWorkExprienceBinding) : RecyclerView.ViewHolder(binding.root) {


        @SuppressLint("SetTextI18n")
        fun bind(dataItem: WorkExperienceDataModel,requireContext: Context) {

            binding.tvCategoryName.text = dataItem.category
            binding.tvSubCategoryName.text = dataItem.sub_category
            binding.tvDuration.text = dataItem.from_date + " - " + dataItem.to_date
            binding.tvRole.text = dataItem.role
            binding.tvReason.text = dataItem.reason_for_change
            binding.tvShopName.text = dataItem.shop_name



        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemWorkExprienceBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return Holder(binding)

    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val dataItem = dataList[position]

        holder.binding.btEdit.setOnClickListener(){
            listener?.editItem(dataItem)
        }

        holder.binding.btDelete.setOnClickListener(){
            listener?.deleteItem(dataItem)
        }

        holder.bind(dataItem,requireContext)
    }


}