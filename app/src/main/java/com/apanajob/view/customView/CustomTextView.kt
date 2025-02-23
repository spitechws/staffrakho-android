package com.apanajob.view.customView

import android.content.Context
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.apanajob.R

class CustomTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    init {
        val attributes = context.theme.obtainStyledAttributes(attrs, R.styleable.MandatoryTextView, 0, 0)
        val isMandatory = attributes.getBoolean(R.styleable.MandatoryTextView_isMandatory, false)
        attributes.recycle()

        if (isMandatory) {
            addRedAsterisk()
        }
    }

    private fun addRedAsterisk() {
        val textWithAsterisk = "$text *"
        val spannable = SpannableString(textWithAsterisk)
        spannable.setSpan(ForegroundColorSpan(Color.RED), textWithAsterisk.length - 1, textWithAsterisk.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        text = spannable
    }
}