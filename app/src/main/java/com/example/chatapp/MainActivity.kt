package com.example.chatapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.chatapp.connection.SessionManager
import com.example.chatapp.viewModels.MainSharedViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    // Shared ViewModel — accessible by all child fragments via activityViewModels()
    val sharedViewModel: MainSharedViewModel by viewModels()

    private lateinit var navController: NavController
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val session = SessionManager(this)
        if (!session.isLoggedIn()) { logout(); return }

        setContentView(R.layout.activity_main)
        supportActionBar?.hide()

        // Inject session into shared viewmodel
        sharedViewModel.token         = session.getToken()!!
        sharedViewModel.myUserId      = session.getUserId()
        sharedViewModel.myDisplayName = session.getDisplayName() ?: ""

        // Navigation
        val navHost = supportFragmentManager.findFragmentById(R.id.navHostMain) as NavHostFragment
        navController = navHost.navController

        bottomNav = findViewById(R.id.bottomNav)
        bottomNav.setupWithNavController(navController)

        // Hide bottom nav on ChatFragment
        navController.addOnDestinationChangedListener { _, dest, _ ->
            bottomNav.visibility = when (dest.id) {
                R.id.chatFragment -> View.GONE
                else              -> View.VISIBLE
            }
        }

        // Initial data load
        sharedViewModel.loadRooms()
        sharedViewModel.loadUsers()
    }

    fun logout() {
        SessionManager(this).clear()
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}