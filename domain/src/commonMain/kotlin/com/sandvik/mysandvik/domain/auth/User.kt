package com.sandvik.mysandvik.domain.auth

data class User(val id: String, val email: String, val name: String, val jobTitle: String = "", val phone: String = "")
