package com.example.automobilepartsapp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automobilepartsapp.R
import com.example.automobilepartsapp.model.Model
import com.example.automobilepartsapp.EditModel

class ModelAdapter(
    private val modelList: List<Model>
) : RecyclerView.Adapter<ModelAdapter.ModelViewHolder>() {

    class ModelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvModelName: TextView = itemView.findViewById(R.id.tvModelName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ModelViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.single_model_row, parent, false)
        return ModelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ModelViewHolder, position: Int) {
        val model = modelList[position]

        // Bind model name to TextView
        holder.tvModelName.text = model.MName

        // Click listener → EditModel.kt
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EditModel::class.java)

            // Pass model data
            intent.putExtra("MId", model.MId)
            intent.putExtra("MName", model.MName)

            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = modelList.size
}
