package com.shahdelmaleka.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class UserOptionsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_options)

        // UI elements
        val redeemedPointsButton = findViewById<Button>(R.id.redeemed_points_button)
        val rewardsButton = findViewById<Button>(R.id.rewards_button)
        val callButton = findViewById<Button>(R.id.call_button)
        val directionsButton = findViewById<Button>(R.id.directions_button)
        val selectBranchButton = findViewById<Button>(R.id.select_branch_button)

        // Navigate to points screen
        redeemedPointsButton.setOnClickListener {
            startActivity(Intent(this, LoyaltyActivity::class.java))
        }

        // Show toast for features to be added later
        rewardsButton.setOnClickListener {

            Toast.makeText(this, " سوف يتم إضافتها مع الاصدار القادم", Toast.LENGTH_SHORT).show()
        }

        callButton.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:16523"))
            startActivity(dialIntent)

        }

        directionsButton.setOnClickListener {
            Toast.makeText(this, "سوف يتم إضافتها مع الاتفاق النهائي", Toast.LENGTH_SHORT).show()
        }

        // Navigate to branch selection screen
        selectBranchButton.setOnClickListener {
            startActivity(Intent(this, LocationPickerActivity::class.java))
        }
    }
}