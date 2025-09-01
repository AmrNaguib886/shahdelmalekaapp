

package com.shahdelmaleka.app

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.sql.Clob
import java.sql.SQLException

class OrdersActivity : BaseActivity() {
    private val TAG = "OrdersActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_orders)
        val dbHelper = MyApplication.getDbHelper(application)

        // Setup toolbar and drawer
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
        val navView = findViewById<NavigationView>(R.id.nav_view)
        setupDrawer(drawerLayout, navView)

        // Setup RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.orders_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        val emptyText = findViewById<TextView>(R.id.empty_orders_text)

        // Fetch orders
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
            Log.d(TAG, "Fetching orders for user: $userId")

            // First, let's debug what columns exist in the table
            val debugQuery = "SELECT TOP 1 * FROM Orders WHERE userId = ?"
            val debugParams = arrayOf<Any>(userId)

            dbHelper.executeQueryAndProcessRows(debugQuery, debugParams) { debugRows ->
                if (debugRows != null && debugRows.isNotEmpty()) {
                    val firstRow = debugRows[0]
                    Log.d(TAG, "Debug - Available columns in Orders table:")
                    firstRow.keys.forEach { columnName ->
                        val value = firstRow[columnName]
                        Log.d(TAG, "Column: $columnName, Value: $value, Type: ${value?.javaClass?.simpleName}")
                    }
                }

                // Now fetch all orders with improved query
                val query = "SELECT * FROM Orders WHERE userId = ? ORDER BY timestamp DESC"
                val params = arrayOf<Any>(userId)

                dbHelper.executeQueryAndProcessRows(query, params) { rows ->
                    val orders = mutableListOf<Order>()

                    try {
                        if (rows != null && rows.isNotEmpty()) {
                            Log.d(TAG, "Found ${rows.size} order rows")

                            for ((index, row) in rows.withIndex()) {
                                try {
                                    Log.d(TAG, "Processing row $index:")
                                    row.forEach { (key, value) ->
                                        Log.d(TAG, "  $key: $value (${value?.javaClass?.simpleName})")
                                    }

                                    // Handle CLOB reading for items column
                                    val itemsJson = try {
                                        when {
                                            row.containsKey("items") -> {
                                                val itemsValue = row["items"]
                                                when (itemsValue) {
                                                    is String -> itemsValue
                                                    is Clob -> {
                                                        // Read CLOB data properly
                                                        val length = itemsValue.length().toInt()
                                                        if (length > 0) {
                                                            itemsValue.getSubString(1, length)
                                                        } else {
                                                            null
                                                        }
                                                    }
                                                    else -> {
                                                        Log.w(TAG, "Unknown items type: ${itemsValue?.javaClass?.simpleName}")
                                                        null
                                                    }
                                                }
                                            }
                                            row.containsKey("Items") -> {
                                                val itemsValue = row["Items"]
                                                when (itemsValue) {
                                                    is String -> itemsValue
                                                    is Clob -> {
                                                        val length = itemsValue.length().toInt()
                                                        if (length > 0) {
                                                            itemsValue.getSubString(1, length)
                                                        } else {
                                                            null
                                                        }
                                                    }
                                                    else -> null
                                                }
                                            }
                                            row.containsKey("ITEMS") -> {
                                                val itemsValue = row["ITEMS"]
                                                when (itemsValue) {
                                                    is String -> itemsValue
                                                    is Clob -> {
                                                        val length = itemsValue.length().toInt()
                                                        if (length > 0) {
                                                            itemsValue.getSubString(1, length)
                                                        } else {
                                                            null
                                                        }
                                                    }
                                                    else -> null
                                                }
                                            }
                                            else -> {
                                                Log.w(TAG, "No items column found in row")
                                                null
                                            }
                                        }
                                    } catch (e: SQLException) {
                                        Log.e(TAG, "Error reading CLOB data: ${e.message}")
                                        null
                                    }

                                    Log.d(TAG, "Retrieved items JSON: '$itemsJson'")

                                    if (!itemsJson.isNullOrEmpty() && itemsJson != "null") {
                                        val itemsType = object : TypeToken<List<CartItem>>() {}.type
                                        val items = try {
                                            Gson().fromJson<List<CartItem>>(itemsJson, itemsType)
                                        } catch (e: Exception) {
                                            Log.e(TAG, "Error parsing JSON items: ${e.message}")
                                            Log.e(TAG, "JSON string was: '$itemsJson'")
                                            emptyList<CartItem>()
                                        }

                                        // Handle different possible column names for other fields
                                        val orderIdValue = row["orderId"] ?: row["OrderId"] ?: row["ORDERID"] ?: "unknown_${System.currentTimeMillis()}"
                                        val totalPriceValue = (row["total_price"] ?: row["totalPrice"] ?: row["TotalPrice"] ?: row["TOTAL_PRICE"])?.let {
                                            (it as? Number)?.toDouble() ?: 0.0
                                        } ?: 0.0
                                        val branchNameValue = (row["branch_name"] ?: row["branchName"] ?: row["BranchName"] ?: row["BRANCH_NAME"]) as? String
                                        val branchPhoneValue = (row["branch_phone"] ?: row["branchPhone"] ?: row["BranchPhone"] ?: row["BRANCH_PHONE"]) as? String

                                        // Handle timestamp conversion with better error handling
                                        val firebaseTimestamp = try {
                                            val sqlTimestamp = row["timestamp"] ?: row["Timestamp"] ?: row["TIMESTAMP"]
                                            when (sqlTimestamp) {
                                                is java.sql.Timestamp -> Timestamp(sqlTimestamp.time / 1000, 0)
                                                is java.util.Date -> Timestamp(sqlTimestamp.time / 1000, 0)
                                                is String -> {
                                                    // Try to parse string timestamp
                                                    val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                                                    val date = dateFormat.parse(sqlTimestamp)
                                                    Timestamp(date.time / 1000, 0)
                                                }
                                                else -> {
                                                    Log.w(TAG, "Unknown timestamp format: ${sqlTimestamp?.javaClass?.simpleName}")
                                                    Timestamp(System.currentTimeMillis() / 1000, 0)
                                                }
                                            }
                                        } catch (e: Exception) {
                                            Log.w(TAG, "Error parsing timestamp: ${e.message}")
                                            Timestamp(System.currentTimeMillis() / 1000, 0)
                                        }

                                        // Create Order object
                                        val order = Order.fromSqlServer(
                                            userId = userId,
                                            orderId = orderIdValue.toString(),
                                            items = items,
                                            totalPrice = totalPriceValue,
                                            branchName = branchNameValue,
                                            branchPhone = branchPhoneValue,
                                            timestamp = firebaseTimestamp
                                        )

                                        orders.add(order)
                                        Log.d(TAG, "Successfully added order: ${order.orderId} with ${order.items.size} items")
                                    } else {
                                        Log.w(TAG, "Skipping row due to null or empty items JSON: '$itemsJson'")
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error parsing order row $index: ${e.message}")
                                    e.printStackTrace()
                                }
                            }

                            runOnUiThread {
                                if (orders.isNotEmpty()) {
                                    recyclerView.adapter = OrderAdapter(orders)
                                    emptyText.visibility = View.GONE
                                    Log.d(TAG, "Successfully loaded ${orders.size} orders")
                                } else {
                                    emptyText.text = "No valid orders found. Check logs for details."
                                    emptyText.visibility = View.VISIBLE
                                    Log.w(TAG, "No valid orders could be parsed from ${rows.size} database rows")
                                }
                            }
                        } else {
                            Log.d(TAG, "No order rows found in database")
                            runOnUiThread {
                                emptyText.text = "No orders found"
                                emptyText.visibility = View.VISIBLE
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error processing order results: ${e.message}")
                        e.printStackTrace()

                        runOnUiThread {
                            emptyText.text = "Error loading orders: ${e.message}"
                            emptyText.visibility = View.VISIBLE
                        }
                    }
                }
            }
        } else {
            emptyText.text = "Sign in to view your orders"
            emptyText.visibility = View.VISIBLE
        }
    }
}




































