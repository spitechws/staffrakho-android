package com.apanajob.view.adapter

import android.annotation.SuppressLint
import android.app.Activity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.apanajob.R
import com.apanajob.data.models.ChatList
import com.apanajob.utility.AppConstant
import com.apanajob.utility.FileDownloader
import com.apanajob.utility.SessionManager
import java.net.URL


class ChatAdapter(
    private val chatMessages: ArrayList<ChatList>,
    private var senderName: String,
    private var requireContect: Activity,
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    interface OnRequestAction {
        fun deleteMessage(item: ChatList)
    }

    private var listener: OnRequestAction? = null
    private val sessionManager: SessionManager = SessionManager(requireContect)

    fun setOnRequestAction(listener: OnRequestAction) {
        this.listener = listener
    }

    // Different View Types
    companion object {
        const val VIEW_TYPE_TEXT_LEFT = 1      // Messages received from others (LEFT side)
        const val VIEW_TYPE_TEXT_RIGHT = 2     // Messages sent by current user (RIGHT side)
        const val VIEW_TYPE_PDF_LEFT = 3       // PDFs received from others (LEFT side)
        const val VIEW_TYPE_PDF_RIGHT = 4      // PDFs sent by current user (RIGHT side)
        const val VIEW_TYPE_IMAGE_LEFT = 5     // Images received from others (LEFT side)
        const val VIEW_TYPE_IMAGE_RIGHT = 6    // Images sent by current user (RIGHT side)
    }


    /**
     * Determines which side each message appears on:
     * - LEFT side: Messages received from others (not from current user)
     * - RIGHT side: Messages sent by current user
     */
    override fun getItemViewType(position: Int): Int {
        val message = chatMessages[position]
        
        return if (message.from_id == sessionManager.getUserId()) {
            // Message is FROM current user → RIGHT side (sent messages)
            if (message.attachment != null) {
                val ext = getFileExtensionFromUrl(AppConstant.MEDIA_BASE_URL + message.attachment)
                if (ext == "jpg" || ext == "jpeg" || ext == "png") {
                    VIEW_TYPE_IMAGE_RIGHT
                } else {
                    VIEW_TYPE_PDF_RIGHT
                }
            } else {
                VIEW_TYPE_TEXT_RIGHT
            }
        } else {
            // Message is FROM someone else → LEFT side (received messages)
            if (message.attachment != null) {
                val ext = getFileExtensionFromUrl(AppConstant.MEDIA_BASE_URL + message.attachment)
                if (ext == "jpg" || ext == "jpeg" || ext == "png") {
                    VIEW_TYPE_IMAGE_LEFT
                } else {
                    VIEW_TYPE_PDF_LEFT
                }
            } else {
                VIEW_TYPE_TEXT_LEFT
            }
        }
    }

    private fun getFileExtensionFromUrl(url: String): String? {
        return try {
            val fileName = URL(url).path.substringAfterLast('/')
            fileName.substringAfterLast('.', "")
        } catch (e: Exception) {
            null
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_TEXT_LEFT -> TextViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.item_text_received, parent, false)
            )

            VIEW_TYPE_TEXT_RIGHT -> TextViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_text_sent, parent, false)
            )

            VIEW_TYPE_PDF_LEFT -> PdfViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.item_pdf_received, parent, false)
            )

            VIEW_TYPE_PDF_RIGHT -> PdfViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.item_pdf_sent, parent, false)
            )

            VIEW_TYPE_IMAGE_LEFT -> ImageViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.item_image_received, parent, false)
            )

            VIEW_TYPE_IMAGE_RIGHT -> ImageViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_image_sent, parent, false)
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
        fun bind(message: ChatList) {

            itemView.setOnLongClickListener {
                val popupMenu = PopupMenu(itemView.context, itemView)
                popupMenu.menuInflater.inflate(R.menu.message_menu, popupMenu.menu)

                popupMenu.setOnMenuItemClickListener { menuItem -> // Toast message on menu item clicked
                    when (menuItem.itemId) {

                        R.id.btDeleteMessage -> {
                            listener?.deleteMessage(message)
                        }

                    }
                    true
                }


                // Showing the popup menu
                popupMenu.show()

                true
            }

            textView.text = message.message
        }
    }

    // ViewHolder for PDF Messages
    inner class PdfViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val pdfBox: ConstraintLayout = itemView.findViewById(R.id.pdfBox)
        private val pdfView: TextView = itemView.findViewById(R.id.pdf_message)
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)

        @SuppressLint("SetTextI18n", "ClickableViewAccessibility")
        fun bind(message: ChatList) {

            pdfBox.setOnClickListener() {
                FileDownloader.downloadFile(
                    AppConstant.MEDIA_BASE_URL + message.attachment, itemView.context
                )
            }


            itemView.setOnLongClickListener {
                val popupMenu = PopupMenu(itemView.context, itemView)
                popupMenu.menuInflater.inflate(R.menu.message_menu, popupMenu.menu)

                popupMenu.setOnMenuItemClickListener { menuItem -> // Toast message on menu item clicked
                    when (menuItem.itemId) {

                        R.id.btDeleteMessage -> {
                            listener?.deleteMessage(message)
                        }

                    }
                    true
                }


                // Showing the popup menu
                popupMenu.show()

                true
            }

            pdfView.text = "${message.attachment}"
            tvMessage.text = "${message.message}"
        }
    }

    inner class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageBox: ConstraintLayout = itemView.findViewById(R.id.imageBox)
        private val tvImageShow: ImageView = itemView.findViewById(R.id.tvImageShow)
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)

        @SuppressLint("SetTextI18n")
        fun bind(message: ChatList) {
            imageBox.setOnClickListener() {
                FileDownloader.downloadFile(
                    AppConstant.MEDIA_BASE_URL + message.attachment, itemView.context
                )
            }

            itemView.setOnLongClickListener {
                val popupMenu = PopupMenu(itemView.context, itemView)
                popupMenu.menuInflater.inflate(R.menu.message_menu, popupMenu.menu)

                popupMenu.setOnMenuItemClickListener { menuItem -> // Toast message on menu item clicked
                    when (menuItem.itemId) {

                        R.id.btDeleteMessage -> {
                            listener?.deleteMessage(message)
                        }

                    }
                    true
                }


                // Showing the popup menu
                popupMenu.show()

                true
            }



            // Use context from itemView instead of Activity to avoid deprecation
            Glide.with(itemView.context)
                .load(AppConstant.MEDIA_BASE_URL + message.attachment)
                .into(tvImageShow)

            tvMessage.text = "${message.message}"
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addMessage(newMessage: ChatList) {
        chatMessages.add(newMessage)

        notifyDataSetChanged()
    }
}
