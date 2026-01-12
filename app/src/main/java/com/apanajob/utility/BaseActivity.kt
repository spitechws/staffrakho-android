package com.apanajob.utility

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.apanajob.R
import com.apanajob.view.activity.IdentityActivity
import com.apanajob.data.models.BaseResponse
import java.util.Locale
import androidx.core.graphics.drawable.toDrawable

open class BaseActivity : AppCompatActivity() {
    
    override fun attachBaseContext(newBase: Context) {
        val sessionManager = SessionManager(newBase)
        val langCode = sessionManager.getLocaleCode() ?: "en"

        val locale = Locale(langCode)
        Locale.setDefault(locale)

        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)

        val context = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            newBase.createConfigurationContext(config)
        } else {
            newBase.resources.updateConfiguration(
                config,
                newBase.resources.displayMetrics
            )
            newBase
        }

        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupTransparentStatusBar()
    }

    private fun setupTransparentStatusBar() {
        // Make status bar transparent
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        // Set status bar and navigation bar colors to transparent
        // Note: These properties may show deprecation warnings but are still the standard way
        @Suppress("DEPRECATION")
        val statusBarColor = window.statusBarColor
        @Suppress("DEPRECATION")
        val navigationBarColor = window.navigationBarColor
        
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        
        // Get WindowInsetsController
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        
        // Enable light status bar icons (for light backgrounds)
        // This makes battery, network icons dark/visible on light backgrounds
        windowInsetsController?.isAppearanceLightStatusBars = true
        
        // Enable light navigation bar icons
        windowInsetsController?.isAppearanceLightNavigationBars = true
    }


    fun  sessionEndDialog(msg:String?){
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        logOutAccount()

        val sessionEndDialog= Dialog(this)
        sessionEndDialog.setCancelable(false)
        sessionEndDialog.setContentView(R.layout.alertbox_error)
        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(sessionEndDialog.window!!.attributes)

        sessionEndDialog.window!!.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        sessionEndDialog.window!!.attributes = layoutParams
        val tvTitle: TextView =sessionEndDialog.findViewById(R.id.tv_title)
        val btnOk: TextView =sessionEndDialog.findViewById(R.id.btn_ok)
        tvTitle.text=msg

        btnOk.setOnClickListener {
            logOutAccount()
        }

        sessionEndDialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
    //    sessionEndDialog.show()
    }


    fun  alertErrorDialog(msg:String?){
        val alertErrorDialog= Dialog(this)
        alertErrorDialog.setCancelable(false)
        alertErrorDialog.setContentView(R.layout.alertbox_error)

        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(alertErrorDialog.window!!.attributes)

        Log.e("Error Message",msg.toString())
        alertErrorDialog.window!!.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        alertErrorDialog.window!!.attributes = layoutParams

        val tvTitle: TextView =alertErrorDialog.findViewById(R.id.tv_title)
        val btnOk: TextView =alertErrorDialog.findViewById(R.id.btn_ok)
        tvTitle.text=msg

        btnOk.setOnClickListener {
            alertErrorDialog.dismiss()
        }

        alertErrorDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertErrorDialog.show()
    }

    private fun logOutAccount(){
        val sharedPreferences: SharedPreferences = getSharedPreferences("staffAppTempStorage", Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor = sharedPreferences.edit()

        editor.clear()
        editor.apply()
        val intent = Intent(this , IdentityActivity::class.java)
        startActivity(intent)
        finish()
    }



    fun checkResponse(jsonObject: BaseResponse<JsonObject>): JsonObject? {

        if (!jsonObject.isIsError) {
            if (jsonObject.response != null) {
                try {
                    val jsonObjectData: JsonObject = jsonObject.response!!
                    val status = jsonObjectData["success"].asBoolean

                    if (status) {
                        return jsonObjectData
                    } else {
                        alertErrorDialog(jsonObjectData["message"].asString)
                    }

                } catch (e: Exception) {
                    alertErrorDialog("Exception : $e")
                }

            }
        } else {
            sessionEndDialog(jsonObject.message)
        }
        return null
    }

    fun checkFieldSting(json: JsonElement?): String {
        return if (json != null && !json.isJsonNull) {
            json.asString
        } else {
            ""
        }
    }

    fun checkFieldObject(json: JsonElement?): JsonObject? {
        return if (json != null && !json.isJsonNull) {
            json.asJsonObject
        } else {
            null
        }
    }

    fun checkFieldArray(json: JsonElement?): JsonArray? {
        return if (json != null && !json.isJsonNull) {
            json.asJsonArray
        } else {
            null
        }
    }


}