package com.example.automobilepartsapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.adapter.UserCartAdapter
import com.example.automobilepartsapp.model.CartItem
import com.google.firebase.database.*

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var rvItems: RecyclerView
    private lateinit var tvDetailOrderId: TextView
    private lateinit var tvDetailStatus: TextView
    private lateinit var tvDetailTotal: TextView
    private lateinit var tvDetailAddress: TextView
    private var itemList = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_detail)

        val orderId = intent.getStringExtra("ORDER_ID") ?: ""
        val total = intent.getStringExtra("TOTAL") ?: "0"
        val status = intent.getStringExtra("STATUS") ?: ""
        val address = intent.getStringExtra("ADDRESS") ?: ""

        rvItems = findViewById(R.id.rvOrderDetailItems)
        tvDetailOrderId = findViewById(R.id.tvDetailOrderId)
        tvDetailStatus = findViewById(R.id.tvDetailStatus)
        tvDetailTotal = findViewById(R.id.tvDetailTotal)
        tvDetailAddress = findViewById(R.id.tvDetailAddress)

        tvDetailOrderId.text = "Order ID: #$orderId"
        tvDetailStatus.text = "Status: $status"
        tvDetailTotal.text = "Total Amount: ₹$total"
        tvDetailAddress.text = "Delivery to: $address"

        rvItems.layoutManager = LinearLayoutManager(this)

        val adapter = UserCartAdapter(
            itemList,
            onRemoveClick = { },
            onUpdateQty = { _, _ -> }
        )
        rvItems.adapter = adapter

        fetchOrderedProducts(orderId, adapter)
    }

    private fun fetchOrderedProducts(orderId: String, adapter: UserCartAdapter) {
        FirebaseDatabase.getInstance().getReference("order_items").child(orderId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    itemList.clear()
                    for (ds in snapshot.children) {
                        // MANUAL MAPPING: Ensures pImageUrl is correctly retrieved
                        val item = CartItem(
                            pId = ds.child("pId").value?.toString() ?: "",
                            pName = ds.child("pName").value?.toString() ?: "",
                            pPrice = ds.child("pPrice").value?.toString() ?: "0",
                            pImageUrl = ds.child("pImageUrl").value?.toString() ?: "",
                            quantity = ds.child("quantity").value?.toString()?.toIntOrNull() ?: 1
                        )
                        itemList.add(item)
                    }
                    adapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }
}