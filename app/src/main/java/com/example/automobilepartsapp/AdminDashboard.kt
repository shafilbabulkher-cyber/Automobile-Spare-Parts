package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth

class AdminDashboard : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var btnLogout: ImageButton
    private lateinit var cardCategory: CardView
    private lateinit var cardProduct: CardView
    private lateinit var cardModel: CardView
    private lateinit var cardOrder: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Initialize views
        btnLogout = findViewById(R.id.btn_logout)
        cardCategory = findViewById(R.id.card_category)
        cardProduct = findViewById(R.id.card_product)
        cardModel = findViewById(R.id.card_model)
        cardOrder = findViewById(R.id.card_order)

        // Logout functionality
        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Card click listeners
        cardCategory.setOnClickListener {
            val intent = Intent(this, CategoryList::class.java)
            startActivity(intent)
        }

        cardProduct.setOnClickListener {
            val intent = Intent(this, ProductList::class.java)
            startActivity(intent)
        }

        cardModel.setOnClickListener {
            val intent = Intent(this, ModelList::class.java)
            startActivity(intent)
        }

        cardOrder.setOnClickListener {
            val intent = Intent(this, AdminOrderList::class.java)
            startActivity(intent)
        }
    }
}
