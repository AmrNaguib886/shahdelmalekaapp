
package com.shahdelmaleka.app

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class OrderAdapter(private val orders: List<Order>) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val orderIdText: TextView = itemView.findViewById(R.id.order_id_text)
        val dateText: TextView = itemView.findViewById(R.id.order_date_text)
        val itemsText: TextView = itemView.findViewById(R.id.order_items_text)
        val totalText: TextView = itemView.findViewById(R.id.order_total_text)
        val branchText: TextView = itemView.findViewById(R.id.order_branch_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.orderIdText.text = "Order #${order.orderId.takeLast(6)}"
        holder.dateText.text = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            .format(order.timestamp.toDate())
        order.items.forEach { item ->
            Log.d("OrderAdapter", "Item name: ${item.menuItem.ProductName}")}

        holder.itemsText.text = order.items.joinToString("\n") { item ->
            "${item.menuItem.ProductName} (x${item.quantity}) - EGP ${item.menuItem.SalePrice * item.quantity}"
        }
        holder.totalText.text = "Total: EGP ${order.totalPrice}"
        holder.branchText.text = "Branch: ${order.branchName ?: "Unknown"}"
    }

    override fun getItemCount(): Int = orders.size
}