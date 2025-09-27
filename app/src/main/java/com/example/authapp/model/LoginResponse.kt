package com.example.authapp.model

data class LoginResponse(
    val token: String,
    val refreshToken: String
)
