package com.apanajob.view.customView

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.ImageSpan
import android.util.AttributeSet
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import com.apanajob.R

class CustomTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    var required: Boolean = false
    init {
        context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.RequiredTextView,
            0, 0
        ).apply {
            try {
                required = getBoolean(R.styleable.RequiredTextView_required, false)
            } finally {
                recycle()
            }
        }

        updateRequiredState()
    }

    @SuppressLint("SetTextI18n")
    private fun updateRequiredState() {
        val baseText = text.toString().replace(" *", "").trim() // clean previous

        if (required) {
            val fullText = "$baseText * " // space before icon
            val spannable = SpannableString("$fullText ")

            // 1. Make * red
            spannable.setSpan(
                ForegroundColorSpan(Color.RED),
                fullText.length - 2, // index of '*'
                fullText.length - 1,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )



            text = spannable
        } else {
            text = baseText
        }
    }


}
