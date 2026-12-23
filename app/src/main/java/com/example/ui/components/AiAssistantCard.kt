package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.LocalizedStrings
import com.example.ui.AiUiState
import com.example.ui.theme.BecharAiBorder
import com.example.ui.theme.BecharAiCyan
import com.example.ui.theme.BecharAiStart
import com.example.ui.theme.BecharDeepTeal
import com.example.ui.theme.BecharEmeraldPin
import com.example.ui.theme.BecharError
import com.example.ui.theme.BecharErrorContainer
import com.example.ui.theme.BecharGreen
import com.example.ui.theme.BecharGreenDark
import com.example.ui.theme.BecharLine
import com.example.ui.theme.BecharMintSoft
import com.example.ui.theme.BecharMuted
import com.example.ui.theme.BecharWhite

@Composable
fun AiAssistantCard(
    isArabic: Boolean,
    strings: LocalizedStrings,
    questionInput: String,
    aiState: AiUiState,
    isListening: Boolean,
    isSpeaking: Boolean,
    onInputChange: (String) -> Unit,
    onSend: (String?) -> Unit,
    onRetry: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onMicPermissionDenied: () -> Unit,
    onReadAloud: (String) -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isEditingPrompt by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartListening() else onMicPermissionDenied()
    }

    val readableReply = when (aiState) {
        is AiUiState.Success -> aiState.text
        is AiUiState.Streaming -> aiState.text
        else -> ""
    }

    val triggerMic = {
        if (isListening) {
            onStopListening()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onStartListening()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    LaunchedEffect(isEditingPrompt) {
        if (isEditingPrompt) {
            focusRequester.requestFocus()
        }
    }

    val showExactArabicBanner =
        isArabic && !isEditingPrompt && questionInput.isEmpty() && !isListening && !isSpeaking

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(colors = listOf(BecharAiCyan, BecharAiStart)))
            .border(1.dp, BecharAiBorder, RoundedCornerShape(20.dp))
    ) {
        if (showExactArabicBanner) {
            // Exact visual match to user's mockup with real LTR-positioned interactive hit-zones overlaid
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1146f / 252f)
                ) {
                    val bannerW = maxWidth
                    val bannerH = maxHeight

                    Image(
                        painter = painterResource(id = R.drawable.img_ai_banner_bg),
                        contentDescription = strings.aiTitle,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Interactive zone 1: White prompt input pill (top-right area)
                    Box(
                        modifier = Modifier
                            .offset(x = bannerW * 0.50f, y = bannerH * 0.22f)
                            .width(bannerW * 0.48f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .semantics { contentDescription = strings.aiInputHint }
                            .testTag("ai_prompt_activator")
                            .clickable { isEditingPrompt = true }
                    )

                    // Interactive zone 2: Glowing green Mic button + "تحدث الآن"
                    Box(
                        modifier = Modifier
                            .offset(x = bannerW * 0.46f, y = bannerH * 0.42f)
                            .size(width = bannerW * 0.16f, height = bannerH * 0.56f)
                            .clip(CircleShape)
                            .semantics { contentDescription = strings.aiSpeakNow }
                            .testTag("ai_mic_button")
                            .clickable(onClick = triggerMic)
                    )

                    // Interactive zone 3: Sample prompt bubble + Play button
                    Box(
                        modifier = Modifier
                            .offset(x = bannerW * 0.62f, y = bannerH * 0.48f)
                            .width(bannerW * 0.36f)
                            .height(bannerH * 0.48f)
                            .clip(RoundedCornerShape(16.dp))
                            .semantics { contentDescription = strings.aiSamplePromptQuery }
                            .testTag("ai_sample_bubble")
                            .clickable {
                                if (readableReply.isNotBlank()) {
                                    onReadAloud(readableReply)
                                } else {
                                    onSend(strings.aiSamplePromptQuery)
                                }
                            }
                    )
                }
            }
        } else {
            // Live interactive compose banner (used when typing, listening, speaking, or in English)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(204.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ai_robot),
                    contentDescription = strings.aiTitle,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { scaleX = if (isArabic) 1f else -1f }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isArabic) {
                                    listOf(
                                        Color.Transparent,
                                        BecharAiCyan.copy(alpha = 0.25f),
                                        BecharAiStart.copy(alpha = 0.68f),
                                        BecharAiStart.copy(alpha = 0.86f)
                                    )
                                } else {
                                    listOf(
                                        BecharAiStart.copy(alpha = 0.86f),
                                        BecharAiStart.copy(alpha = 0.68f),
                                        BecharAiCyan.copy(alpha = 0.25f),
                                        Color.Transparent
                                    )
                                }
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    // Header pill badge: "المساعد الذكي ✦"
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = BecharGreen,
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = strings.aiTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                ),
                                color = BecharWhite,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = BecharWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Active white prompt input pill
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = BecharWhite.copy(alpha = 0.96f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(44.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (questionInput.isEmpty()) {
                                    Text(
                                        text = strings.aiInputHint,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = BecharDeepTeal.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = questionInput,
                                    onValueChange = onInputChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = BecharDeepTeal,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = {
                                        onSend(null)
                                        isEditingPrompt = false
                                    }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                        .testTag("ai_question_input")
                                )
                            }
                            if (questionInput.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        onSend(null)
                                        isEditingPrompt = false
                                    },
                                    enabled = aiState !is AiUiState.Loading,
                                    colors = IconButtonDefaults.iconButtonColors(contentColor = BecharGreen),
                                    modifier = Modifier.testTag("ai_send_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = strings.aiSend,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom row: sample bubble (with Play button on far End/left in RTL) + Glowing Mic
                    Row(
                        modifier = Modifier.fillMaxWidth(0.76f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BecharWhite.copy(alpha = 0.90f),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    if (readableReply.isNotBlank()) {
                                        onReadAloud(readableReply)
                                    } else {
                                        onSend(strings.aiSamplePromptQuery)
                                    }
                                }
                                .testTag("ai_sample_bubble")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = strings.aiSamplePromptBubble,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = BecharDeepTeal,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    MiniWaveformBar(
                                        color = BecharEmeraldPin,
                                        modifier = Modifier
                                            .fillMaxWidth(0.88f)
                                            .height(10.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(BecharGreenDark),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isSpeaking) strings.aiStopAudio else strings.aiReadAloud,
                                        tint = BecharWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isListening) BecharError.copy(alpha = 0.25f)
                                        else BecharWhite.copy(alpha = 0.55f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(
                                    onClick = triggerMic,
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = if (isListening) BecharError else BecharGreen,
                                        contentColor = BecharWhite
                                    ),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("ai_mic_button")
                                ) {
                                    Icon(
                                        imageVector = if (isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                        contentDescription = if (isListening) strings.aiStopAudio else strings.aiSpeakNow,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BecharWhite.copy(alpha = 0.94f)
                            ) {
                                Text(
                                    text = if (isListening) strings.aiStatusListening else strings.aiSpeakNow,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = if (isListening) BecharError else BecharDeepTeal,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expandable real Firebase AI response panel shown when active
        AnimatedVisibility(visible = aiState !is AiUiState.Idle) {
            Surface(
                color = if (aiState is AiUiState.Error) BecharErrorContainer else BecharWhite.copy(alpha = 0.96f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BecharLine),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (aiState) {
                        AiUiState.Loading -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = BecharGreen
                            )
                            Text(
                                text = strings.aiStatusThinking,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BecharDeepTeal
                            )
                        }
                        is AiUiState.Streaming -> Text(
                            text = aiState.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BecharDeepTeal
                        )
                        is AiUiState.Success -> Text(
                            text = aiState.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BecharDeepTeal
                        )
                        is AiUiState.Error -> {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BecharError
                            )
                            OutlinedButton(
                                onClick = onRetry,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("ai_retry_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.aiRetry)
                            }
                        }
                        AiUiState.Idle -> Unit
                    }

                    if (readableReply.isNotBlank() || isSpeaking || isListening) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { if (readableReply.isNotBlank()) onReadAloud(readableReply) },
                                enabled = readableReply.isNotBlank(),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = BecharMintSoft.copy(alpha = 0.45f),
                                    contentColor = BecharDeepTeal
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("ai_listen_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.aiReadAloud,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            if (isSpeaking || isListening) {
                                OutlinedButton(
                                    onClick = onStopAudio,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = BecharWhite,
                                        contentColor = BecharError
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("ai_stop_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stop,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = strings.aiStopAudio,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniWaveformBar(
    color: Color,
    modifier: Modifier = Modifier
) {
    val heights = floatArrayOf(
        0.22f, 0.45f, 0.30f, 0.72f, 0.95f, 0.42f, 0.65f, 0.88f, 0.35f,
        0.58f, 0.92f, 0.68f, 0.38f, 0.76f, 0.46f, 0.62f, 0.28f, 0.50f,
        0.82f, 0.34f, 0.55f, 0.24f
    )
    Canvas(modifier = modifier) {
        val count = heights.size
        val barWidth = (size.width / (count * 1.9f)).coerceAtLeast(1.5f)
        val gap = (size.width - barWidth * count) / (count - 1).coerceAtLeast(1)
        val centerY = size.height / 2f
        heights.forEachIndexed { i, fraction ->
            val h = size.height * fraction
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = if (i % 4 == 0) BecharMuted.copy(alpha = 0.45f) else color.copy(alpha = 0.78f),
                topLeft = Offset(x, centerY - h / 2f),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
