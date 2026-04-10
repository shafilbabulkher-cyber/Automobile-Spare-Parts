package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.model.Product
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.Calendar

class UserProductList : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var productAdapter: UserProductAdapter
    private lateinit var etSearch: EditText
    private lateinit var spinnerCat: Spinner
    private lateinit var spinnerModel: Spinner

    private lateinit var tvUsername: TextView
    private lateinit var tvWelcome: TextView
    private lateinit var bottomNav: BottomNavigationView

    private val db = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var fullProductList = mutableListOf<Product>()
    private val categoryMap = mutableMapOf<String, String>()
    private val modelMap = mutableMapOf<String, String>()

    private var selectedCategory = "All Categories"
    private var selectedModel = "All Models"
    private var searchText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_product_list)

        // Initialize UI
        etSearch = findViewById(R.id.et_search_products)
        spinnerCat = findViewById(R.id.spinner_filter_category)
        spinnerModel = findViewById(R.id.spinner_filter_model)
        recyclerView = findViewById(R.id.rec_view_prdt)
        tvUsername = findViewById(R.id.tv_username)
        tvWelcome = findViewById(R.id.tv_welcome_msg)
        bottomNav = findViewById(R.id.bottom_navigation)

        recyclerView.layoutManager = GridLayoutManager(this, 2)
        productAdapter = UserProductAdapter(mutableListOf())
        recyclerView.adapter = productAdapter

        setGreeting()
        loadUserData()
        loadMetadata()
        setupListeners()
        setupBottomNavigation()
    }

    // FIX: Ensures Home is highlighted when returning from Profile/Cart/Orders
    override fun onResume() {
        super.onResume()
        bottomNav.selectedItemId = R.id.nav_home
    }

    private fun setupBottomNavigation() {
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            // FIX: currentTabId must match Home for this activity
            val currentTabId = R.id.nav_home

            if (item.itemId == currentTabId) {
                return@setOnItemSelectedListener true
            }

            val intent = when (item.itemId) {
                R.id.nav_home -> null // Already here
                R.id.nav_orders -> Intent(this, UserOrderList::class.java)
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

    private fun loadUserData() {
        val uid = auth.currentUser?.uid ?: return
        db.getReference("users").child(uid).child("uname").get()
            .addOnSuccessListener { snapshot ->
                val name = snapshot.value?.toString() ?: "User"
                tvUsername.text = name.replaceFirstChar { it.uppercase() }
            }
    }

    private fun setGreeting() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 0..11 -> "Good Morning,"
            in 12..15 -> "Good Afternoon,"
            in 16..20 -> "Good Evening,"
            else -> "Welcome,"
        }
        tvWelcome.text = greeting
    }

    private fun loadMetadata() {
        db.getReference("categories").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val catList = mutableListOf("All Categories")
                categoryMap.clear()
                snapshot.children.forEach {
                    val id = it.key!!
                    val name = it.child("cname").value.toString()
                    categoryMap[id] = name
                    catList.add(name)
                }
                setupSpinner(spinnerCat, catList) { selectedCategory = it; applyFilters() }

                db.getReference("models").addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val modelList = mutableListOf("All Models")
                        modelMap.clear()
                        snapshot.children.forEach {
                            val id = it.key!!
                            val name = it.child("MName").value.toString()
                            modelMap[id] = name
                            modelList.add(name)
                        }
                        setupSpinner(spinnerModel, modelList) { selectedModel = it; applyFilters() }
                        fetchProducts()
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun fetchProducts() {
        db.getReference("products").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                fullProductList.clear()
                for (data in snapshot.children) {
                    val product = data.getValue(Product::class.java)
                    product?.let {
                        it.PId = data.key ?: ""
                        val rawCatId = it.PCategoryId
                        val rawModelId = it.PModelId
                        it.PCategoryId = categoryMap[rawCatId] ?: "Unknown Category"
                        it.PModelId = modelMap[rawModelId] ?: "Unknown Model"
                        fullProductList.add(it)
                    }
                }
                applyFilters()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun applyFilters() {
        val filtered = fullProductList.filter { product ->
            val matchSearch = product.PName.contains(searchText, ignoreCase = true)
            val matchCat = selectedCategory == "All Categories" || product.PCategoryId == selectedCategory
            val matchModel = selectedModel == "All Models" || product.PModelId == selectedModel
            matchSearch && matchCat && matchModel
        }
        productAdapter.updateList(filtered)
    }

    private fun setupSpinner(spinner: Spinner, list: List<String>, onSelected: (String) -> Unit) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                onSelected(list[pos])
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun setupListeners() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                searchText = s.toString()
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        productAdapter.setOnProductClickListener(object : UserProductAdapter.OnProductClickListener {
            override fun onProductClick(product: Product) {
                val intent = Intent(this@UserProductList, ProductDetailActivity::class.java)
                intent.putExtra("PRODUCT_ID", product.PId)
                startActivity(intent)
            }

            override fun onAddToCartClick(product: Product) {
                addToCart(product)
            }
        })
    }

    private fun addToCart(product: Product) {
        val uid = auth.currentUser?.uid ?: return
        val cartItem = mapOf(
            "pId" to product.PId,
            "pName" to product.PName,
            "pPrice" to product.PPrice,
            "pImageUrl" to product.PImageUrl,
            "quantity" to 1
        )
        db.getReference("cart").child(uid).child(product.PId).setValue(cartItem)
            .addOnSuccessListener {
                Toast.makeText(this, "${product.PName} added to cart", Toast.LENGTH_SHORT).show()
            }
    }
}