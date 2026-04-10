package com.example.automobilepartsapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.automobilepartsapp.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class UserRegistration : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_registration)

        auth = FirebaseAuth.getInstance()

        val name = findViewById<EditText>(R.id.edtxt_user_reg_uname)
        val mob = findViewById<EditText>(R.id.edtxt_user_reg_umobno)
        val address = findViewById<EditText>(R.id.edtxt_user_reg_uaddress)
        val email = findViewById<EditText>(R.id.edtxt_user_reg_uemail)
        val pass = findViewById<EditText>(R.id.edtxt_user_reg_upass)
        val btn = findViewById<Button>(R.id.btn_user_reg)

        btn.setOnClickListener {

            val uName = name.text.toString().trim()
            val uMob = mob.text.toString().trim()
            val uAddress = address.text.toString().trim()
            val uEmail = email.text.toString().trim()
            val uPass = pass.text.toString().trim()

            if (uName.isEmpty() || uMob.isEmpty() || uAddress.isEmpty()
                || uEmail.isEmpty() || uPass.isEmpty()
            ) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 🔹 Create user in Firebase Auth
            auth.createUserWithEmailAndPassword(uEmail, uPass)
                .addOnSuccessListener {

                    val firebaseUser = auth.currentUser
                    val uid = firebaseUser!!.uid

                    // 🔹 Send verification email
                    firebaseUser.sendEmailVerification()

                    // 🔹 Create User object with REAL data
                    val userObj = User(
                        UId = uid,
                        UName = uName,
                        UMobNo = uMob,
                        UAddress = uAddress,
                        UEmail = uEmail,
                        UPass = uPass,
                        role = "user"
                    )

                    // 🔹 Save user info in Realtime Database
                    FirebaseDatabase.getInstance()
                        .getReference("users")
                        .child(uid)
                        .setValue(userObj)
                        .addOnSuccessListener {

                            Toast.makeText(
                                this,
                                "Registered successfully. Verify email before login.",
                                Toast.LENGTH_LONG
                            ).show()

                            auth.signOut()
                            finish()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                }
        }
    }
}