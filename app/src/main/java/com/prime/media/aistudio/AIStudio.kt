/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - AI Studio Screen
 */

package com.prime.media.aistudio

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prime.media.common.Route
import com.prime.media.common.LocalNavController
import com.zs.core_ui.AppTheme

object RouteAIStudio : Route {
    override val route: String = "route_ai_studio"
}

@Composable
fun AIStudio(viewModel: AIStudioViewModel) {
    val state by viewModel.state.collectAsState()
    val colors = AppTheme.colors
    val scrollState = rememberScrollState()
    val navController = LocalNavController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Studio",
                    style = MaterialTheme.typography.h6.copy(
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )
                )
                Text(
                    text = "MindSparQ Intelligence & Voice Assistant",
                    fontSize = 11.sp,
                    color = colors.onBackground.copy(alpha = 0.6f)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.accent.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = colors.accent
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (state.isConfigured) "Gemini Pro" else "Offline Smart",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accent
                    )
                }
            }
        }

        // Voice Assistant Interactive Section
        VoiceAssistantCard(
            state = state,
            onCommandSubmit = { command ->
                viewModel.submitVoiceCommand(command) { targetRoute ->
                    navController.navigate(targetRoute)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Media AI Summarizer Section
        MediaSummarizerCard(
            state = state,
            onSummarizeClick = { viewModel.summarizeCurrentPlaying() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // AI Provider Configuration Card
        AIProviderConfigCard(
            state = state,
            onValidateAndSave = { viewModel.validateAndSaveApiKey(it) },
            onClear = { viewModel.clearApiKey() }
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun VoiceAssistantCard(
    state: AIStudioState,
    onCommandSubmit: (String) -> Unit
) {
    val colors = AppTheme.colors
    var typedInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onCommandSubmit(spoken)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = colors.background(1.dp),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Psychology,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = colors.accent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Deterministic Voice & AI Control",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mic Centerpiece with Real Voice Recognition
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .scale(if (state.isProcessing) pulseScale else 1f)
                        .clip(CircleShape)
                        .background(colors.accent.copy(alpha = 0.2f))
                        .clickable {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(
                                    RecognizerIntent.EXTRA_PROMPT,
                                    "Speak a command (e.g. 'boost bass', 'next track', 'rock')"
                                )
                            }
                            try {
                                speechLauncher.launch(intent)
                            } catch (e: Exception) {
                                onCommandSubmit("play")
                            }
                        }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = "Voice Assistant",
                        tint = colors.accent,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Execution Feedback
            if (state.executionFeedback.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.accent.copy(alpha = 0.1f))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.executionFeedback,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onBackground
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Quick Voice Command Chips
            val quickChips = listOf("Resume Play", "Pause", "Boost Bass", "Rock Preset", "Next Track", "Videos")
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickChips.forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.background(3.dp))
                            .clickable { onCommandSubmit(chip) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = chip,
                            fontSize = 11.sp,
                            color = colors.onBackground.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Command Text Input
            OutlinedTextField(
                value = typedInput,
                onValueChange = { typedInput = it },
                placeholder = { Text("Speak or type: 'boost bass', 'jazz', 'summarize'...", fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    onCommandSubmit(typedInput)
                    typedInput = ""
                }),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            onCommandSubmit(typedInput)
                            typedInput = ""
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Send,
                            contentDescription = "Send",
                            tint = colors.accent
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.onBackground.copy(alpha = 0.2f),
                    textColor = colors.onBackground
                )
            )
        }
    }
}

@Composable
private fun MediaSummarizerCard(
    state: AIStudioState,
    onSummarizeClick: () -> Unit
) {
    val colors = AppTheme.colors

    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = colors.background(1.dp),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Summarize,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = colors.accent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lecture & Media AI Summarizer",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.onBackground
                    )
                }

                if (state.isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = colors.accent, strokeWidth = 2.dp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Generate concise bullet notes, chapter timestamps, and key points from any lecture or audio track.",
                fontSize = 11.sp,
                color = colors.onBackground.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.accent)
                    .clickable { onSummarizeClick() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Summarize Current Playing",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onAccent
                )
            }

            // Results View
            state.summarizeResult?.let { res ->
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    backgroundColor = colors.background(3.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = res.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = colors.accent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = res.summary,
                            fontSize = 11.sp,
                            color = colors.onBackground
                        )

                        if (res.keyPoints.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Key Takeaways:",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = colors.onBackground
                            )
                            res.keyPoints.forEach { pt ->
                                Text(
                                    text = "• $pt",
                                    fontSize = 11.sp,
                                    color = colors.onBackground.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AIProviderConfigCard(
    state: AIStudioState,
    onValidateAndSave: (String) -> Unit,
    onClear: () -> Unit
) {
    val colors = AppTheme.colors
    val context = LocalContext.current
    var keyInput by remember(state.apiKey) { mutableStateOf(state.apiKey) }
    var isHidden by remember { mutableStateOf(true) }
    val isValidating = state.validationStatus is ApiKeyValidationStatus.Validating

    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = colors.background(1.dp),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = colors.accent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Google Gemini Provider & Validation",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = colors.onBackground
                    )
                }

                // Link to get API key
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://aistudio.google.com/app/apikey")
                            )
                            try {
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Get Key",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accent
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Outlined.OpenInNew,
                        contentDescription = "Open AI Studio",
                        modifier = Modifier.size(12.dp),
                        tint = colors.accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Validation Status Banner
            when (val status = state.validationStatus) {
                is ApiKeyValidationStatus.Valid -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF2E7D32).copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Key Verified & Active (gemini-2.5-flash)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
                is ApiKeyValidationStatus.Validating -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.accent.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = colors.accent,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Connecting to Gemini API & validating...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.accent
                        )
                    }
                }
                is ApiKeyValidationStatus.Invalid -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colors.error.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colors.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Validation Failed: ${status.message}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colors.error
                        )
                    }
                }
                ApiKeyValidationStatus.NotConfigured -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.onBackground.copy(alpha = 0.08f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = colors.onBackground.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Offline Mode: Enter a Gemini key to activate cloud summarization",
                            fontSize = 11.sp,
                            color = colors.onBackground.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it },
                label = { Text("Gemini API Key", fontSize = 11.sp) },
                singleLine = true,
                visualTransformation = if (isHidden) PasswordVisualTransformation() else VisualTransformation.None,
                trailingIcon = {
                    Text(
                        text = if (isHidden) "Show" else "Hide",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accent,
                        modifier = Modifier
                            .clickable { isHidden = !isHidden }
                            .padding(8.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.onBackground.copy(alpha = 0.2f),
                    textColor = colors.onBackground
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Validate & Save Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isValidating) colors.accent.copy(alpha = 0.5f) else colors.accent)
                        .clickable(enabled = !isValidating) {
                            onValidateAndSave(keyInput)
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isValidating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                color = colors.onAccent,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (isValidating) "Validating..." else "Validate & Save Key",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onAccent
                        )
                    }
                }

                // Clear Button
                if (keyInput.isNotBlank() || state.apiKey.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.onBackground.copy(alpha = 0.1f))
                            .clickable {
                                keyInput = ""
                                onClear()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Clear",
                                modifier = Modifier.size(14.dp),
                                tint = colors.onBackground.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Clear",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onBackground.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}
