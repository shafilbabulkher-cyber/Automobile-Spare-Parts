package com.example.automobilepartsapp.model

data class Product(
    var PId: String = "",
    var PName: String = "",
    var PDescription: String = "",
    var PPrice: Any? = null,    // Changed to Any? to handle Long/String
    var PQuantity: Any? = null, // Changed to Any? to handle Long/String
    var PImageUrl: String = "",
    var PCategoryId: String = "",
    var PModelId: String = ""
)