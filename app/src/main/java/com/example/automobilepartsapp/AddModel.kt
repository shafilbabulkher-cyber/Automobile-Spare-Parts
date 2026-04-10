package com.example.automobilepartsapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class AddModel : AppCompatActivity() {

    private lateinit var modelNameEt: EditText
    private lateinit var addModelBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_model)

        // Initialize views
        modelNameEt = findViewById(R.id.MName)
        addModelBtn = findViewById(R.id.btn_add_model)

        addModelBtn.setOnClickListener {
            val modelName = modelNameEt.text.toString().trim()

            // Validate input
            if (modelName.isEmpty()) {
                Toast.makeText(this, "Enter model name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Reference to "models" in Realtime Database
            val dbRef = FirebaseDatabase.getInstance().getReference("models")

            // Generate unique ID for model
            val modelId = dbRef.push().key

            if (modelId != null) {
                val modelObj = mapOf(
                    "MId" to modelId,
                    "MName" to modelName
                )

                dbRef.child(modelId).setValue(modelObj)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Model added successfully", Toast.LENGTH_SHORT).show()
                        modelNameEt.text.clear()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Failed to generate ID", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
