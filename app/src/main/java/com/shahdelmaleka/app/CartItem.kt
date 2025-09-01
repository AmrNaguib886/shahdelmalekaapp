package com.shahdelmaleka.app

data class CartItem(
    val menuItem: MenuItem,
    var quantity: Int
) {
    // Empty constructor for Firestore
    constructor() : this(MenuItem(), 0)
}