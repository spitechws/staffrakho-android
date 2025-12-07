package com.apanajob.view.activity

import android.os.Bundle
import com.apanajob.R
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.SessionManager

class AuthActivity : BaseActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        
        // Set locale BEFORE setContentView
        if(sessionManager.getLanguage() == getString(R.string.english)){
            setLocale("en")
        }else if (sessionManager.getLanguage() == getString(R.string.hindi)) {
            setLocale("hi")
        }
        
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)
    }

}