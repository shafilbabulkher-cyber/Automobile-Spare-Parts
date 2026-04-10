package com.example.automobilepartsapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.R
import com.example.automobilepartsapp.model.Order
import java.text.SimpleDateFormat
import java.util.*

class AdminOrderAdapter(
    private val list: List<Order>,
    private val onOrderClick: (Order) -> Unit
) : RecyclerView.Adapter<AdminOrderAdapter.AdminOrderViewHolder>() {

    class AdminOrderViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvOrderProductName)
        val status: TextView = v.findViewById(R.id.tvOrderBadgeStatus)
        val id: TextView = v.findViewById(R.id.tvOrderId)
        val price: TextView = v.findViewById(R.id.tvOrderTotalAmount)
        val date: TextView = v.findViewById(R.id.tvOrderDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminOrderViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user_order, parent, false)
        return AdminOrderViewHolder(v)
    }

    override fun onBindViewHolder(holder: AdminOrderViewHolder, position: Int) {
        val order = list[position]

        // Admin usually needs to see the Customer Name in the list
        holder.name.text = order.userName
        holder.id.text = "Order ID: #${order.orderId.takeLast(6).uppercase()}"

        // Changed from .amount to .totalAmount
        holder.price.text = "₹${order.totalAmount}"
        holder.status.text = order.status

        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        holder.date.text = sdf.format(Date(order.date))

        // Click to open Detail or change status
        holder.itemView.setOnClickListener { onOrderClick(order) }

        // Status Colors
        val context = holder.itemView.context
        val color = when (order.status.lowercase()) {
            "placed" -> android.R.color.holo_blue_light
            "shipped" -> android.R.color.holo_orange_light
            "delivered" -> android.R.color.holo_green_light
            "cancelled" -> android.R.color.holo_red_light
            else -> android.R.color.darker_gray
        }
        holder.status.backgroundTintList = ContextCompat.getColorStateList(context, color)
    }

    override fun getItemCount() = list.size
}