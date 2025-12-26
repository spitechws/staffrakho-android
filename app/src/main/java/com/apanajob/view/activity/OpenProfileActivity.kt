package com.apanajob.view.activity

import android.os.Bundle
import android.util.Log
import androidx.navigation.fragment.NavHostFragment
import com.apanajob.R
import com.apanajob.utility.AppConstant
import com.apanajob.utility.BaseActivity
import com.apanajob.utility.SessionManager

class OpenProfileActivity : BaseActivity() {
    
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        
        // Set locale BEFORE setContentView - use locale code for reliability
        val localeCode = sessionManager.getLocaleCode()
        if (localeCode == "hi") {
            setLocale("hi")
        } else {
            setLocale("en") // default to English
        }
        
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_open_profile)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        val userId = intent.getStringExtra(AppConstant.USER_ID)
        val isSeeker = intent.getBooleanExtra("is_seeker", true)
        Log.d("OpenProfile", "Navigating to: ${if (isSeeker) "Candidate" else "Company"} with userId=$userId")

        val bundle = Bundle().apply {
            putString(AppConstant.USER_ID, userId)
        }

        val graph = navController.navInflater.inflate(R.navigation.nav_graph_open_profile)
        graph.setStartDestination(
            if (isSeeker) R.id.openUserProfileViewScreen else R.id.openCompanyDetailFragment
        )

        navController.setGraph(graph, bundle)
    }
}