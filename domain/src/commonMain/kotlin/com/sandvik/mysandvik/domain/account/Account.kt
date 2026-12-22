package com.sandvik.mysandvik.domain.account

/** A customer company or site on whose behalf a user orders and views a fleet. */
data class Account(
    val id: String,
    val name: String,
    val customerCode: String,
    val location: String,
)
