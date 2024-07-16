package com.staffrakho.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.staffrakho.dataModel.FamilyDataModel
import com.staffrakho.databinding.ItemFamillyBackgroundBinding

class FamilyRelationAdapter(
    private var dataList: ArrayList<FamilyDataModel>,
    var requireContext: Context,
) : RecyclerView.Adapter<FamilyRelationAdapter.Holder>() {




    class Holder(val binding: ItemFamillyBackgroundBinding) : RecyclerView.ViewHolder(binding.root) {


        @SuppressLint("SetTextI18n")
        fun bind(dataItem: FamilyDataModel,requireContext: Context) {

            binding.tvName.text = dataItem.name
            binding.tvRelation.text = dataItem.relation_name
            binding.tvLivingWithYou.text = dataItem.living_with_you

            binding.btEdit.setOnClickListener(){
                Toast.makeText(requireContext, "Edit", Toast.LENGTH_SHORT).show()
            }

        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemFamillyBackgroundBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return Holder(binding)

    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val dataItem = dataList[position]
        holder.bind(dataItem,requireContext)
    }


}