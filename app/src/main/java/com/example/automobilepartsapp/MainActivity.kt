package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.automobilepartsapp.model.User
import com.firebase.ui.auth.AuthUI
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val RC_SIGN_IN = 123

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        // ================= CHECK IF USER ALREADY LOGGED IN =================
        val currentUser = auth.currentUser
        if (currentUser != null) {
            redirectBasedOnRole(currentUser.uid)
            return // Exit onCreate, don't show login screen
        }

        val email = findViewById<EditText>(R.id.edtxt_user_log_email)
        val pass = findViewById<EditText>(R.id.edtxt_user_log_pass)
        val loginBtn = findViewById<Button>(R.id.btn_user_log)
        val register = findViewById<TextView>(R.id.tv_register)
        val forgot = findViewById<TextView>(R.id.tv_forgot_password)
        val googleBtn = findViewById<Button>(R.id.btn_google)

        // ================= EMAIL LOGIN =================
        loginBtn.setOnClickListener {
            val em = email.text.toString().trim()
            val ps = pass.text.toString().trim()

            if (em.isEmpty() || ps.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(em, ps)
                .addOnSuccessListener {
                    val user = auth.currentUser

                    if (user != null && user.isEmailVerified) {
                        redirectBasedOnRole(user.uid)
                    } else {
                        auth.signOut()
                        Toast.makeText(this, "Please verify your email first", Toast.LENGTH_LONG).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                }
        }

        // ================= REGISTER =================
        register.setOnClickListener {
            startActivity(Intent(this, UserRegistration::class.java))
        }

        // ================= FORGOT PASSWORD =================
        forgot.setOnClickListener {
            val em = email.text.toString().trim()
            if (em.isEmpty()) {
                Toast.makeText(this, "Enter email first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.sendPasswordResetEmail(em)
                .addOnSuccessListener { Toast.makeText(this, "Reset link sent", Toast.LENGTH_SHORT).show() }
                .addOnFailureListener { Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show() }
        }

        // ================= GOOGLE LOGIN (FIREBASEUI) =================
        googleBtn.setOnClickListener {
            // We define the provider specifically
            val providers = arrayListOf(
                AuthUI.IdpConfig.GoogleBuilder().build()
            )

            // Build the intent to bypass the extra screen and force the picker
            val signInIntent = AuthUI.getInstance()
                .createSignInIntentBuilder()
                .setAvailableProviders(providers)
                .setIsSmartLockEnabled(false)
                .setAlwaysShowSignInMethodScreen(false)
                .setTheme(R.style.Theme_AutomobilePartsApp) // Optional: keeps your app theme
                .build()

            startActivityForResult(signInIntent, RC_SIGN_IN)
        }
    }

    // ================= GOOGLE RESULT =================
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN && resultCode == RESULT_OK) {
            val firebaseUser = FirebaseAuth.getInstance().currentUser!!
            val uid = firebaseUser.uid

            val userObj = User(
                UId = uid,
                UName = firebaseUser.displayName ?: "",
                UMobNo = "",
                UAddress = "",
                UEmail = firebaseUser.email ?: "",
                UPass = "",
                role = "user"
            )

            val userRef = FirebaseDatabase.getInstance().getReference("users").child(uid)

            userRef.get().addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    userRef.setValue(userObj)
                }
                redirectBasedOnRole(uid)
            }
        }
    }

    // ================= ROLE CHECK & REDIRECT =================
    private fun redirectBasedOnRole(uid: String) {
        FirebaseDatabase.getInstance()
            .getReference("users")
            .child(uid)
            .child("role")
            .get()
            .addOnSuccessListener { snapshot ->
                when (snapshot.value.toString()) {
                    "admin" -> {
                        startActivity(Intent(this, AdminDashboard::class.java))
                        finish()
                    }
                    else -> {
                        startActivity(Intent(this, UserProductList::class.java))
                        finish()
                    }
                }
            }
    }
}
