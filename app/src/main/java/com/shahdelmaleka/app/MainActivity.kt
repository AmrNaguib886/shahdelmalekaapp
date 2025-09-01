package com.shahdelmaleka.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val auth = FirebaseAuth.getInstance()
        val userInfoText = findViewById<TextView>(R.id.user_info)
        val pointsText = findViewById<TextView>(R.id.points_text)
        val signInPrompt = findViewById<Button>(R.id.sign_in_prompt)
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        val user = FirebaseAuth.getInstance().currentUser

        // Updated to use LinearLayout for button clicks
        val browseMenuButton = findViewById<LinearLayout>(R.id.browse_menu_button)
        val selectBranchButton = findViewById<LinearLayout>(R.id.select_branch_button)
        val userOptionsButton = findViewById<LinearLayout>(R.id.user_options_button)
        val logoutButton = findViewById<LinearLayout>(R.id.logout_button)

        // Handle Browse Menu button click
        browseMenuButton.setOnClickListener {
            if (MyApplication.getSelectedBranchName() != null && MyApplication.getSelectedBranchPhone() != null) {
                val intent = Intent(this, MenuActivity::class.java).apply {
                    putExtra("BRANCH_NAME", MyApplication.getSelectedBranchName())
                    putExtra("BRANCH_PHONE", MyApplication.getSelectedBranchPhone())
        }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Please select a location first", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LocationPickerActivity::class.java))
            }
        }

        // Set user info
        userInfoText.text = "Welcome, ${user?.email ?: "Guest"}"

        // Get loyalty points
        Loyalty.getPoints { points ->
            pointsText.text = "Loyalty Points: $points"
            if (user == null && points > 0) {
                signInPrompt.visibility = View.VISIBLE
            }
        }

        // Check if user is signed in and verified
        if (auth.currentUser == null || !auth.currentUser!!.isEmailVerified) {
            Log.d("MainActivity", "User not signed in or not verified, redirecting to LoginActivity")
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Navigate to LocationPickerActivity
        selectBranchButton.setOnClickListener {
            startActivity(Intent(this, LocationPickerActivity::class.java))
        }

        // Navigate to UserOptionsActivity
        userOptionsButton.setOnClickListener {
            startActivity(Intent(this, UserOptionsActivity::class.java))
        }

        // Sign out
        logoutButton.setOnClickListener {
            auth.signOut()
            MyApplication.clearSelectedBranch() // Clear selected branch on logout
            Log.d("MainActivity", "User signed out")
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        signInPrompt.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_menu -> {
                    if (MyApplication.getSelectedBranchName() != null && MyApplication.getSelectedBranchPhone() != null) {
                        val intent = Intent(this, MenuActivity::class.java).apply {
                            putExtra("BRANCH_NAME", MyApplication.getSelectedBranchName())
                            putExtra("BRANCH_PHONE", MyApplication.getSelectedBranchPhone())
                        }

                    startActivity(Intent(intent))
                    true
                    } else {
                        Toast.makeText(this, "Please select a location first", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, LocationPickerActivity::class.java))
                        true
                    }}

                R.id.nav_branches -> {
                    startActivity(Intent(this, LocationPickerActivity::class.java))
                    true
                }
                R.id.nav_promotions -> {
                    startActivity(Intent(this, PromotionsActivity::class.java))
                    true
                }
                R.id.nav_hotline -> {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:16325"))
                    try {
                        startActivity(dialIntent)
                    } catch (e: Exception) {
                        Toast.makeText(this, "Error dialing hotline", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                else -> false
            }
        }
        bottomNavigation.selectedItemId = R.id.nav_home
    }
}



