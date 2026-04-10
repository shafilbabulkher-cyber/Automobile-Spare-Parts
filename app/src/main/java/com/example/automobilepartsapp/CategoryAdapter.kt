package com.example.automobilepartsapp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.R
import com.example.automobilepartsapp.model.Category
import com.example.automobilepartsapp.EditCategory

class CategoryAdapter(
    private val categoryList: List<Category>
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
        val tvCategoryDescription: TextView =
            itemView.findViewById(R.id.tvCategoryDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.single_category_row, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categoryList[position]

        // Bind data
        holder.tvCategoryName.text = category.CName
        holder.tvCategoryDescription.text = category.CDescription

        // Click listener
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EditCategory::class.java)

            // Pass category data
            intent.putExtra("CId", category.CId)
            intent.putExtra("CName", category.CName)
            intent.putExtra("CDescription", category.CDescription)

            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = categoryList.size
}
