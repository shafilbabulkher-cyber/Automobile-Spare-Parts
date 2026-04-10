package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.automobilepartsapp.model.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var ivImage: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvDesc: TextView
    private lateinit var tvCategory: TextView
    private lateinit var tvModel: TextView
    private lateinit var btnAddToCart: Button
    private lateinit var btnOrderNow: Button

    private val db = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var currentProduct: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        ivImage = findViewById(R.id.iv_detail_image)
        tvName = findViewById(R.id.tv_detail_name)
        tvPrice = findViewById(R.id.tv_detail_price)
        tvDesc = findViewById(R.id.tv_detail_desc)
        tvCategory = findViewById(R.id.tv_detail_category)
        tvModel = findViewById(R.id.tv_detail_model)
        btnAddToCart = findViewById(R.id.btn_detail_add_to_cart)
        btnOrderNow = findViewById(R.id.btn_detail_order_now)

        val productId = intent.getStringExtra("PRODUCT_ID")
        productId?.let { loadProduct(it) }

        btnAddToCart.setOnClickListener { currentProduct?.let { addToCart(it) } }
        btnOrderNow.setOnClickListener { currentProduct?.let { showQuantityDialog(it) } }
    }

    private fun loadProduct(id: String) {
        db.getReference("products").child(id).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // CRITICAL FIX: Check if activity is still alive before updating UI or Glide
                if (isFinishing || isDestroyed) return

                val product = snapshot.getValue(Product::class.java)
                product?.let {
                    it.PId = snapshot.key ?: ""
                    currentProduct = it

                    tvName.text = it.PName
                    tvDesc.text = it.PDescription
                    tvPrice.text = "₹${it.PPrice}"

                    val qty = it.PQuantity?.toString()?.toIntOrNull() ?: 0
                    val tvStockStatus = findViewById<TextView>(R.id.tv_detail_stock_status)
                    val tvQtyText = findViewById<TextView>(R.id.tv_detail_available_qty)

                    if (qty <= 0) {
                        tvStockStatus.text = "Out of Stock"
                        tvStockStatus.setBackgroundColor(android.graphics.Color.parseColor("#FEE2E2"))
                        tvStockStatus.setTextColor(android.graphics.Color.parseColor("#991B1B"))
                        tvQtyText.text = "Currently unavailable"
                        btnOrderNow.isEnabled = false
                    } else {
                        tvStockStatus.text = "In Stock"
                        tvQtyText.text = "Only $qty left in stock - order soon"
                        btnOrderNow.isEnabled = true
                    }

                    val tvDelivery = findViewById<TextView>(R.id.tv_delivery_time)
                    tvDelivery.text = "Delivery by Friday, 10 Apr"

                    Glide.with(this@ProductDetailActivity).load(it.PImageUrl).into(ivImage)
                    getName(it.PCategoryId, "categories", "CName", tvCategory)
                    getName(it.PModelId, "models", "MName", tvModel)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun getName(id: String, path: String, field: String, view: TextView) {
        db.getReference(path).child(id).child(field).get().addOnSuccessListener {
            if (isFinishing || isDestroyed) return@addOnSuccessListener
            view.text = it.value?.toString() ?: "N/A"
        }
    }

    private fun showQuantityDialog(product: Product) {
        val availableStock = product.PQuantity?.toString()?.toIntOrNull() ?: 0
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 20, 60, 20)
        }
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Enter quantity"
            setText("1")
        }
        layout.addView(input)

        AlertDialog.Builder(this)
            .setTitle("Select Quantity")
            .setMessage("Available Stock: $availableStock")
            .setView(layout)
            .setPositiveButton("Buy Now") { _, _ ->
                val qtyToBuy = input.text.toString().toIntOrNull() ?: 0
                if (qtyToBuy in 1..availableStock) {
                    val intent = Intent(this, CheckoutActivity::class.java).apply {
                        putExtra("TOTAL_AMOUNT", (product.PPrice.toString().toInt() * qtyToBuy).toString())
                        putExtra("DIRECT_BUY", true)
                        putExtra("P_ID", product.PId)
                        putExtra("P_NAME", product.PName)
                        putExtra("P_QTY", qtyToBuy)
                        putExtra("P_PRICE", product.PPrice.toString())
                        putExtra("P_IMAGE", product.PImageUrl)
                    }
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addToCart(product: Product) {
        val uid = auth.currentUser?.uid ?: return
        val item = mapOf(
            "pId" to product.PId,
            "pName" to product.PName,
            "pPrice" to (product.PPrice?.toString() ?: "0"),
            "pImageUrl" to product.PImageUrl,
            "quantity" to 1
        )
        db.getReference("cart").child(uid).child(product.PId).setValue(item).addOnSuccessListener {
            Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show()
        }
    }
}