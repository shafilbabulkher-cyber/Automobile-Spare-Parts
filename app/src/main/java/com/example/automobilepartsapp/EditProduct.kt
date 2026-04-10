package com.example.automobilepartsapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class EditProduct : AppCompatActivity() {

    private lateinit var edName: EditText
    private lateinit var edDesc: EditText
    private lateinit var edPrice: EditText
    private lateinit var edQty: EditText
    private lateinit var edUrl: EditText
    private lateinit var spinCat: Spinner
    private lateinit var spinMdl: Spinner
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button

    private var productId: String? = null
    private var currentCatId: String? = null
    private var currentMdlId: String? = null

    // Lists to store IDs so we can update them in the product table
    private val categoryIds = mutableListOf<String>()
    private val modelIds = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_product)

        // 1. Initialize Views
        edName = findViewById(R.id.edtxt_prdt_name)
        edUrl = findViewById(R.id.edtxt_prdt_image_url)
        edDesc = findViewById(R.id.edtxt_prdt_description)
        edPrice = findViewById(R.id.edtxt_prdt_price)
        edQty = findViewById(R.id.edtxt_prdt_quantity)
        spinCat = findViewById(R.id.spin_cat)
        spinMdl = findViewById(R.id.spin_mdl)
        btnUpdate = findViewById(R.id.btn_update_prdt)
        btnDelete = findViewById(R.id.btn_delete_prdt)

        // 2. Get Data from Intent
        productId = intent.getStringExtra("PId")
        edName.setText(intent.getStringExtra("PName"))
        edDesc.setText(intent.getStringExtra("PDescription"))
        edPrice.setText(intent.getStringExtra("PPrice"))
        edQty.setText(intent.getStringExtra("PQuantity"))
        edUrl.setText(intent.getStringExtra("PImageUrl"))

        currentCatId = intent.getStringExtra("PCategoryId")
        currentMdlId = intent.getStringExtra("PModelId")

        // 3. Load Dropdowns
        loadCategories()
        loadModels()

        // 4. Update Button
        btnUpdate.setOnClickListener {
            updateProduct()
        }

        // 5. Delete Button
        btnDelete.setOnClickListener {
            deleteProduct()
        }
    }

    private fun loadCategories() {
        val dbRef = FirebaseDatabase.getInstance().getReference("categories")
        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val categoryNames = mutableListOf<String>()
                categoryIds.clear() // Clear to avoid duplicates
                var selectionIndex = 0
                var count = 0

                for (data in snapshot.children) {
                    val name = data.child("cname").value?.toString() ?: "Unknown"
                    val id = data.child("cid").value?.toString() ?: ""

                    categoryNames.add(name)
                    categoryIds.add(id)

                    if (id == currentCatId) { selectionIndex = count }
                    count++
                }

                val adapter = ArrayAdapter(this@EditProduct, android.R.layout.simple_spinner_item, categoryNames)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinCat.adapter = adapter
                spinCat.setSelection(selectionIndex)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun loadModels() {
        val dbRef = FirebaseDatabase.getInstance().getReference("models")
        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val modelNames = mutableListOf<String>()
                modelIds.clear()
                var selectionIndex = 0
                var count = 0

                for (data in snapshot.children) {
                    val name = data.child("MName").value?.toString() ?: "Unknown"
                    val id = data.child("MId").value?.toString() ?: ""

                    modelNames.add(name)
                    modelIds.add(id)

                    if (id == currentMdlId) { selectionIndex = count }
                    count++
                }

                val adapter = ArrayAdapter(this@EditProduct, android.R.layout.simple_spinner_item, modelNames)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinMdl.adapter = adapter
                spinMdl.setSelection(selectionIndex)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updateProduct() {
        if (productId == null) return

        // Get the IDs from the selected positions in the spinners
        val selectedCatId = if (categoryIds.isNotEmpty()) categoryIds[spinCat.selectedItemPosition] else currentCatId
        val selectedMdlId = if (modelIds.isNotEmpty()) modelIds[spinMdl.selectedItemPosition] else currentMdlId

        val updateMap = HashMap<String, Any>()
        updateMap["PName"] = edName.text.toString()
        updateMap["PDescription"] = edDesc.text.toString()
        updateMap["PPrice"] = edPrice.text.toString()
        updateMap["PQuantity"] = edQty.text.toString()
        updateMap["PImageUrl"] = edUrl.text.toString()

        // Updating the Category and Model links
        updateMap["PCategoryId"] = selectedCatId ?: ""
        updateMap["PModelId"] = selectedMdlId ?: ""

        FirebaseDatabase.getInstance().getReference("products")
            .child(productId!!)
            .updateChildren(updateMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Product Updated", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun deleteProduct() {
        productId?.let {
            FirebaseDatabase.getInstance().getReference("products")
                .child(it)
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Product Deleted", Toast.LENGTH_SHORT).show()
                    finish()
                }
        }
    }
}