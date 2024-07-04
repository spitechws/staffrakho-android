package com.urwayittech.staffrakho.dataModel

data class NotificationModel (
    var message: String,
    var status: Boolean,
    var data: ArrayList<NotificationData>
)

data class NotificationData(
    val message : String,
    val profile_picture : String,
    val created_at : String,
)