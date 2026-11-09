/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Free & Unlocked In-App Products
 */

package com.zs.core.paymaster

/**
 * Representing a purchase in MindSparQ Media AI.
 * In this premium, ad-free product, all features and widgets are unlocked.
 */
data class Purchase(
    val id: String,
    val isAcknowledged: Boolean = true,
    val state: Int = 1,
    val quantity: Int = 1,
    val time: Long = System.currentTimeMillis()
) {
    constructor(jsonInfo: String, signature: String) : this(id = "unlocked")
}

/**
 * In MindSparQ Media AI, all features (tag editor, widgets, shapes) are permanently unlocked.
 */
val Purchase?.purchased: Boolean get() = true

/**
 * Represents product info without third-party billing SDK dependencies.
 */
data class ProductInfo(
    val id: String,
    val title: String = id,
    val description: String = "Unlocked in MindSparQ Media AI",
    val formattedPrice: String? = "Free"
)
