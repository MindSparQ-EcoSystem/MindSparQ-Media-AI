/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Navigation Composition Locals
 */

package com.prime.media.common

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavHostController

/**
 * Provides access to the [NavHostController] through Compose composition.
 */
val LocalNavController = staticCompositionLocalOf<NavHostController> {
    error("No local NavHostController found")
}

