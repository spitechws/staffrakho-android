package com.staffrakho.dataModel

data class ChatMessage(
    val type: MessageType,
    val content: String, // This can be text, image URL, or PDF file path
    val isSent: Boolean // True if the message is sent, false if received
)

enum class MessageType {
    TEXT, IMAGE, PDF
}
