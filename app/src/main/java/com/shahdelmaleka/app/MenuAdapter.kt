package com.shahdelmaleka.app

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class MenuAdapter(private var menuItems: List<MenuItem>) :
    RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    private val TAG = "MenuAdapter"

    fun setMenuItems(newMenuItems: List<MenuItem>) {
        menuItems = newMenuItems
        notifyDataSetChanged()
    }

    class MenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.item_image)
        val nameTextView: TextView = itemView.findViewById(R.id.item_name)
        val priceTextView: TextView = itemView.findViewById(R.id.item_price)
        val addButton: Button = itemView.findViewById(R.id.add_to_cart_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = menuItems[position]

        // Log item data for debugging
        Log.d(TAG, "Binding item at position $position: ${item.ProductName}, Price: ${item.SalePrice}")

        holder.nameTextView.text = item.ProductName
        holder.priceTextView.text = "EGP ${item.SalePrice}"

        // Set placeholder image
        holder.imageView.setImageResource(R.drawable.placeholder)

        // You can uncomment this when you have image URLs
        // Glide.with(holder.itemView.context)
        //     .load(item.imageUrl)
        //     .placeholder(R.drawable.placeholder)
        //     .into(holder.imageView)

        holder.addButton.setOnClickListener {
            Cart.addItem(item)
            Toast.makeText(
                holder.itemView.context,
                "${item.ProductName} added to cart!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount(): Int {
        Log.d(TAG, "getItemCount: ${menuItems.size}")
        return menuItems.size
    }
}