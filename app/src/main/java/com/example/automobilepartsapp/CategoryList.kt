package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.adapter.CategoryAdapter
import com.example.automobilepartsapp.model.Category
import com.google.firebase.database.*

class CategoryList : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var addCategoryBtn: FloatingActionButton
    private lateinit var categoryList: ArrayList<Category>
    private lateinit var adapter: CategoryAdapter
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category_list)

        recyclerView = findViewById(R.id.rec_view_cat)
        addCategoryBtn = findViewById(R.id.cat_add_btn)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)

        categoryList = arrayListOf()
        adapter = CategoryAdapter(categoryList)
        recyclerView.adapter = adapter

        dbRef = FirebaseDatabase.getInstance().getReference("categories")

        fetchCategories()

        // ➕ Add Category
        addCategoryBtn.setOnClickListener {
            startActivity(Intent(this, AddCategory::class.java))
        }
    }

    private fun fetchCategories() {

        dbRef.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                categoryList.clear()

                for (catSnap in snapshot.children) {
                    val category = catSnap.getValue(Category::class.java)
                    if (category != null) {
                        categoryList.add(category)
                    }
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                // Optional: show toast/log
            }
        })
    }
}
