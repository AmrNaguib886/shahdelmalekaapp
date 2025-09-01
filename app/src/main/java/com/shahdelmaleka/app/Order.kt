


package com.shahdelmaleka.app

import com.google.firebase.Timestamp

data class Order(
    val userId: String?, // Nullable for guest orders
    val items: List<CartItem>,
    val totalPrice: Double,
    val branchName: String?,
    val branchPhone: String?,
    val timestamp: Timestamp,
    val orderId: String // Auto-generated or from SQL Server
) {
    // Empty constructor for deserialization
    constructor() : this(null, emptyList(), 0.0, null, null, Timestamp.now(),"")

    companion object {
        // Factory method for creating from SQL Server results
        fun fromSqlServer(
            orderId: String,
            userId: String?,
            items: List<CartItem>,
            totalPrice: Double,
            branchName: String?,
            branchPhone: String?,
            timestamp: Timestamp
        ): Order {
            return Order( userId, items, totalPrice, branchName, branchPhone, timestamp, orderId)
        }
    }
}