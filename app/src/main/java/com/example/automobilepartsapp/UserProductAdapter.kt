package com.example.automobilepartsapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.automobilepartsapp.model.Product

class UserProductAdapter(private var productList: List<Product>) :
    RecyclerView.Adapter<UserProductAdapter.UserViewHolder>() {

    interface OnProductClickListener {
        fun onProductClick(product: Product)
        fun onAddToCartClick(product: Product)
    }

    private var listener: OnProductClickListener? = null

    fun setOnProductClickListener(listener: OnProductClickListener) {
        this.listener = listener
    }

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivProductImage: ImageView = itemView.findViewById(R.id.ivProductImage)
        val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvProductModel: TextView = itemView.findViewById(R.id.tvProductModel)
        val tvProductPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val tvCategoryBadge: TextView = itemView.findViewById(R.id.tvCategoryBadge)
        val btnAddToCart: ImageButton = itemView.findViewById(R.id.btnAddToCart)
        val tvOutOfStockOverlay: TextView = itemView.findViewById(R.id.tvOutOfStockOverlay)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_product, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val product = productList[position]

        // --- STOCK LOGIC (FIXED) ---
        // Convert Any? to String, then to Int safely
        val qty = product.PQuantity?.toString()?.toIntOrNull() ?: 0

        if (qty <= 0) {
            holder.tvOutOfStockOverlay.visibility = View.VISIBLE
            holder.btnAddToCart.visibility = View.GONE
            holder.itemView.isEnabled = false
            holder.itemView.alpha = 0.6f
        } else {
            holder.tvOutOfStockOverlay.visibility = View.GONE
            holder.btnAddToCart.visibility = View.VISIBLE
            holder.itemView.isEnabled = true
            holder.itemView.alpha = 1.0f
        }

        // --- DATA BINDING ---
        holder.tvProductName.text = product.PName
        holder.tvProductModel.text = "Model: ${product.PModelId}"
        holder.tvCategoryBadge.text = product.PCategoryId

        // FIX: Safe price display
        holder.tvProductPrice.text = "₹${product.PPrice?.toString() ?: "0"}"

        Glide.with(holder.itemView.context)
            .load(product.PImageUrl)
            .placeholder(R.drawable.img_product)
            .error(R.drawable.img_product)
            .into(holder.ivProductImage)

        holder.itemView.setOnClickListener {
            listener?.onProductClick(product)
        }

        holder.btnAddToCart.setOnClickListener {
            listener?.onAddToCartClick(product)
        }
    }

    override fun getItemCount(): Int = productList.size

    fun updateList(newList: List<Product>) {
        this.productList = newList
        notifyDataSetChanged()
    }
}