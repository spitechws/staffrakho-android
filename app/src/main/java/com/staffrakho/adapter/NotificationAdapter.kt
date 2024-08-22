package com.staffrakho.adapter

import android.app.Activity
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.staffrakho.R
import com.staffrakho.dataModel.NotificationData
import com.staffrakho.databinding.NotificationItemBinding
import com.staffrakho.utility.AppConstant
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit


class NotificationAdapter(
    private var notificationList: ArrayList<NotificationData>,
    var requireContext: Activity,
) : RecyclerView.Adapter<NotificationAdapter.Holder>() {

    class Holder(val binding: NotificationItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(dataItem: NotificationData, requireContext: Activity) {
            Glide.with(requireContext)
                .load(AppConstant.MEDIA_BASE_URL + dataItem.profile_picture)
                .placeholder(R.drawable.demo_user)
                .into(binding.tvProfilePicture)
            binding.tvMessage.text = dataItem.message
            binding.tvTime.text = calculateTimeDifference(dataItem.created_at)
        }
        // This Function is used for calculate time difference
        private fun calculateTimeDifference(timeString: String): String {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val instant = Instant.parse(timeString)
                val givenTime = instant.atZone(ZoneId.systemDefault())
                val currentTime = ZonedDateTime.now()
                val minutesDifference = ChronoUnit.MINUTES.between(givenTime, currentTime)
                return when {
                    minutesDifference >= 1440 -> {
                        val daysDifference = minutesDifference / 1440
                        "$daysDifference days ago ${formatTimeWithAmPm(givenTime)}"
                    }

                    minutesDifference >= 60 -> {
                        // Calculate the difference in hours
                        val hoursDifference = minutesDifference / 60
                        "$hoursDifference hours ago"
                    }

                    else -> "$minutesDifference min ago"
                }
            } else {
                return ""
            }


        }

        // This Function is used for check AM and PM in time
        private fun formatTimeWithAmPm(zonedDateTime: ZonedDateTime): String? {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val outputFormatter = DateTimeFormatter.ofPattern("hh:mm a")
                return zonedDateTime.format(outputFormatter)
            } else {
                return null
            }

        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding =
            NotificationItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun getItemCount(): Int {
        return notificationList.size
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val dataItem = notificationList[position]
        holder.bind(dataItem, requireContext)
    }

}