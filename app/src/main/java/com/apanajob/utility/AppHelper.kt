package com.apanajob.utility

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.core.content.ContentProviderCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import com.apanajob.data.models.BaseResponse
import com.apanajob.databinding.ComponentTextviewWithHintBinding
import com.apanajob.view.activity.IdentityActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import androidx.core.content.edit

object AppHelper {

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

    fun <T> setupSpinnerWithData(
        context: Context,
        spinner: Spinner,
        dataList: List<T>,
        defaultTitle: String = "Select",
        getDisplayText: (T) -> String,
        getId: (T) -> Any?,
        selectedValue: String? = null,
        onItemSelected: (selectedId: Any?) -> Unit
    ) {
        val displayList = mutableListOf(defaultTitle)
        displayList.addAll(dataList.map { getDisplayText(it) })

        val adapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_item,
            displayList
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedId = if (position > 0) getId(dataList[position - 1]) else null
                onItemSelected(selectedId)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // Set default if available
        selectedValue?.let {
            val defaultIndex = displayList.indexOf(it)
            if (defaultIndex != -1) {
                spinner.setSelection(defaultIndex)
                val selectedId = if (defaultIndex > 0) getId(dataList[defaultIndex - 1]) else null
                onItemSelected(selectedId)
            }
        }
    }

    fun checkResponse(
        context: Context,
        jsonObject: BaseResponse<JsonObject>,
        onError: ((String) -> Unit)? = null,
        onInvalid: (() -> Unit)? = null
    ): JsonObject? {
        if (!jsonObject.isIsError) {
            jsonObject.response?.let {
                return try {
                    val status = it["success"].asBoolean
                    if (status) {
                        it
                    } else {
                        val message = it["message"]?.asString ?: "Unknown error"
                        onError?.invoke(message)
                        null
                    }
                } catch (e: Exception) {
                    onError?.invoke("Exception: ${e.localizedMessage}")
                    null
                }
            }
        } else {
            Toast.makeText(context, jsonObject.message, Toast.LENGTH_SHORT).show()

            // Clear shared preferences
            val sharedPreferences: SharedPreferences =
                context.getSharedPreferences("staffAppTempStorage", Context.MODE_PRIVATE)
            sharedPreferences.edit() { clear() }

            // Redirect to login/activity
            val intent = Intent(context, IdentityActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            context.startActivity(intent)

            // Optional callback (e.g., to finish an activity)
            onInvalid?.invoke()
        }

        return null
    }



}
