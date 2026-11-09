/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Free & Unlocked In-App Products
 */

package com.zs.core.paymaster

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages product status in MindSparQ Media AI.
 * All features and customizers are unconditionally unlocked for the user.
 */
interface Paymaster {
    val purchases: StateFlow<List<Purchase>>
    val details: StateFlow<List<ProductInfo>>

    fun sync()
    fun initiatePurchaseFlow(activity: Activity, productId: String): Boolean
    fun release()

    operator fun get(id: String): Pair<ProductInfo, Purchase?>? {
        val info = details.value.find { it.id == id } ?: ProductInfo(id)
        val purchase = Purchase(id)
        return info to purchase
    }
}

class FreePaymaster(products: Array<String> = emptyArray()) : Paymaster {
    private val allPurchases = products.map { Purchase(it) }
    private val allDetails = products.map { ProductInfo(it) }

    override val purchases: StateFlow<List<Purchase>> = MutableStateFlow(allPurchases).asStateFlow()
    override val details: StateFlow<List<ProductInfo>> = MutableStateFlow(allDetails).asStateFlow()

    override fun sync() {}
    override fun initiatePurchaseFlow(activity: Activity, productId: String): Boolean = true
    override fun release() {}
}

/**
 * Creates an instance of [Paymaster].
 */
fun Paymaster(context: Context, securityKey: String = "", products: Array<String> = emptyArray()): Paymaster =
    FreePaymaster(products)
