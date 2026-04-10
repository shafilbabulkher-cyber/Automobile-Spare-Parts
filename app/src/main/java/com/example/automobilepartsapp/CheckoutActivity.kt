package com.example.automobilepartsapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.automobilepartsapp.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class CheckoutActivity : AppCompatActivity() {

    private lateinit var tvName: TextView
    private lateinit var tvAddress: TextView
    private lateinit var tvProductName: TextView
    private lateinit var tvProductPrice: TextView
    private lateinit var tvQty: TextView
    private lateinit var tvSubtotal: TextView
    private lateinit var tvTotalBreakup: TextView
    private lateinit var tvFinalAmount: TextView
    private lateinit var btnConfirm: Button
    private lateinit var btnEditAddress: TextView
    private lateinit var btnEditQty: TextView
    private lateinit var rgPayment: RadioGroup

    private var cartList = mutableListOf<CartItem>()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private var isDirectBuy = false
    private val upiRequestCode = 123

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        initViews()

        isDirectBuy = intent.getBooleanExtra("DIRECT_BUY", false)
        fetchUserDetails()

        if (isDirectBuy) {
            setupDirectBuyItem()
        } else {
            fetchCartItems()
        }

        btnEditQty.setOnClickListener { showQuantityEditDialog() }
        btnEditAddress.setOnClickListener { showAddressEditDialog() }

        btnConfirm.setOnClickListener {
            if (cartList.isNotEmpty()) {
                handlePaymentSelection()
            } else {
                Toast.makeText(this, "No items in order!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initViews() {
        tvName = findViewById(R.id.tvCheckoutName)
        tvAddress = findViewById(R.id.tvCheckoutAddress)
        tvProductName = findViewById(R.id.tvProductName)
        tvProductPrice = findViewById(R.id.tvProductPrice)
        tvQty = findViewById(R.id.tvCheckoutQty)
        tvSubtotal = findViewById(R.id.tvSubtotal)
        tvTotalBreakup = findViewById(R.id.tvTotalBreakup)
        tvFinalAmount = findViewById(R.id.tvFinalAmount)
        btnConfirm = findViewById(R.id.btnConfirmOrder)
        btnEditAddress = findViewById(R.id.btnEditAddress)
        btnEditQty = findViewById(R.id.btnEditQty)
        rgPayment = findViewById(R.id.rgPayment)
    }

    private fun handlePaymentSelection() {
        val selectedId = rgPayment.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, "Please select payment method", Toast.LENGTH_SHORT).show()
            return
        }
        val rbSelected = findViewById<RadioButton>(selectedId)
        val method = rbSelected.text.toString()

        if (method.contains("COD", ignoreCase = true)) {
            processOrder(method, "Pending")
        } else {
            startUpiPayment()
        }
    }

    private fun startUpiPayment() {
        val amount = tvFinalAmount.text.toString().replace("₹", "").trim()
        val upiId = "yourname@okicici"
        val uri = Uri.Builder()
            .scheme("upi").authority("pay")
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", "Automobile Parts App")
            .appendQueryParameter("am", amount)
            .appendQueryParameter("cu", "INR").build()

        val intent = Intent(Intent.ACTION_VIEW, uri)
        val chooser = Intent.createChooser(intent, "Pay with...")
        startActivityForResult(chooser, upiRequestCode)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == upiRequestCode) {
            // In a real app, you'd parse data?.getStringExtra("response")
            // For demo, we treat any return as success or just proceed
            val method = findViewById<RadioButton>(rgPayment.checkedRadioButtonId).text.toString()
            processOrder(method, "Paid")
        }
    }

    private fun fetchUserDetails() {
        FirebaseDatabase.getInstance().getReference("users").child(userId)
            .get().addOnSuccessListener { snapshot ->
                tvName.text = snapshot.child("uname").value?.toString() ?: "User"
                tvAddress.text = snapshot.child("uaddress").value?.toString() ?: "No address found"
            }
    }

    private fun setupDirectBuyItem() {
        val item = CartItem().apply {
            pId = intent.getStringExtra("P_ID") ?: ""
            pName = intent.getStringExtra("P_NAME") ?: ""
            pPrice = intent.getStringExtra("P_PRICE") ?: "0"
            pImageUrl = intent.getStringExtra("P_IMAGE") ?: "" // GETTING IMAGE
            quantity = intent.getIntExtra("P_QTY", 1)
        }
        cartList.add(item)
        updateUI()
    }

    private fun fetchCartItems() {
        FirebaseDatabase.getInstance().getReference("cart").child(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    cartList.clear()
                    for (ds in snapshot.children) {
                        ds.getValue(CartItem::class.java)?.let { cartList.add(it) }
                    }
                    updateUI()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun updateUI() {
        if (cartList.isEmpty()) return
        tvProductName.text = if (cartList.size > 1) "${cartList[0].pName} (+${cartList.size - 1} more)" else cartList[0].pName
        tvQty.text = cartList.sumOf { it.quantity }.toString()
        updatePriceSummary()
    }

    private fun updatePriceSummary() {
        val subtotal = cartList.sumOf { (it.pPrice?.toString()?.toIntOrNull() ?: 0) * it.quantity }
        tvSubtotal.text = "₹$subtotal"
        tvTotalBreakup.text = "₹$subtotal"
        tvFinalAmount.text = "₹$subtotal"
    }

    private fun processOrder(method: String, paymentStatus: String) {
        val database = FirebaseDatabase.getInstance()
        val uniqueOrderId = database.getReference("order_info").push().key ?: ""

        val orderInfoData = mapOf(
            "orderId" to uniqueOrderId,
            "userId" to userId,
            "userName" to tvName.text.toString(),
            "address" to tvAddress.text.toString(),
            "totalAmount" to tvFinalAmount.text.toString().replace("₹", ""),
            "paymentMethod" to method,
            "paymentStatus" to paymentStatus,
            "status" to "Placed",
            "date" to ServerValue.TIMESTAMP
        )

        database.getReference("order_info").child(uniqueOrderId).setValue(orderInfoData).addOnSuccessListener {
            cartList.forEach { item ->
                // This data goes to order_items so Admin can see it
                val itemData = mapOf(
                    "pId" to item.pId,
                    "pName" to item.pName,
                    "pPrice" to item.pPrice.toString(),
                    "quantity" to item.quantity,
                    "pImageUrl" to item.pImageUrl
                )
                database.getReference("order_items").child(uniqueOrderId).push().setValue(itemData)

                // Stock Update
                database.getReference("products").child(item.pId).child("PQuantity").get().addOnSuccessListener {
                    val current = it.value?.toString()?.toIntOrNull() ?: 0
                    database.getReference("products").child(item.pId).child("PQuantity").setValue((current - item.quantity).coerceAtLeast(0))
                }
            }

            if (!isDirectBuy) database.getReference("cart").child(userId).removeValue()
            finalizeOrder()
        }
    }

    private fun showQuantityEditDialog() {
        val itemNames = cartList.map { "${it.pName} (Qty: ${it.quantity})" }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Select Item").setItems(itemNames) { _, which ->
            val input = EditText(this).apply { setText(cartList[which].quantity.toString()) }
            AlertDialog.Builder(this).setTitle("Update Qty").setView(input).setPositiveButton("Save") { _, _ ->
                cartList[which].quantity = input.text.toString().toIntOrNull() ?: 1
                updateUI()
            }.show()
        }.show()
    }

    private fun showAddressEditDialog() {
        val input = EditText(this).apply { setText(tvAddress.text) }
        AlertDialog.Builder(this).setTitle("Change Address").setView(input).setPositiveButton("Save") { _, _ ->
            tvAddress.text = input.text.toString()
        }.show()
    }

    private fun finalizeOrder() {
        Toast.makeText(this, "Order Confirmed!", Toast.LENGTH_LONG).show()
        startActivity(Intent(this, UserProductList::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}