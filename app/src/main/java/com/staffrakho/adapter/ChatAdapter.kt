package com.staffrakho.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.staffrakho.R
import com.staffrakho.dataModel.ChatMessage
import com.staffrakho.dataModel.MessageType


class ChatAdapter(private val chatMessages: List<ChatMessage>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // Different View Types
    companion object {
        const val VIEW_TYPE_TEXT_SENT = 1
        const val VIEW_TYPE_TEXT_RECEIVED = 2
        const val VIEW_TYPE_IMAGE_SENT = 3
        const val VIEW_TYPE_IMAGE_RECEIVED = 4
        const val VIEW_TYPE_PDF_SENT = 5
        const val VIEW_TYPE_PDF_RECEIVED = 6
    }

    override fun getItemViewType(position: Int): Int {
        val message = chatMessages[position]
        return when {
            message.type == MessageType.TEXT && message.isSent -> VIEW_TYPE_TEXT_SENT
            message.type == MessageType.TEXT && !message.isSent -> VIEW_TYPE_TEXT_RECEIVED
            message.type == MessageType.IMAGE && message.isSent -> VIEW_TYPE_IMAGE_SENT
            message.type == MessageType.IMAGE && !message.isSent -> VIEW_TYPE_IMAGE_RECEIVED
            message.type == MessageType.PDF && message.isSent -> VIEW_TYPE_PDF_SENT
            else -> VIEW_TYPE_PDF_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_TEXT_SENT -> TextViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.item_text_sent, parent, false)
            )

            VIEW_TYPE_TEXT_RECEIVED -> TextViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_text_received, parent, false)
            )

            VIEW_TYPE_IMAGE_SENT -> ImageViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.item_image_sent, parent, false)
            )

            VIEW_TYPE_IMAGE_RECEIVED -> ImageViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_image_received, parent, false)
            )

            VIEW_TYPE_PDF_SENT -> PdfViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.item_pdf_sent, parent, false)
            )

            else -> PdfViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_pdf_received, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = chatMessages[position]
        when (holder) {
            is TextViewHolder -> holder.bind(message)
            is ImageViewHolder -> holder.bind(message)
            is PdfViewHolder -> holder.bind(message)
        }
    }

    override fun getItemCount(): Int = chatMessages.size

    // ViewHolder for Text Messages
    inner class TextViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView: TextView = itemView.findViewById(R.id.text_message)
        fun bind(message: ChatMessage) {
            textView.text = message.content
        }
    }

    // ViewHolder for Image Messages
    inner class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.image_message)
        fun bind(message: ChatMessage) {
            Glide.with(itemView.context).load(message.content).into(imageView)
        }
    }

    // ViewHolder for PDF Messages
    inner class PdfViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val pdfView: TextView = itemView.findViewById(R.id.pdf_message)
        fun bind(message: ChatMessage) {
            // Handle PDF binding, like opening the PDF viewer
            pdfView.text = "PDF: ${message.content}"
        }
    }
}
