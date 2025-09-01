


package com.shahdelmaleka.app

import android.util.Log
import com.shahdelmaleka.app.database.DatabaseHelper

class DatabaseDebugger {
    private val TAG = "DatabaseDebugger"

    fun testDatabaseConnection(callback: (Boolean, String) -> Unit) {
        val dbHelper = DatabaseHelper.getInstance()

        dbHelper.connect { success ->
            if (success) {
                // Test basic query
                testBasicQuery(dbHelper, callback)
            } else {
                callback(false, "Connection failed")
            }
        }
    }

    private fun testBasicQuery(dbHelper: DatabaseHelper, callback: (Boolean, String) -> Unit) {
        val query = "SELECT COUNT(*) as count FROM Orders"

        dbHelper.executeQueryAndProcessRows(query, arrayOf()) { rows ->
            if (rows != null && rows.isNotEmpty()) {
                val count = rows[0]["count"]
                Log.d(TAG, "Total orders in database: $count")

                // Now test the structure of the Orders table
                testOrdersTableStructure(dbHelper, callback)
            } else {
                callback(false, "Could not query Orders table")
            }
        }
    }

    private fun testOrdersTableStructure(dbHelper: DatabaseHelper, callback: (Boolean, String) -> Unit) {
        // Get table schema information
        val schemaQuery = """
            SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, CHARACTER_MAXIMUM_LENGTH
            FROM INFORMATION_SCHEMA.COLUMNS 
            WHERE TABLE_NAME = 'Orders'
            ORDER BY ORDINAL_POSITION
        """.trimIndent()

        dbHelper.executeQueryAndProcessRows(schemaQuery, arrayOf()) { rows ->
            if (rows != null && rows.isNotEmpty()) {
                Log.d(TAG, "Orders table structure:")
                rows.forEach { row ->
                    val columnName = row["COLUMN_NAME"]
                    val dataType = row["DATA_TYPE"]
                    val isNullable = row["IS_NULLABLE"]
                    val maxLength = row["CHARACTER_MAXIMUM_LENGTH"]
                    Log.d(TAG, "  Column: $columnName, Type: $dataType, Nullable: $isNullable, MaxLength: $maxLength")
                }

                // Test retrieving actual order data
                testOrderRetrieval(dbHelper, callback)
            } else {
                callback(false, "Could not get table structure")
            }
        }
    }

    private fun testOrderRetrieval(dbHelper: DatabaseHelper, callback: (Boolean, String) -> Unit) {
        val query = "SELECT TOP 5 * FROM Orders ORDER BY timestamp DESC"

        dbHelper.executeQueryAndProcessRows(query, arrayOf()) { rows ->
            if (rows != null && rows.isNotEmpty()) {
                Log.d(TAG, "Sample orders from database:")
                rows.forEachIndexed { index, row ->
                    Log.d(TAG, "Order $index:")
                    row.forEach { (key, value) ->
                        when (key.lowercase()) {
                            "items" -> {
                                Log.d(TAG, "  $key: ${if (value == null) "NULL" else "'$value'"} (Length: ${value?.toString()?.length ?: 0})")
                            }
                            else -> {
                                Log.d(TAG, "  $key: $value")
                            }
                        }
                    }
                    Log.d(TAG, "  ---")
                }
                callback(true, "Database connection and queries working. Found ${rows.size} orders.")
            } else {
                Log.d(TAG, "No orders found in database")
                callback(true, "Database connection working but no orders found")
            }
        }
    }

    fun debugSpecificUser(userId: String, callback: (Boolean, String) -> Unit) {
        val dbHelper = DatabaseHelper.getInstance()

        val query = "SELECT * FROM Orders WHERE userId = ? ORDER BY timestamp DESC"
        val params = arrayOf<Any>(userId)

        dbHelper.executeQueryAndProcessRows(query, params) { rows ->
            if (rows != null && rows.isNotEmpty()) {
                Log.d(TAG, "Orders for user $userId:")
                rows.forEachIndexed { index, row ->
                    Log.d(TAG, "Order $index:")
                    row.forEach { (key, value) ->
                        when (key.lowercase()) {
                            "items" -> {
                                val itemsValue = value?.toString()
                                Log.d(TAG, "  $key: ${if (value == null) "NULL" else "'$itemsValue'"}")
                                Log.d(TAG, "    Type: ${value?.javaClass?.simpleName}")
                                Log.d(TAG, "    Length: ${itemsValue?.length ?: 0}")
                                if (!itemsValue.isNullOrEmpty()) {
                                    Log.d(TAG, "    First 100 chars: ${itemsValue.take(100)}")
                                }
                            }
                            else -> {
                                Log.d(TAG, "  $key: $value (${value?.javaClass?.simpleName})")
                            }
                        }
                    }
                    Log.d(TAG, "  ---")
                }
                callback(true, "Found ${rows.size} orders for user")
            } else {
                Log.d(TAG, "No orders found for user $userId")
                callback(false, "No orders found for this user")
            }
        }
    }
}