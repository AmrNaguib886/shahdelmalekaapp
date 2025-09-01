


package com.shahdelmaleka.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.shahdelmaleka.app.database.DatabaseHelper

class CartActivity : BaseActivity() {
    private val TAG = "CartActivity"

    // Register the Activity Result launcher
    private val dialerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ ->
        startActivity(Intent(this@CartActivity, RatingActivity::class.java))
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)
        val dbHelper = MyApplication.getDbHelper(application)

        val debugger = DatabaseDebugger()
        debugger.testDatabaseConnection { success, message ->
            Log.d(TAG, "Connection Test Result: Success=$success, Message=$message")
            Toast.makeText(this, "Connection Test: $message", Toast.LENGTH_LONG).show()
        }

        // Get branch details from MenuActivity
        val branchPhone = intent.getStringExtra("BRANCH_PHONE") ?: MyApplication.getSelectedBranchPhone() ?: "tel:+201553087000"
        val branchName = intent.getStringExtra("BRANCH_NAME") ?: MyApplication.getSelectedBranchName() ?: "Unknown Branch"

        // Set up RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.cart_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = CartAdapter(Cart.getItems())

        // Display total price
        updateTotalPriceDisplay()

        // Place order button
        val placeOrderButton = findViewById<Button>(R.id.place_order_button)

        placeOrderButton.setOnClickListener {
            if (Cart.getItems().isNotEmpty()) {
                placeOrder(branchName, branchPhone, dbHelper)
            } else {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateTotalPriceDisplay() {
        val totalPriceText = findViewById<TextView>(R.id.total_price)
        totalPriceText.text = "Total: EGP ${Cart.getTotalPrice()}"
    }

    private fun placeOrder(branchName: String, branchPhone: String, dbHelper: DatabaseHelper) {
        val total = Cart.getTotalPrice()
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        val cartItems = Cart.getItems()

        // Convert cart items to JSON
        val itemsJson = try {
            val gson = Gson()
            val jsonString = gson.toJson(cartItems)
            Log.d(TAG, "Generated items JSON: $jsonString")
            jsonString
        } catch (e: Exception) {
            Log.e(TAG, "Error converting items to JSON: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error preparing order data", Toast.LENGTH_SHORT).show()
            return
        }

        val timestamp = java.sql.Timestamp(System.currentTimeMillis())

        // Validate inputs
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show()
            return
        }

        if (itemsJson.isNullOrEmpty() || itemsJson == "[]") {
            Toast.makeText(this, "Cart data is invalid", Toast.LENGTH_SHORT).show()
            return
        }

        val safeBranchName = if (branchName.isBlank()) "Unknown Branch" else branchName
        val safeBranchPhone = if (branchPhone.isBlank()) "tel:16325" else branchPhone

        Log.d(TAG, "Placing order with:")
        Log.d(TAG, "  Total: $total")
        Log.d(TAG, "  UserId: $userId")
        Log.d(TAG, "  Items JSON length: ${itemsJson.length}")
        Log.d(TAG, "  Items JSON: $itemsJson")
        Log.d(TAG, "  Branch Name: $safeBranchName")
        Log.d(TAG, "  Branch Phone: $safeBranchPhone")
        Log.d(TAG, "  Timestamp: $timestamp")

        // First, let's test if we can insert a simple record
        val testQuery = "INSERT INTO Orders (userId, items, total_price, branch_name, branch_phone, timestamp) VALUES (?, ?, ?, ?, ?, ?)"
        val params = arrayOf<Any>(userId, itemsJson, total, safeBranchName, safeBranchPhone, timestamp)

        dbHelper.executeUpdateWithParams(testQuery, params) { result ->
            Log.d(TAG, "Insert operation result: $result")

            if (result > 0) {
                Log.d(TAG, "Order saved successfully")

                // Verify the order was actually saved by querying it back
                val verifyQuery = "SELECT TOP 1 userId, items, total_price, branch_name FROM Orders WHERE userId = ? ORDER BY timestamp DESC"
                val verifyParams = arrayOf<Any>(userId)

                dbHelper.executeQueryAndProcessRows(verifyQuery, verifyParams) { verifyRows ->
                    if (verifyRows != null && verifyRows.isNotEmpty()) {
                        val savedRow = verifyRows[0]
                        Log.d(TAG, "Verification - Order saved with:")
                        savedRow.forEach { (key, value) ->
                            Log.d(TAG, "  $key: $value")
                        }

                        val savedItemsJson = savedRow["items"] as? String
                        if (savedItemsJson == null) {
                            Log.e(TAG, "WARNING: Items JSON was saved as null!")
                        } else {
                            Log.d(TAG, "Items JSON saved successfully: $savedItemsJson")
                        }
                    } else {
                        Log.e(TAG, "Could not verify saved order")
                    }
                }

                Loyalty.addPoints(total) { pointsSuccess ->
                    Cart.clear()
                    runOnUiThread {
                        Toast.makeText(this@CartActivity, "Order placed successfully!", Toast.LENGTH_SHORT).show()

                        // Navigate to rating activity and then dial
                        startActivity(Intent(this@CartActivity, RatingActivity::class.java))
                        finish()
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:16325"))
                        dialerLauncher.launch(dialIntent)
                    }
                }
            } else {
                Log.e(TAG, "Failed to save order: Insert returned $result")
                runOnUiThread {
                    Toast.makeText(this@CartActivity, "Error saving order: Database insert failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}