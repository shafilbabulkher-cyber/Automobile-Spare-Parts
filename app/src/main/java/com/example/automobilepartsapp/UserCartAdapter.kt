package com.example.automobilepartsapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.automobilepartsapp.OrderDetailActivity
import com.example.automobilepartsapp.R
import com.example.automobilepartsapp.model.CartItem
import com.google.firebase.database.FirebaseDatabase

class UserCartAdapter(
    private var cartList: List<CartItem>,
    private val onRemoveClick: (CartItem) -> Unit,
    private val onUpdateQty: (CartItem, Int) -> Unit
) : RecyclerView.Adapter<UserCartAdapter.CartViewHolder>() {

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProduct: ImageView = view.findViewById(R.id.ivCartProduct)
        val tvName: TextView = view.findViewById(R.id.tvCartName)
        val tvPrice: TextView = view.findViewById(R.id.tvCartPrice)
        val tvQty: TextView = view.findViewById(R.id.tvCartQuantity)
        val btnPlus: TextView = view.findViewById(R.id.btnPlus)
        val btnMinus: TextView = view.findViewById(R.id.btnMinus)
        val btnRemove: ImageButton = view.findViewById(R.id.btnRemoveItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartList[position]
        val context = holder.itemView.context

        holder.tvName.text = item.pName
        holder.tvPrice.text = "₹${item.pPrice}"
        holder.tvQty.text = item.quantity.toString()

        Glide.with(context)
            .load(item.pImageUrl)
            .placeholder(R.drawable.img_product)
            .into(holder.ivProduct)

        // --- HIDE EDIT BUTTONS IN ORDER DETAIL SCREEN ---
        if (context is OrderDetailActivity) {
            holder.btnPlus.visibility = View.GONE
            holder.btnMinus.visibility = View.GONE
            holder.btnRemove.visibility = View.GONE
        } else {
            holder.btnPlus.visibility = View.VISIBLE
            holder.btnMinus.visibility = View.VISIBLE
            holder.btnRemove.visibility = View.VISIBLE

            // --- LIVE STOCK FETCH (Only needed in Cart, not History) ---
            val productRef = FirebaseDatabase.getInstance().getReference("products").child(item.pId)
            productRef.get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val stockFromTable = snapshot.child("PQuantity").value?.toString()?.toIntOrNull() ?: 0

                    if (item.quantity >= stockFromTable) {
                        holder.btnPlus.isEnabled = false
                        holder.btnPlus.alpha = 0.3f
                    } else {
                        holder.btnPlus.isEnabled = true
                        holder.btnPlus.alpha = 1.0f
                    }

                    holder.btnPlus.setOnClickListener {
                        if (item.quantity < stockFromTable) {
                            onUpdateQty(item, item.quantity + 1)
                        } else {
                            Toast.makeText(context, "Max stock reached: $stockFromTable", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            // --- MINUS BUTTON LOGIC ---
            if (item.quantity <= 1) {
                holder.btnMinus.alpha = 0.3f
                holder.btnMinus.isEnabled = false
            } else {
                holder.btnMinus.alpha = 1.0f
                holder.btnMinus.isEnabled = true
            }

            holder.btnMinus.setOnClickListener {
                if (item.quantity > 1) {
                    onUpdateQty(item, item.quantity - 1)
                }
            }

            holder.btnRemove.setOnClickListener { onRemoveClick(item) }
        }
    }

    override fun getItemCount() = cartList.size

    fun updateList(newList: List<CartItem>) {
        this.cartList = newList
        notifyDataSetChanged()
    }
}