package com.example.automobilepartsapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.automobilepartsapp.model.Category
import com.google.firebase.database.FirebaseDatabase

class AddCategory : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etDescription: EditText
    private lateinit var addBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_category)

        etName = findViewById(R.id.CName)
        etDescription = findViewById(R.id.CDescription)
        addBtn = findViewById(R.id.btn_add_cat)

        addBtn.setOnClickListener {
            addCategoryToFirebase()
        }
    }

    private fun addCategoryToFirebase() {

        val name = etName.text.toString().trim()
        val description = etDescription.text.toString().trim()

        // ✅ Validation
        if (name.isEmpty()) {
            etName.error = "Enter category name"
            etName.requestFocus()
            return
        }

        if (description.isEmpty()) {
            etDescription.error = "Enter category description"
            etDescription.requestFocus()
            return
        }

        // ✅ Firebase reference
        val dbRef = FirebaseDatabase.getInstance().getReference("categories")

        // 🔑 Auto-generated ID
        val categoryId = dbRef.push().key!!

        val category = Category(
            CId = categoryId,
            CName = name,
            CDescription = description
        )

        // ✅ Save to Firebase
        dbRef.child(categoryId).setValue(category)
            .addOnSuccessListener {
                Toast.makeText(this, "Category added successfully", Toast.LENGTH_SHORT).show()

                // Clear fields
                etName.text.clear()
                etDescription.text.clear()

                // Optional: close activity
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
    }
}
