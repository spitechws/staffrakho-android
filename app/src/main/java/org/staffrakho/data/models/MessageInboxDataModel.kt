package org.staffrakho.data.models

data class MessageInboxDataModel(
    var message: String,
    var status: Boolean,
    var data: ArrayList<MessageInboxList>,
)

data class MessageInboxList(
    val id: String,
    val name: String,
    val role: String? = null,
    val photo: String? = null,
    val chat_with: String? = null,
    val last_message: String? = null,
)