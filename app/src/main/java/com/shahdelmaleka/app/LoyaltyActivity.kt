//package com.shahdelmaleka.app
//
//import android.os.Bundle
//import android.widget.TextView
//import androidx.appcompat.app.AppCompatActivity
//
//class LoyaltyActivity : BaseActivity() {
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_loyalty)
//
//        val pointsText = findViewById<TextView>(R.id.points_text)
//
//        // Fetch and display loyalty points
//        Loyalty.getPoints { points ->
//            pointsText.text = "Loyalty Points: $points"
//        }
//    }
//}

package com.shahdelmaleka.app

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LoyaltyActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loyalty)

        val pointsText = findViewById<TextView>(R.id.points_text)

        // Fetch and display loyalty points
        Loyalty.getPoints { points ->
            runOnUiThread {
                pointsText.text = "Loyalty Points: $points"
            }
        }
    }
}