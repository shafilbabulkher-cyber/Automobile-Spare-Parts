package com.example.automobilepartsapp.model

data class CartItem(
    var pId: String = "",
    var pName: String = "",
    var pPrice: Any? = null,
    var pImageUrl: String = "",
    var quantity: Int = 1
)