package com.example.automobilepartsapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.R
import com.example.automobilepartsapp.model.Order
import java.text.SimpleDateFormat
import java.util.*

class UserOrderAdapter(
    private val list: List<Order>,
    private val onOrderClick: (Order) -> Unit, // Opens OrderDetailActivity
    private val onCancelClick: (Order) -> Unit // Triggers cancellation logic
) : RecyclerView.Adapter<UserOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvOrderProductName)
        val status: TextView = v.findViewById(R.id.tvOrderBadgeStatus)
        val id: TextView = v.findViewById(R.id.tvOrderId)
        val date: TextView = v.findViewById(R.id.tvOrderDate)
        val price: TextView = v.findViewById(R.id.tvOrderTotalAmount)
        val qty: TextView = v.findViewById(R.id.tvOrderQty)
        val btnCancel: Button = v.findViewById(R.id.btnCancelOrder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = list[position]

        // Displays generic title since one order now contains multiple parts
        holder.name.text = "Order Summary"

        // Show last 6 chars of the long Firebase ID for a cleaner look
        holder.id.text = "ID: #${order.orderId.takeLast(6).uppercase()}"

        // Uses the totalAmount from the order_info table
        holder.price.text = "₹${order.totalAmount ?: "0"}"

        // Hiding the specific qty field as it's now a multi-item order
        holder.qty.visibility = View.GONE

        holder.status.text = order.status

        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        holder.date.text = sdf.format(Date(order.date))

        // IMPORTANT: Clicks anywhere on the card open the Details
        holder.itemView.setOnClickListener { onOrderClick(order) }

        // Only show the cancel button if the order status is still "Placed"
        if (order.status.equals("Placed", true)) {
            holder.btnCancel.visibility = View.VISIBLE
            holder.btnCancel.setOnClickListener { onCancelClick(order) }
        } else {
            holder.btnCancel.visibility = View.GONE
        }

        // Status Badge Styling
        val context = holder.itemView.context
        val statusColor = when (order.status.lowercase()) {
            "placed" -> android.R.color.holo_blue_light
            "shipped" -> android.R.color.holo_orange_light
            "delivered" -> android.R.color.holo_green_light
            "cancelled" -> android.R.color.holo_red_light
            else -> android.R.color.darker_gray
        }
        holder.status.backgroundTintList = ContextCompat.getColorStateList(context, statusColor)
    }

    override fun getItemCount() = list.size
}