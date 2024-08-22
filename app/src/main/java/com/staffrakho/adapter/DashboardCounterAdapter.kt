package com.staffrakho.adapter

import android.app.Activity
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
<<<<<<< Updated upstream
import com.bumptech.glide.Glide
=======
>>>>>>> Stashed changes
import com.staffrakho.R
import com.staffrakho.dataModel.Counters
import com.staffrakho.dataModel.NotificationData
import com.staffrakho.databinding.ItemDashboardCounterBinding
import com.staffrakho.databinding.ItemNotificationBinding
import com.staffrakho.utility.AppConstant
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit


class DashboardCounterAdapter(
    private var notificationList: ArrayList<Counters>,
    var requireContext: Activity
) : RecyclerView.Adapter<DashboardCounterAdapter.Holder>() {

    class Holder(val binding: ItemDashboardCounterBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(dataItem: Counters, requireContext: Activity) {

            binding.tvCount.text = dataItem.count
            binding.tvLable.text = dataItem.label
        }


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
            ItemDashboardCounterBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return Holder(binding)
    }

    override fun getItemCount(): Int {
        return notificationList.size
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val dataItem = notificationList[position]
<<<<<<< Updated upstream
        holder.bind(dataItem, requireContext)
=======
        holder.bind(dataItem)

        holder.itemView.setOnClickListener(){
            if (notificationList[position].label == "Applied Jobs"){
                Navigation.findNavController(holder.itemView).navigate(R.id.openAppliedJobScreen)
            }
        }

>>>>>>> Stashed changes
    }
}