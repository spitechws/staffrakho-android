package com.staffrakho.adapter

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.staffrakho.R
import com.staffrakho.dataModel.PopularCategoryList
import com.staffrakho.dataModel.PostJobDataModel
import com.staffrakho.dataModel.UserProfileDataModel
import com.staffrakho.databinding.ItemCategoriesBinding
import com.staffrakho.databinding.ItemPostJobBinding
import com.staffrakho.databinding.ItemUserProfileBinding
import com.staffrakho.utility.AppConstant
import kotlin.random.Random


class UserProfileAdapter(
    private var dataList: ArrayList<UserProfileDataModel>,
    var requireContext: Activity
) : RecyclerView.Adapter<UserProfileAdapter.Holder>() {

    class Holder(val binding: ItemUserProfileBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(dataItem: UserProfileDataModel, requireContext: Activity) {

            binding.tvUserName.text = dataItem.userName

            if (dataItem.userImage == null || dataItem.userImage == "")  {
                binding.tvLogo.visibility = View.GONE
                binding.tvDefalutImage.visibility = View.VISIBLE

                if (dataItem.userName != null){
                    if (dataItem.userName.split(" ").filter { it.isNotEmpty() }.joinToString("") { it[0].uppercase() }.length >=2){
                        binding.tvDefalutImage.text = dataItem.userName.split(" ").filter { it.isNotEmpty() }.joinToString("") { it[0].uppercase() }.substring(0, 2)
                    }else{
                        binding.tvDefalutImage.text = dataItem.userName.split(" ").filter { it.isNotEmpty() }.joinToString("") { it[0].uppercase() }
                    }
                }else{
                    binding.tvDefalutImage.text = ""
                }

                when (Random.nextInt(1, 11)) {
                    1 -> {
                        binding.tvDefalutImage.setBackgroundColor(
                            requireContext.resources.getColor(
                                R.color.bgColor1
                            )
                        )
                        binding.tvDefalutImage.setTextColor(requireContext.resources.getColor(R.color.textColor1))
                    }

                    2 -> {
                        binding.tvDefalutImage.setBackgroundColor(
                            requireContext.resources.getColor(
                                R.color.bgColor2
                            )
                        )
                        binding.tvDefalutImage.setTextColor(requireContext.resources.getColor(R.color.textColor2))
                    }

                    3 -> {
                        binding.tvDefalutImage.setBackgroundColor(
                            requireContext.resources.getColor(
                                R.color.bgColor3
                            )
                        )
                        binding.tvDefalutImage.setTextColor(requireContext.resources.getColor(R.color.textColor3))
                    }

                    4 -> {
                        binding.tvDefalutImage.setBackgroundColor(
                            requireContext.resources.getColor(
                                R.color.bgColor4
                            )
                        )
                        binding.tvDefalutImage.setTextColor(requireContext.resources.getColor(R.color.textColor4))
                    }

                    5 -> {
                        binding.tvDefalutImage.setBackgroundColor(
                            requireContext.resources.getColor(
                                R.color.bgColor5
                            )
                        )
                        binding.tvDefalutImage.setTextColor(requireContext.resources.getColor(R.color.textColor5))
                    }

                    6 -> {
                        binding.tvDefalutImage.setBackgroundColor(
                            requireContext.resources.getColor(
                                R.color.bgColor6
                            )
                        )
                        binding.tvDefalutImage.setTextColor(requireContext.resources.getColor(R.color.textColor6))
                    }

                    7 -> {
                        binding.tvDefalutImage.setBackgroundColor(
                            requireContext.resources.getColor(
                                R.color.bgColor7
                            )
                        )
                        binding.tvDefalutImage.setTextColor(requireContext.resources.getColor(R.color.textColor7))
                    }

                    else -> {
                        binding.tvDefalutImage.setBackgroundColor(
                            requireContext.resources.getColor(
                                R.color.bgColor8
                            )
                        )
                        binding.tvDefalutImage.setTextColor(requireContext.resources.getColor(R.color.textColor8))
                    }
                }

            } else {
                binding.tvLogo.visibility = View.VISIBLE
                binding.tvDefalutImage.visibility = View.GONE

                Glide.with(requireContext).load(AppConstant.MEDIA_BASE_URL + dataItem.userImage)
                    .into(binding.tvLogo)
            }

        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding =
            ItemUserProfileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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