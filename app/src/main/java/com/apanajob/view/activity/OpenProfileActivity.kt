package com.apanajob.view.activity

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import com.apanajob.R
import com.apanajob.utility.AppConstant
import com.apanajob.utility.SessionManager
import java.util.Locale

class OpenProfileActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        sessionManager = SessionManager(this)
        
        // Set locale BEFORE setContentView
        if (sessionManager.getLanguage() == getString(R.string.english)) {
            setLocale("en")
        } else if (sessionManager.getLanguage() == getString(R.string.hindi)) {
            setLocale("hi")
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
    
    private fun setLocale(languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}