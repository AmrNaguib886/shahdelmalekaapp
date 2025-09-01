package com.shahdelmaleka.app

import PromotionsAdapter
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PromotionsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promotions)

        val promotions = listOf(
            Promotion("Buy 1 Get 1 Half-Price", "Order any cake and get another at 50% off!"),
            Promotion("Free Croissant", "Spend EGP 100 and get a free croissant.")
        )

        val recyclerView = findViewById<RecyclerView>(R.id.promotions_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = PromotionsAdapter(promotions)
    }
}