package com.apanajob.view.adapter

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Switch
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.apanajob.R
import com.apanajob.data.models.MyJobs
import com.apanajob.databinding.ItemPostJobBinding
import com.apanajob.utility.AppHelper.updateSwitchStatus


class PostJobAdapter(
    private var dataList: ArrayList<MyJobs>,
    var requireContext: Activity,
) : RecyclerView.Adapter<PostJobAdapter.Holder>() {

    interface OnRequestAction {
        fun editItem(item: MyJobs)
        fun deleteItem(item: MyJobs)
        fun viewItem(item: MyJobs)
        fun changeJobState(item: MyJobs)
        fun viewApplicantsItem(item: MyJobs)
    }

    private var listener: OnRequestAction? = null

    fun setOnRequestAction(listener: OnRequestAction) {
        this.listener = listener
    }

    class Holder(val binding: ItemPostJobBinding) : RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(dataItem: MyJobs, requireContext: Activity) {
            binding.jobTitle.text = dataItem.title
            binding.jobPosted.text = dataItem.created_at
            binding.tvTotApplicants.text = dataItem.applicant_count +" "+ requireContext.getString(R.string.Applicants)
            updateSwitchStatus(binding.switchActive,requireContext,dataItem.status)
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

        holder.binding.btMenu.setOnClickListener {
            openMenu(holder.binding.btMenu, dataItem)
        }

        holder.binding.switchActive.isChecked = dataItem.status != "0"

        holder.binding.switchActive.setOnCheckedChangeListener { _, isChecked ->
            listener?.changeJobState(dataItem)
            if (isChecked) {
                updateSwitchStatus(holder.binding.switchActive,requireContext,"1")
            } else {
                updateSwitchStatus(holder.binding.switchActive,requireContext,"0")
            }
        }
        holder.bind(dataItem, requireContext)
    }

    // This Function is used for open Popup Menu
    private fun openMenu(item: ImageView, dataItem: MyJobs) {
        val popupMenu = PopupMenu(requireContext, item)
        popupMenu.menuInflater.inflate(R.menu.job_menu, popupMenu.menu)
        popupMenu.setOnMenuItemClickListener { menuItem -> // Toast message on menu item clicked
            when (menuItem.itemId) {

                R.id.btView -> {
                    listener?.viewItem(dataItem)
                }

              /*  R.id.btViewApplicants -> {
                    listener?.viewApplicantsItem(dataItem)
                }
*/
                R.id.btEdit -> {
                    listener?.editItem(dataItem)
                }

                R.id.btDelete -> {
                    listener?.deleteItem(dataItem)
                }

            }
            true
        }


        // Showing the popup menu
        popupMenu.show()
    }

}