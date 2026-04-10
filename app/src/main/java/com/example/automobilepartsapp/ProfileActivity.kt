package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvMobile: TextView
    private lateinit var tvAddress: TextView
    private lateinit var btnResetPass: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var bottomNav: BottomNavigationView

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        tvName = findViewById(R.id.tv_profile_name)
        tvEmail = findViewById(R.id.tv_profile_email)
        tvMobile = findViewById(R.id.tv_profile_mobile)
        tvAddress = findViewById(R.id.tv_profile_address)
        btnResetPass = findViewById(R.id.btn_reset_password)
        btnLogout = findViewById(R.id.btn_logout_profile)
        bottomNav = findViewById(R.id.bottom_navigation)

        fetchUserData()
        setupBottomNavigation()

        // --- EDIT LOGIC ---
        findViewById<LinearLayout>(R.id.layout_edit_mobile).setOnClickListener {
            showUpdateDialog("umobNo", "Update Mobile Number", tvMobile.text.toString())
        }

        findViewById<LinearLayout>(R.id.layout_edit_address).setOnClickListener {
            showUpdateDialog("uaddress", "Update Delivery Address", tvAddress.text.toString())
        }

        btnResetPass.setOnClickListener {
            auth.currentUser?.email?.let { showResetPasswordDialog(it) }
        }

        btnLogout.setOnClickListener { showLogoutConfirmDialog() }
    }

    override fun onResume() {
        super.onResume()
        bottomNav.selectedItemId = R.id.nav_profile
    }

    private fun showUpdateDialog(key: String, title: String, currentValue: String) {
        val input = EditText(this)
        input.setText(currentValue)

        val container = FrameLayout(this)
        val params = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        params.setMargins(60, 20, 60, 20)
        input.layoutParams = params
        container.addView(input)

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(container)
            .setPositiveButton("Update") { _, _ ->
                val newValue = input.text.toString().trim()
                if (newValue.isNotEmpty()) updateFirebaseField(key, newValue)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateFirebaseField(key: String, value: String) {
        val uid = auth.currentUser?.uid ?: return
        db.getReference("users").child(uid).child(key).setValue(value)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
                fetchUserData()
            }
    }

    private fun fetchUserData() {
        val uid = auth.currentUser?.uid ?: return
        db.getReference("users").child(uid).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                tvName.text = snapshot.child("uname").value?.toString() ?: "N/A"
                tvEmail.text = snapshot.child("uemail").value?.toString() ?: "N/A"
                tvMobile.text = snapshot.child("umobNo").value?.toString() ?: "N/A"
                tvAddress.text = snapshot.child("uaddress").value?.toString() ?: "N/A"
            }
        }
    }

    private fun setupBottomNavigation() {
        bottomNav.selectedItemId = R.id.nav_profile
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_profile) return@setOnItemSelectedListener true
            val intent = when (item.itemId) {
                R.id.nav_home -> Intent(this, UserProductList::class.java)
                R.id.nav_orders -> Intent(this, UserOrderList::class.java)
                R.id.nav_cart -> Intent(this, UserCartListActivity::class.java)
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

    private fun showResetPasswordDialog(email: String) {
        AlertDialog.Builder(this).setTitle("Reset Password")
            .setMessage("Send reset link to $email?").setPositiveButton("Send") { _, _ ->
                auth.sendPasswordResetEmail(email).addOnSuccessListener {
                    Toast.makeText(this, "Link sent!", Toast.LENGTH_SHORT).show()
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showLogoutConfirmDialog() {
        AlertDialog.Builder(this).setTitle("Logout").setMessage("Are you sure?")
            .setPositiveButton("Logout") { _, _ ->
                auth.signOut()
                startActivity(Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            }.setNegativeButton("Cancel", null).show()
    }
}