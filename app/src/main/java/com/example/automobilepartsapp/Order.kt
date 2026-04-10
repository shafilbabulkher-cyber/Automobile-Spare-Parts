package com.example.automobilepartsapp.model

data class Order(
    var orderId: String = "",
    var userId: String = "",
    var userName: String = "",
    var address: String = "",
    var totalAmount: String = "0", // Total bill for the whole order
    var paymentMethod: String = "",
    var paymentStatus: String = "Pending",
    var status: String = "Placed",
    var date: Long = 0
)