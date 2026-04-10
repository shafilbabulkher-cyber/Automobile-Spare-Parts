package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.adapter.AdminOrderAdapter
import com.example.automobilepartsapp.model.Order
import com.google.firebase.database.*

class AdminOrderList : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private var orderList = mutableListOf<Order>()
    private lateinit var adapter: AdminOrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_order_list)

        rv = findViewById(R.id.rvAdminOrders)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = AdminOrderAdapter(orderList) { order ->
            showAdminOptionsDialog(order)
        }
        rv.adapter = adapter

        fetchItems()
    }

    private fun fetchItems() {
        FirebaseDatabase.getInstance().getReference("order_info")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    orderList.clear()
                    for (ds in snapshot.children) {
                        val order = ds.getValue(Order::class.java)
                        order?.let { orderList.add(it) }
                    }
                    orderList.sortByDescending { it.date }
                    adapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun showAdminOptionsDialog(order: Order) {
        val options = arrayOf("View Ordered Products", "Update Order Status", "Back")

        AlertDialog.Builder(this)
            .setTitle("Order Management")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val intent = Intent(this, OrderDetailActivity::class.java).apply {
                            putExtra("ORDER_ID", order.orderId)
                            putExtra("TOTAL", order.totalAmount)
                            putExtra("STATUS", order.status)
                            putExtra("ADDRESS", order.address)
                        }
                        startActivity(intent)
                    }
                    1 -> {
                        // NEW LOGIC: Block modification if status is "Cancelled"
                        if (order.status.equals("Cancelled", ignoreCase = true)) {
                            Toast.makeText(this, "This order is cancelled and cannot be updated.", Toast.LENGTH_LONG).show()
                        } else {
                            showStatusUpdateDialog(order)
                        }
                    }
                }
            }
            .show()
    }

    private fun showStatusUpdateDialog(order: Order) {
        val statuses = arrayOf("Placed", "Shipped", "Delivered", "Cancelled")

        AlertDialog.Builder(this)
            .setTitle("Update Status")
            .setItems(statuses) { _, which ->
                updateStatus(order.orderId, statuses[which])
            }
            .show()
    }

    private fun updateStatus(id: String, status: String) {
        FirebaseDatabase.getInstance().getReference("order_info").child(id)
            .child("status").setValue(status)
            .addOnSuccessListener {
                Toast.makeText(this, "Order status updated to: $status", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show()
            }
    }
}