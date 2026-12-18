package com.example.spazabook.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.spazabook.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.content.Intent

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        // 2. Get NavHostFragment + NavController
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController


        val startArgs = Bundle()
        navController.setGraph(R.navigation.nav_graph, startArgs)

        // 4. Wire bottom navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setupWithNavController(navController)

        // 5. Prevent fragment reload on reselect
        bottomNav.setOnNavigationItemReselectedListener { /* ignore */ }

        // Request POST_NOTIFICATIONS permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
        
        handleNotificationIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent) {
        val targetType = intent.getStringExtra("targetType")
        val targetId = intent.getStringExtra("targetId")

        if (targetType != null && targetId != null) {
            val navHostFragment = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
            val navController = navHostFragment.navController
            
            when (targetType) {
                "CUSTOMER" -> {
                    val bundle = Bundle().apply { putString("customerId", targetId) }
                    navController.navigate(R.id.customerLedgerFragment, bundle)
                }
                "STOCK" -> {
                    val bundle = Bundle().apply { putString("itemId", targetId) }
                    navController.navigate(R.id.addEditStockItemFragment, bundle)
                }
            }
        }
    }
}