package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class UserDashboard : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var tvUsername: TextView
    private lateinit var tvWelcome: TextView
    private lateinit var logoutBtn: Button

    private lateinit var cardProducts: CardView
    private lateinit var cardSearch: CardView

    // Bottom Navigation View
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_dashboard)

        auth = FirebaseAuth.getInstance()

        // 1. Initialize Views (Keeping your original IDs)
        tvUsername = findViewById(R.id.tv_username)
        tvWelcome = findViewById(R.id.tv_welcome_msg)
        logoutBtn = findViewById(R.id.btn_logout)
        cardProducts = findViewById(R.id.card_products)
        cardSearch = findViewById(R.id.card_search)

        // Initialize the new Bottom Navigation
        bottomNav = findViewById(R.id.bottom_navigation)

        val currentUser = auth.currentUser
        if (currentUser == null) {
            goToLogin()
            return
        }

        // Set dynamic greeting
        setGreeting()

        // Load User Name from Firebase
        loadUserName(currentUser.uid)

        // ================= BOTTOM NAV LOGIC (AMAZON STYLE) =================
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on Home
                    true
                }
                R.id.nav_orders -> {
                    startActivity(Intent(this, UserOrderList::class.java))
                    true
                }
                R.id.nav_cart -> {
                    startActivity(Intent(this, UserCartListActivity::class.java))
                    true
                }
//                R.id.nav_profile -> {
//                    startActivity(Intent(this, ProfileActivity::class.java))
//                    true
//                }
                else -> false
            }
        }

        // ================= CLICK LISTENERS (MAIN CARDS) =================

        cardSearch.setOnClickListener {
            val intent = Intent(this, UserProductList::class.java)
            intent.putExtra("ACTION", "SEARCH")
            startActivity(intent)
        }

        cardProducts.setOnClickListener {
            val intent = Intent(this, UserProductList::class.java)
            startActivity(intent)
            Toast.makeText(this, "Fetching Spare Parts ...", Toast.LENGTH_SHORT).show()
        }

        // Logout Logic
        logoutBtn.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            goToLogin()
        }
    }

    private fun loadUserName(uid: String) {
        FirebaseDatabase.getInstance()
            .getReference("users")
            .child(uid)
            .child("uname")
            .get()
            .addOnSuccessListener { snapshot ->
                val name = snapshot.value?.toString() ?: "User"
                tvUsername.text = name.replaceFirstChar { it.uppercase() }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load user info", Toast.LENGTH_SHORT).show()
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

    private fun goToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}