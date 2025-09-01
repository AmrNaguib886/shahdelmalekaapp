package com.shahdelmaleka.app

import android.os.Bundle
import android.widget.Button
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RatingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rating)

        val ratingBar = findViewById<RatingBar>(R.id.rating_bar)
        val submitButton = findViewById<Button>(R.id.submit_rating_button)

        submitButton.setOnClickListener {
            val rating = ratingBar.rating
            Loyalty.addPoints(10.0) { success ->
                if (success) {
                    Loyalty.getPoints { points ->
                        val message = if (FirebaseAuth.getInstance().currentUser == null) {
                            "Rated $rating stars! 10 points earned. Sign in to save points!"
                        } else {
                            "Rated $rating stars! 10 points earned. Total: $points"
                        }
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                    finish()
                } else {
                    Toast.makeText(this, "Error adding points", Toast.LENGTH_SHORT).show()
                }
            }
        }}}

