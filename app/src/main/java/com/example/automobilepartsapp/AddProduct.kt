package com.example.automobilepartsapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import java.util.*

class AddProduct : AppCompatActivity() {

    private lateinit var prdtNameEt: EditText
    private lateinit var prdtDescEt: EditText
    private lateinit var prdtPriceEt: EditText
    private lateinit var prdtQtyEt: EditText
    private lateinit var prdtImageUrlEt: EditText
    private lateinit var spinCat: Spinner
    private lateinit var spinMdl: Spinner
    private lateinit var btnAddPrdt: Button

    private val categoryList = ArrayList<String>()
    private val categoryIdList = ArrayList<String>()

    private val modelList = ArrayList<String>()
    private val modelIdList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        // Initialize views
        prdtNameEt = findViewById(R.id.edtxt_prdt_name)
        prdtDescEt = findViewById(R.id.edtxt_prdt_description)
        prdtPriceEt = findViewById(R.id.edtxt_prdt_price)
        prdtQtyEt = findViewById(R.id.edtxt_prdt_quantity)
        prdtImageUrlEt = findViewById(R.id.edtxt_prdt_image_url)
        spinCat = findViewById(R.id.spin_cat)
        spinMdl = findViewById(R.id.spin_mdl)
        btnAddPrdt = findViewById(R.id.btn_add_prdt)

        // Load categories and models
        loadCategories()
        loadModels()

        // Add product
        btnAddPrdt.setOnClickListener {
            addProduct()
        }
    }

    private fun loadCategories() {
        val dbRef = FirebaseDatabase.getInstance().getReference("categories")
        dbRef.get().addOnSuccessListener { snapshot ->
            categoryList.clear()
            categoryIdList.clear()
            for (catSnap in snapshot.children) {
                val cid = catSnap.key ?: ""
                val cname = catSnap.child("cname").value.toString()
                categoryList.add(cname)
                categoryIdList.add(cid)
            }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categoryList)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinCat.adapter = adapter
        }
    }

    private fun loadModels() {
        val dbRef = FirebaseDatabase.getInstance().getReference("models")
        dbRef.get().addOnSuccessListener { snapshot ->
            modelList.clear()
            modelIdList.clear()
            for (mdlSnap in snapshot.children) {
                val id = mdlSnap.key ?: ""
                val name = mdlSnap.child("MName").value.toString()
                modelList.add(name)
                modelIdList.add(id)
            }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, modelList)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinMdl.adapter = adapter
        }
    }

    private fun addProduct() {
        val name = prdtNameEt.text.toString().trim()
        val desc = prdtDescEt.text.toString().trim()
        val price = prdtPriceEt.text.toString().trim()
        val qty = prdtQtyEt.text.toString().trim()
        val imageUrl = prdtImageUrlEt.text.toString().trim()
        val catPos = spinCat.selectedItemPosition
        val mdlPos = spinMdl.selectedItemPosition

        if (name.isEmpty() || desc.isEmpty() || price.isEmpty() || qty.isEmpty() || imageUrl.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val categoryId = if (catPos >= 0) categoryIdList[catPos] else ""
        val modelId = if (mdlPos >= 0) modelIdList[mdlPos] else ""

        val prdtId = FirebaseDatabase.getInstance().getReference("products").push().key ?: UUID.randomUUID().toString()

        val prdtObj = mapOf(
            "PId" to prdtId,
            "PName" to name,
            "PDescription" to desc,
            "PCategoryId" to categoryId,
            "PModelId" to modelId,
            "PPrice" to price,
            "PQuantity" to qty,
            "PImageUrl" to imageUrl
        )

        FirebaseDatabase.getInstance().getReference("products")
            .child(prdtId)
            .setValue(prdtObj)
            .addOnSuccessListener {
                Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show()
                clearForm()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to add product: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun clearForm() {
        prdtNameEt.text.clear()
        prdtDescEt.text.clear()
        prdtPriceEt.text.clear()
        prdtQtyEt.text.clear()
        prdtImageUrlEt.text.clear()
        spinCat.setSelection(0)
        spinMdl.setSelection(0)
    }
}
