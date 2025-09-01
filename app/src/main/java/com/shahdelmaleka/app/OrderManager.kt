package com.shahdelmaleka.app

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import java.util.UUID
import com.shahdelmaleka.app.database.DatabaseHelper

object OrderManager {
    private const val TAG = "OrderManager"

    // Save an order to SQL Server
    fun saveOrder(
        items: List<CartItem>,
        totalPrice: Double,
        branchName: String,
        branchPhone: String,
        dbHelper: DatabaseHelper,
        callback: (Boolean, String?) -> Unit
    ) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        val orderId = UUID.randomUUID().toString()

        // Convert items list to JSON string
        val itemsJson = Gson().toJson(items)

        // Current timestamp in SQL Server compatible format
        val timestamp = System.currentTimeMillis()

        // SQL query with parameters
        val query = """
            INSERT INTO Orders (orderId, userId, items, total_price, branch_name, branch_phone, timestamp) 
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """.trimIndent()

        // Parameters array
        val params = arrayOf<Any>(
            orderId,
            userId ?: "guest",
            itemsJson,
            totalPrice,
            branchName,
            branchPhone,
            java.sql.Timestamp(timestamp)
        )

        dbHelper.executeQueryWithParams(query, params) { result ->
            if (result != null) {
                Log.d(TAG, "Order saved successfully: $orderId")

                // Award loyalty points if user is signed in
                if (userId != null) {
                    Loyalty.addPoints(totalPrice) { pointsAdded ->
                        Log.d(TAG, "Loyalty points added: $pointsAdded")
                    }
                }

                callback(true, orderId)
            } else {
                Log.e(TAG, "Failed to save order")
                callback(false, null)
            }
        }
    }

    // Get order by ID
    fun getOrderById(orderId: String, dbHelper: DatabaseHelper, callback: (Order?) -> Unit) {
        val query = "SELECT * FROM Orders WHERE orderId = ?"
        val params = arrayOf<Any>(orderId)

        dbHelper.executeQueryWithParams(query, params) { resultSet ->
            try {
                if (resultSet != null && resultSet.next()) {
                    // Parse the JSON items string from SQL Server
                    val itemsJson = resultSet.getString("items")
                    val itemsType = object : com.google.gson.reflect.TypeToken<List<CartItem>>() {}.type
                    val items = Gson().fromJson<List<CartItem>>(itemsJson, itemsType)

                    val order = Order.fromSqlServer(
                        orderId = resultSet.getString("orderId"),
                        userId = resultSet.getString("userId"),
                        items = items,
                        totalPrice = resultSet.getDouble("total_price"),
                        branchName = resultSet.getString("branch_name"),
                        branchPhone = resultSet.getString("branch_phone"),
                        timestamp = Timestamp(
                            resultSet.getTimestamp("timestamp").time / 1000,
                            0
                        )
                    )
                    callback(order)
                } else {
                    Log.d(TAG, "Order not found: $orderId")
                    callback(null)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error retrieving order: ${e.message}")
                e.printStackTrace()
                callback(null)
            }
        }
    }
}