package com.staffrakho.utility

import android.content.Context
import android.content.SharedPreferences

class SessionManager(var context: Context) {

    private var sharedPreferences: SharedPreferences =context.getSharedPreferences("staffAppTempStorage", Context.MODE_PRIVATE)
    private var editor: SharedPreferences.Editor = sharedPreferences.edit()

    fun setUserType(userType: String) {
        editor.putString(AppConstant.USER_TYPE, userType)
        editor.apply()
    }

    fun getUserType():String{
        return sharedPreferences.getString(AppConstant.USER_TYPE,"").toString()
    }

    fun setBearerToken(token: String) {
        editor.putString("token", token)
        editor.apply()
    }

    fun getBearerToken(): String {
        return "Bearer " + sharedPreferences.getString("token","").toString()
    }

    fun setSourceFragment(sourceFragment: String) {
        editor.putString(AppConstant.SOURCE_FRAGMENT, sourceFragment)
        editor.apply()
    }

    fun getSourceFragment(): String {
        return sharedPreferences.getString(AppConstant.SOURCE_FRAGMENT,"").toString()
    }


}