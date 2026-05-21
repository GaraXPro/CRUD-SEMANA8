package com.example.bd_semana8

// ═══════════════════════════════════════════════════════════════
//  User.kt  —  Modelo de datos
// ═══════════════════════════════════════════════════════════════

data class User(
    val id        : Int?   = null,
    val name      : String = "",
    val lastname  : String = "",
    val age       : Int    = 0,
    val gender    : String = "",
    val phone     : String = "",
    val email     : String = ""
)

data class ApiResponse(
    val message : String? = null,
    val id      : Int?    = null,
    val error   : String? = null
)
