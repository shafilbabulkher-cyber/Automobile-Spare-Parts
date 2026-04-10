package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.adapter.UserCartAdapter
import com.example.automobilepartsapp.model.CartItem
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class UserCartListActivity : AppCompatActivity() {

    private lateinit var rvCart: RecyclerView
    private lateinit var tvTotalPrice: TextView
    private lateinit var tvItemCount: TextView
    private lateinit var btnProceed: MaterialButton
    private lateinit var bottomNav: BottomNavigationView

    private lateinit var adapter: UserCartAdapter
    private var cartList = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_cart_list)

        // 1. Initialize Views
        rvCart = findViewById(R.id.rvCart)
        tvTotalPrice = findViewById(R.id.tvTotalAmount)
        tvItemCount = findViewById(R.id.tvItemCount)
        btnProceed = findViewById(R.id.btnCheckout)
        bottomNav = findViewById(R.id.bottom_navigation)

        // 2. Setup Components
        setupRecyclerView()
        setupBottomNavigation()
        fetchCartData()

        // 3. Checkout Logic
        btnProceed.setOnClickListener {
            if (cartList.isNotEmpty()) {
                var total = 0
                for (item in cartList) {
                    val price = item.pPrice?.toString()?.toIntOrNull() ?: 0
                    total += price * item.quantity
                }

                val intent = Intent(this, CheckoutActivity::class.java)
                intent.putExtra("TOTAL_AMOUNT", total.toString())
                startActivity(intent)
            } else {
                Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // FIX: This ensures the icon stays highlighted when coming back to this screen
    override fun onResume() {
        super.onResume()
        bottomNav.selectedItemId = R.id.nav_cart
    }

    private fun setupBottomNavigation() {
        bottomNav.selectedItemId = R.id.nav_cart

        bottomNav.setOnItemSelectedListener { item ->
            // FIX: currentTabId must match the ID of THIS activity
            val currentTabId = R.id.nav_cart

            // GLITCH FIX: If user taps 'Cart' while already in 'Cart', do nothing.
            if (item.itemId == currentTabId) {
                return@setOnItemSelectedListener true
            }

            val intent = when (item.itemId) {
                R.id.nav_home -> Intent(this, UserProductList::class.java)
                R.id.nav_orders -> Intent(this, UserOrderList::class.java)
                R.id.nav_cart -> null // Already handled by the check above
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

    private fun setupRecyclerView() {
        adapter = UserCartAdapter(cartList, onRemoveClick = { item ->
            removeItemFromCart(item)
        }, onUpdateQty = { item, newQty ->
            updateCartQuantity(item, newQty)
        })

        rvCart.layoutManager = LinearLayoutManager(this)
        rvCart.adapter = adapter
    }

    private fun fetchCartData() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)

        cartRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                cartList.clear()
                for (data in snapshot.children) {
                    val item = data.getValue(CartItem::class.java)
                    if (item != null) {
                        cartList.add(item)
                    }
                }
                adapter.updateList(cartList)
                calculateTotal()

                // Update item count text if you have a view for it
                tvItemCount.text = "${cartList.size} items selected"
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@UserCartListActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateCartQuantity(item: CartItem, newQty: Int) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseDatabase.getInstance().getReference("cart")
            .child(userId).child(item.pId).child("quantity").setValue(newQty)
    }

    private fun removeItemFromCart(item: CartItem) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseDatabase.getInstance().getReference("cart")
            .child(userId).child(item.pId).removeValue()
    }

    private fun calculateTotal() {
        var total = 0
        for (item in cartList) {
            val price = item.pPrice?.toString()?.toIntOrNull() ?: 0
            total += price * item.quantity
        }
        tvTotalPrice.text = "₹$total"
    }

    private fun placeOrder() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val orderRef = FirebaseDatabase.getInstance().getReference("orders")
        val productsRef = FirebaseDatabase.getInstance().getReference("products")
        val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)

        var itemsProcessed = 0
        val totalItems = cartList.size

        for (item in cartList) {
            val uniqueOrderId = orderRef.push().key ?: ""

            val orderData = HashMap<String, Any>()
            orderData["amount"] = item.pPrice?.toString() ?: "0"
            orderData["date"] = System.currentTimeMillis()
            orderData["orderId"] = uniqueOrderId
            orderData["pId"] = item.pId
            orderData["pName"] = item.pName
            orderData["quantity"] = item.quantity
            orderData["status"] = "Placed"
            orderData["userId"] = userId

            orderRef.child(uniqueOrderId).setValue(orderData).addOnSuccessListener {
                productsRef.child(item.pId).get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        val currentStock = snapshot.child("PQuantity").value?.toString()?.toIntOrNull() ?: 0
                        val newStock = (currentStock - item.quantity).coerceAtLeast(0)
                        productsRef.child(item.pId).child("PQuantity").setValue(newStock)
                    }

                    itemsProcessed++
                    if (itemsProcessed == totalItems) {
                        clearCartAndFinish(cartRef)
                    }
                }
            }
        }
    }

    private fun clearCartAndFinish(cartRef: DatabaseReference) {
        cartRef.removeValue().addOnSuccessListener {
            Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, UserProductList::class.java)
            // Clear stack to go "Home" freshly
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}