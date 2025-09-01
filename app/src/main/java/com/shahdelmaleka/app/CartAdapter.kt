

package com.shahdelmaleka.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private val cartItems: List<CartItem>,
    private val onItemRemoved: ((CartItem) -> Unit)? = null,
    private val onQuantityChanged: (() -> Unit)? = null
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.item_name)
        val priceTextView: TextView = itemView.findViewById(R.id.item_price)
        val quantityTextView: TextView = itemView.findViewById(R.id.item_quantity)
        val increaseButton: ImageButton = itemView.findViewById(R.id.increase_quantity)
        val decreaseButton: ImageButton = itemView.findViewById(R.id.decrease_quantity)
        val removeButton: ImageButton = itemView.findViewById(R.id.remove_item)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.cart_item, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]
        holder.nameTextView.text = item.menuItem.ProductName
        holder.priceTextView.text = "EGP ${item.menuItem.SalePrice * item.quantity}"
        holder.quantityTextView.text = item.quantity.toString()

        holder.increaseButton.setOnClickListener {
            Cart.updateItemQuantity(item, item.quantity + 1)
            notifyItemChanged(position)
            onQuantityChanged?.invoke()
        }

        holder.decreaseButton.setOnClickListener {
            if (item.quantity > 1) {
                Cart.updateItemQuantity(item, item.quantity - 1)
                notifyItemChanged(position)
                onQuantityChanged?.invoke()
            }
        }

        holder.removeButton.setOnClickListener {
            Cart.removeItem(item)
            onItemRemoved?.invoke(item)
            notifyDataSetChanged()
            onQuantityChanged?.invoke()
        }
    }

    override fun getItemCount(): Int = cartItems.size
}