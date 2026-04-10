package com.example.automobilepartsapp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.automobilepartsapp.EditProduct
import com.example.automobilepartsapp.R
import com.example.automobilepartsapp.model.Product

class ProductAdapter(
    private var productList: List<Product>
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProduct: ImageView = itemView.findViewById(R.id.imgProduct)
        val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvProductDescription: TextView = itemView.findViewById(R.id.tvProductDescription)
        val tvProductPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val tvProductQuantity: TextView = itemView.findViewById(R.id.tvProductStock)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.single_product_row, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]

        // 1. Bind text data to the UI safely
        holder.tvProductName.text = product.PName
        holder.tvProductDescription.text = product.PDescription

        // Convert Any? to String for display
        holder.tvProductPrice.text = "₹${product.PPrice?.toString() ?: "0"}"
        holder.tvProductQuantity.text = "Stock: ${product.PQuantity?.toString() ?: "0"}"

        // 2. Load product image using Glide
        if (product.PImageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(product.PImageUrl)
                .placeholder(R.drawable.ic_placeholder)
                .into(holder.imgProduct)
        } else {
            holder.imgProduct.setImageResource(R.drawable.ic_placeholder)
        }

        // 3. Click Listener to go to EditProduct Activity
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EditProduct::class.java)

            // FIX: Explicitly call .toString() on Any? fields
            intent.putExtra("PId", product.PId)
            intent.putExtra("PName", product.PName)
            intent.putExtra("PDescription", product.PDescription)
            intent.putExtra("PPrice", product.PPrice?.toString())
            intent.putExtra("PQuantity", product.PQuantity?.toString())
            intent.putExtra("PImageUrl", product.PImageUrl)
            intent.putExtra("PCategoryId", product.PCategoryId)
            intent.putExtra("PModelId", product.PModelId)

            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = productList.size

    // Helper function to refresh list if needed
    fun updateList(newList: List<Product>) {
        this.productList = newList
        notifyDataSetChanged()
    }
}