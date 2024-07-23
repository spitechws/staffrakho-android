package com.staffrakho.adapter

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.staffrakho.R
import com.staffrakho.dataModel.FamilyDataModel
import com.staffrakho.dataModel.MyJobs
import com.staffrakho.dataModel.PopularCategoryList
import com.staffrakho.dataModel.PostJobDataModel
import com.staffrakho.databinding.ItemCategoriesBinding
import com.staffrakho.databinding.ItemPostJobBinding
import com.staffrakho.utility.AppConstant


class PostJobAdapter(
    private var dataList: ArrayList<MyJobs>,
    var requireContext: Activity
) : RecyclerView.Adapter<PostJobAdapter.Holder>() {

    class Holder(val binding: ItemPostJobBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(dataItem: MyJobs, requireContext: Activity) {

            binding.jobTitle.text = dataItem.title
            binding.jobType.text = dataItem.type
            binding.jobPosted.text = "Demo Posted Date"

            if (dataItem.status == "0"){
                binding.jobStatus.text = "Inactive"
            }else{
                binding.jobStatus.text = "Active"
            }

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

        holder.binding.btMenu.setOnClickListener{
            openMenu(holder.binding.btMenu , dataItem)
        }
        holder.bind(dataItem, requireContext)
    }

    private fun openMenu(item: ImageView, dataItem: MyJobs) {
        val popupMenu = PopupMenu(requireContext, item)


        popupMenu.menuInflater.inflate(R.menu.profile_menu, popupMenu.menu)

        popupMenu.setOnMenuItemClickListener { menuItem -> // Toast message on menu item clicked

            when(menuItem.itemId){
                R.id.btView ->{
                    Toast.makeText(requireContext, "View", Toast.LENGTH_SHORT).show()
                }
                R.id.btEdit ->{
                    Toast.makeText(requireContext, "Edit", Toast.LENGTH_SHORT).show()
                }

                R.id.btDelete ->{
                    Toast.makeText(requireContext, "Delete", Toast.LENGTH_SHORT).show()
                }
            }

            Toast.makeText(
                requireContext,
                "You Clicked " + menuItem.title,
                Toast.LENGTH_SHORT
            ).show()
            true
        }


        // Showing the popup menu
        popupMenu.show()
    }

}