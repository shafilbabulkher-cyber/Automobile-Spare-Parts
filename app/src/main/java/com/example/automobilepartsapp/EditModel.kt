package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class EditModel : AppCompatActivity() {

    private lateinit var updateMNameEt: EditText
    private lateinit var updateBtn: Button
    private lateinit var deleteBtn: Button

    private var modelId: String? = null
    private var currentName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_model)

        // Initialize views
        updateMNameEt = findViewById(R.id.update_MName)
        updateBtn = findViewById(R.id.btn_update_model)
        deleteBtn = findViewById(R.id.btn_delete_model)

        // Get data from intent
        modelId = intent.getStringExtra("MId")
        currentName = intent.getStringExtra("MName")

        // Populate EditText
        updateMNameEt.setText(currentName)

        val dbRef = FirebaseDatabase.getInstance().getReference("models")

        // ================= UPDATE MODEL =================
        updateBtn.setOnClickListener {
            val newName = updateMNameEt.text.toString().trim()

            if (newName.isEmpty()) {
                Toast.makeText(this, "Enter model name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            modelId?.let { id ->
                val updateMap = mapOf("MName" to newName)
                dbRef.child(id).updateChildren(updateMap)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Model updated successfully", Toast.LENGTH_SHORT).show()

                        // Redirect to ModelList
                        val intent = Intent(this, ModelList::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        // ================= DELETE MODEL =================
        deleteBtn.setOnClickListener {
            modelId?.let { id ->
                dbRef.child(id).removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Model deleted successfully", Toast.LENGTH_SHORT).show()
                        // Redirect to ModelList
                        val intent = Intent(this, ModelList::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Delete failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
