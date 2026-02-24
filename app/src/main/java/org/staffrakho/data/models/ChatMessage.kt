package org.staffrakho.data.models

data class ChatMessage(
    val data: ArrayList<ChatList>,
)

data class ChatList(
    val id: Int,
    val channel_id: Int,
    val message: String?,
    val attachment: String?,
    val read_status: Int,
    val from_name: String,
    val to_name: String,
    val from_id: String,
    val to_id: String,
)

