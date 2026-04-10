package com.example.automobilepartsapp.model

data class User(
    val UId: String = "",
    val UName: String = "",
    val UMobNo: String = "",
    val UAddress: String = "",
    val UEmail: String = "",
    val UPass: String = "",   // ⚠️ not recommended, but added as you asked
    val role: String = "user"
)
