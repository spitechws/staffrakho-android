package com.staffrakho.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.staffrakho.R
import com.staffrakho.dataModel.ChatList


class ChatAdapter(private val chatMessages: ArrayList<ChatList>, private var senderName: String) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // Different View Types
    companion object {
        const val VIEW_TYPE_TEXT_SENT = 1
        const val VIEW_TYPE_TEXT_RECEIVED = 2
        const val VIEW_TYPE_PDF_SENT = 3
        const val VIEW_TYPE_PDF_RECEIVED = 4
    }

    override fun getItemViewType(position: Int): Int {
        val message = chatMessages[position]
        return if (message.from_name == senderName) {
            if (message.attachment != null) {
                VIEW_TYPE_PDF_RECEIVED
            } else {
                VIEW_TYPE_TEXT_RECEIVED
            }
        } else {
            if (message.attachment != null) {
                VIEW_TYPE_PDF_SENT
            } else {
                VIEW_TYPE_TEXT_SENT
            }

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
            is PdfViewHolder -> holder.bind(message)
        }
    }

    override fun getItemCount(): Int = chatMessages.size

    // ViewHolder for Text Messages
    inner class TextViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView: TextView = itemView.findViewById(R.id.text_message)
        fun bind(message: ChatList) {
            textView.text = message.message
        }
    }

    // ViewHolder for PDF Messages
    inner class PdfViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val pdfView: TextView = itemView.findViewById(R.id.pdf_message)
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
        @SuppressLint("SetTextI18n")
        fun bind(message: ChatList) {
            // Handle PDF binding, like opening the PDF viewer
            pdfView.text = "${message.attachment}"
            tvMessage.text = "${message.message}"
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addMessage(newMessage  : ChatList){
        chatMessages.add(newMessage)
        notifyDataSetChanged()
    }
}
