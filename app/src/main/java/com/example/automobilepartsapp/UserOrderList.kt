package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.adapter.UserOrderAdapter
import com.example.automobilepartsapp.model.Order
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class UserOrderList : AppCompatActivity() {

    private lateinit var rvOrders: RecyclerView
    private lateinit var orderAdapter: UserOrderAdapter
    private lateinit var bottomNav: BottomNavigationView
    private var orderList = mutableListOf<Order>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_order_list)

        rvOrders = findViewById(R.id.rvOrders)
        bottomNav = findViewById(R.id.bottom_navigation)
        rvOrders.layoutManager = LinearLayoutManager(this)

        // Updated Adapter to handle both Click (Details) and Cancel
        orderAdapter = UserOrderAdapter(orderList, { order ->
            // On Click: Open Details
            val intent = Intent(this, OrderDetailActivity::class.java)
            intent.putExtra("ORDER_ID", order.orderId)
            intent.putExtra("TOTAL", order.totalAmount)
            intent.putExtra("STATUS", order.status)
            intent.putExtra("ADDRESS", order.address)
            startActivity(intent)
        }, { order ->
            // On Cancel Click
            confirmCancel(order)
        })

        rvOrders.adapter = orderAdapter

        setupBottomNavigation()
        fetchOrders()
    }

    override fun onResume() {
        super.onResume()
        bottomNav.selectedItemId = R.id.nav_orders
    }

    private fun setupBottomNavigation() {
        bottomNav.selectedItemId = R.id.nav_orders
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_orders) return@setOnItemSelectedListener true

            val intent = when (item.itemId) {
                R.id.nav_home -> Intent(this, UserProductList::class.java)
                R.id.nav_cart -> Intent(this, UserCartListActivity::class.java)
                R.id.nav_profile -> Intent(this, ProfileActivity::class.java)
                else -> null
            }

            intent?.let {
                it.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                startActivity(it)
                overridePendingTransition(0, 0)
            }
            true
        }
    }

    private fun fetchOrders() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        // Fetch from order_info instead of orders
        FirebaseDatabase.getInstance().getReference("order_info")
            .orderByChild("userId").equalTo(uid)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    orderList.clear()
                    for (ds in snapshot.children) {
                        val order = ds.getValue(Order::class.java)
                        if (order != null) {
                            order.orderId = ds.key ?: ""
                            orderList.add(order)
                        }
                    }
                    orderList.sortByDescending { it.date }
                    orderAdapter.notifyDataSetChanged()
                }
                override fun onCancelled(p0: DatabaseError) {}
            })
    }

    private fun confirmCancel(order: Order) {
        AlertDialog.Builder(this)
            .setTitle("Cancel Order")
            .setMessage("Are you sure you want to cancel this entire order?")
            .setPositiveButton("Yes") { _, _ -> cancelOrder(order) }
            .setNegativeButton("No", null)
            .show()
    }

    private fun cancelOrder(order: Order) {
        val ref = FirebaseDatabase.getInstance()

        // 1. Update status in order_info
        ref.getReference("order_info").child(order.orderId).child("status").setValue("Cancelled")
            .addOnSuccessListener {

                // 2. Fetch items to return stock
                ref.getReference("order_items").child(order.orderId).get().addOnSuccessListener { snapshot ->
                    for (itemSnapshot in snapshot.children) {
                        val pId = itemSnapshot.child("pId").value.toString()
                        val qty = itemSnapshot.child("quantity").value.toString().toIntOrNull() ?: 0

                        val prodRef = ref.getReference("products").child(pId)
                        prodRef.child("PQuantity").get().addOnSuccessListener { pSnapshot ->
                            val currentStock = pSnapshot.value?.toString()?.toIntOrNull() ?: 0
                            prodRef.child("PQuantity").setValue(currentStock + qty)
                        }
                    }
                    Toast.makeText(this, "Order Cancelled and Stock Updated", Toast.LENGTH_SHORT).show()
                }
            }
    }
}