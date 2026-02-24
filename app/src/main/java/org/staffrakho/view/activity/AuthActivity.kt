package org.staffrakho.view.activity

import android.os.Bundle
import org.staffrakho.R
import org.staffrakho.utility.BaseActivity
import org.staffrakho.utility.SessionManager

class AuthActivity : BaseActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        // Locale is set in attachBaseContext() via BaseActivity
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)
    }

}