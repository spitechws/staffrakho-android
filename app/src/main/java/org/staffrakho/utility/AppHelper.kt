package org.staffrakho.utility

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import org.staffrakho.data.models.BaseResponse
import org.staffrakho.databinding.ComponentTextviewWithHintBinding
import org.staffrakho.view.activity.IdentityActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import androidx.core.content.edit
import org.staffrakho.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import org.staffrakho.data.models.HasNameAndId
import java.net.URLEncoder
import kotlin.reflect.KMutableProperty0

object AppHelper {

    fun updateSwitchStatus(switch: Switch, context: Context, status: String) {
        if (status == "0") {
            switch.text = context.getString(R.string.inactive)
            switch.setTextColor(ContextCompat.getColor(context, R.color.redTextColor))

            switch.thumbTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.redTextColor))
            switch.trackTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.redTextColor))
            switch.buttonTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.redTextColor))

            switch.isChecked = false
        } else {
            switch.text = context.getString(R.string.active)
            switch.setTextColor(ContextCompat.getColor(context, R.color.greenTextColor))

            switch.thumbTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.greenTextColor))
            switch.trackTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.greenTextColor))
            switch.buttonTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.greenTextColor))

            switch.isChecked = true
        }
    }

    fun openCall(context: Context, phoneNumber: String){
        if (phoneNumber.isNotEmpty()) {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:$phoneNumber")
            context.startActivity(intent)
        }
    }

    fun openEmail(context: Context, email: String) {
        try {
            val emailIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                putExtra(Intent.EXTRA_SUBJECT, "")
                setPackage("com.google.android.gm")
            }
            context.startActivity(emailIntent)
        } catch (e: ActivityNotFoundException) {
            // Handle if Gmail is not installed
            Toast.makeText(context, "Gmail app is not installed", Toast.LENGTH_SHORT).show()
        }
    }

    fun isAnyWhatsAppInstalled(context: Context): Boolean {
        val packageManager = context.packageManager
        val whatsappPackages = listOf("com.whatsapp", "com.whatsapp.w4b")

        for (packageName in whatsappPackages) {
            try {
                packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
                return true
            } catch (e: PackageManager.NameNotFoundException) {
                // Continue checking next
            }
        }
        return false // None installed
    }

    fun openWhatsApp(context: Context, phoneNumber: String, message: String = "") {
        if (isAnyWhatsAppInstalled(context)) {
            val formattedNumber = phoneNumber.replace("+", "").replace(" ", "").trim()
            val url = "https://api.whatsapp.com/send?phone=$formattedNumber&text=${URLEncoder.encode(message, "UTF-8")}"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = url.toUri()
                setPackage("com.whatsapp") // force WhatsApp
            }

            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            } else {
                // Try WhatsApp Business
                intent.setPackage("com.whatsapp.w4b")
                context.startActivity(intent)
            }
        } else {
            Toast.makeText(context, "WhatsApp is not installed.", Toast.LENGTH_SHORT).show()
        }

    }





    // Helper function to set up a spinner
    fun <T> setupSpinner(
        context: Context,
        spinner: Spinner,
        dataList: List<T>,
        defaultItemLabel: String, // like "Select Education"
        preSelectedLabel: String, // like "Bachelor's Degree"
        selectedIdRef: KMutableProperty0<String?>
    ) where T : HasNameAndId {
        val items = mutableListOf(defaultItemLabel).apply { addAll(dataList.map { it.name }) }

        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Find index of preselected label
        val preselectedIndex = items.indexOf(preSelectedLabel).takeIf { it >= 0 } ?: 0
        spinner.setSelection(preselectedIndex)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedIdRef.set(if (position > 0) dataList[position - 1].id else null)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }


    // This Function is used for show error alert box
    fun alertErrorDialog(context: Context, e: Exception) {
        val stackTrace = e.stackTrace.firstOrNull()
        val errorInfo = if (stackTrace != null) {
            "Exception: ${e.javaClass.name}\nMessage: ${e.message}\nAt: ${stackTrace.fileName}:${stackTrace.lineNumber}"
        } else {
            e.toString()
        }

        showErrorDialog(context, errorInfo)
    }

    fun alertErrorDialog(context: Context, errorMessage: String) {
        showErrorDialog(context, errorMessage)
    }

    private fun showErrorDialog(context: Context, message: String) {
        val alertErrorDialog = Dialog(context)
        alertErrorDialog.setCancelable(false)
        alertErrorDialog.setContentView(R.layout.alertbox_error)

        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(alertErrorDialog.window!!.attributes)

        alertErrorDialog.window!!.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        alertErrorDialog.window!!.attributes = layoutParams

        val tvTitle: TextView = alertErrorDialog.findViewById(R.id.tv_title)
        val btnOk: TextView = alertErrorDialog.findViewById(R.id.btn_ok)
        tvTitle.text = message

        btnOk.setOnClickListener {
            alertErrorDialog.dismiss()
        }

        alertErrorDialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        alertErrorDialog.show()

        Log.e("staffrakho_error", message)
    }


    inline fun <reified T> getAllDataDropdown(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        scope: CoroutineScope,
        token: String,
        crossinline fetcher: suspend (String) -> LiveData<BaseResponse<JsonObject>>,
        crossinline onSuccess: (T) -> Unit,
        noinline onError: (String) -> Unit = {}
    ) {
        scope.launch {
            fetcher(token).observe(lifecycleOwner) { jsonObject ->
                val jsonObjectData = checkResponse(context, jsonObject, onError)
                if (jsonObjectData != null) {
                    try {
                        val data = Gson().fromJson(jsonObjectData, T::class.java)
                        onSuccess(data)
                    } catch (e: Exception) {
                        onError(e.toString())
                    }
                }
            }
        }
    }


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

    fun showCallStack(e: Throwable): String {
        return e.stackTrace.joinToString("\n") { element ->
            "at ${element.className}.${element.methodName}(${element.fileName}:${element.lineNumber})"
        }
    }
}
