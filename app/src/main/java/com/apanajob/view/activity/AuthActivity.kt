package com.apanajob.view.activity

import android.os.Bundle
import com.apanajob.R
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.SessionManager

class AuthActivity : BaseActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        // Locale is set in attachBaseContext() via BaseActivity
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)
    }

}