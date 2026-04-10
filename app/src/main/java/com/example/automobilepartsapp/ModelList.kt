package com.example.automobilepartsapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.adapter.ModelAdapter
import com.example.automobilepartsapp.model.Model
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.*

class ModelList : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var addModelBtn: FloatingActionButton
    private lateinit var modelList: ArrayList<Model>
    private lateinit var adapter: ModelAdapter
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_model_list)

        recyclerView = findViewById(R.id.rec_view_mdl)
        addModelBtn = findViewById(R.id.mdl_add_btn)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)

        modelList = ArrayList()
        adapter = ModelAdapter(modelList)
        recyclerView.adapter = adapter

        dbRef = FirebaseDatabase.getInstance().getReference("models")

        fetchModels()

        // ➕ ADD MODEL BUTTON
        addModelBtn.setOnClickListener {
            startActivity(Intent(this, AddModel::class.java))
        }
    }

    private fun fetchModels() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                modelList.clear()
                for (modelSnap in snapshot.children) {
                    val model = modelSnap.getValue(Model::class.java)
                    if (model != null) {
                        modelList.add(model)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
