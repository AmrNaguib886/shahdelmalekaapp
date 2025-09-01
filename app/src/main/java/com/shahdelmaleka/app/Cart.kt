

package com.shahdelmaleka.app

object Cart {
    private val items = mutableListOf<CartItem>()

    fun addItem(menuItem: MenuItem, quantity: Int = 1) {
        val existingItem = items.find { it.menuItem.ProductName == menuItem.ProductName }
        if (existingItem != null) {
            existingItem.quantity += quantity
        } else {
            items.add(CartItem(menuItem, quantity))
        }
    }

    fun updateItemQuantity(item: CartItem, newQuantity: Int) {
        val existingItem = items.find { it.menuItem.ProductName == item.menuItem.ProductName }
        if (existingItem != null) {
            existingItem.quantity = newQuantity
        }
    }

    fun removeItem(item: CartItem) {
        items.removeIf { it.menuItem.ProductName == item.menuItem.ProductName }
    }

    fun getItems(): List<CartItem> = items

    fun getTotalPrice(): Double = items.sumOf { it.menuItem.SalePrice * it.quantity }

    fun getItemCount(): Int = items.sumOf { it.quantity }

    fun clear() = items.clear()
}