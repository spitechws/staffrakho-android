package com.apanajob.utility

import android.content.Context
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import com.apanajob.R
import com.apanajob.databinding.ComponentTextviewWithHintBinding
import com.apanajob.view.customView.CustomTextView

class AppHelper {

    companion object {
        fun setTextViewHint(
            context: Context,
            binding: ComponentTextviewWithHintBinding,
            labelText: String,
            isRequired: Boolean = false,
            helpMessage: String? = null
        ) {
            binding.componentText1.text = labelText
            binding.componentText1.required = isRequired

            helpMessage?.let {
                binding.iconHelp.visibility = View.VISIBLE
                binding.iconHelp.setOnClickListener {
                    Toast.makeText(context, helpMessage, Toast.LENGTH_LONG).show()
                }
            } ?: run {
                binding.iconHelp.visibility = View.GONE
            }
        }
    }
}