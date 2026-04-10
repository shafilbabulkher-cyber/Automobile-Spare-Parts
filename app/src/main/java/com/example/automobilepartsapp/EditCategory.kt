package com.example.automobilepartsapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class EditCategory : AppCompatActivity() {

    private lateinit var edtName: EditText
    private lateinit var edtDesc: EditText
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button

    private lateinit var cId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_category)

        // 🔹 Views
        edtName = findViewById(R.id.update_CName)
        edtDesc = findViewById(R.id.update_CDescription)
        btnUpdate = findViewById(R.id.btn_update_cat)
        btnDelete = findViewById(R.id.btn_delete_cat)

        // 🔹 Get data from Intent
        cId = intent.getStringExtra("CId") ?: ""
        val cName = intent.getStringExtra("CName") ?: ""
        val cDesc = intent.getStringExtra("CDescription") ?: ""

        if (cId.isEmpty()) {
            Toast.makeText(this, "Invalid category", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 🔹 Prefill EditTexts
        edtName.setText(cName)
        edtDesc.setText(cDesc)

        val dbRef = FirebaseDatabase.getInstance()
            .getReference("categories")
            .child(cId)

        // ================= UPDATE CATEGORY =================
        btnUpdate.setOnClickListener {

            val updatedName = edtName.text.toString().trim()
            val updatedDesc = edtDesc.text.toString().trim()

            if (updatedName.isEmpty() || updatedDesc.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updates = HashMap<String, Any>()
            updates["CName"] = updatedName
            updates["CDescription"] = updatedDesc

            dbRef.updateChildren(updates)
                .addOnSuccessListener {
                    Toast.makeText(this, "Category updated", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                }
        }

        // ================= DELETE CATEGORY =================
        btnDelete.setOnClickListener {

            dbRef.removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                }
        }
    }
}
