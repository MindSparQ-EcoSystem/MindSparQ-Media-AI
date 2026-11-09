/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Clean Ad-Free UI
 */

package com.prime.media.common

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * In MindSparQ Media AI, all advertising components are eliminated.
 * This composable acts as an inert spacer to maintain layout stability.
 */
@Composable
fun Banner(
    modifier: Modifier = Modifier,
    key: String? = null,
) {
    Spacer(modifier = modifier)
}
