package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.adapter.ProductAdapter
import com.example.automobilepartsapp.model.Product
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.*

class ProductList : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var addProductBtn: FloatingActionButton
    private lateinit var productList: ArrayList<Product>
    private lateinit var adapter: ProductAdapter
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_list)

        recyclerView = findViewById(R.id.rec_view_prdt)
        addProductBtn = findViewById(R.id.prdt_add_btn)

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)

        productList = ArrayList()
        adapter = ProductAdapter(productList)
        recyclerView.adapter = adapter

        // Firebase reference
        dbRef = FirebaseDatabase.getInstance().getReference("products")

        // Fetch products
        fetchProducts()

        // Add product button click
        addProductBtn.setOnClickListener {
            startActivity(Intent(this, AddProduct::class.java))
        }
    }

    private fun fetchProducts() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                productList.clear()
                for (productSnap in snapshot.children) {
                    val product = productSnap.getValue(Product::class.java)
                    if (product != null) productList.add(product)
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@ProductList,
                    "Failed to load products: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}
