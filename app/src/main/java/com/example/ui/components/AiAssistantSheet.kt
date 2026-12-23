package com.example.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.LocalizedStrings
import com.example.ui.AiChatMessage
import com.example.ui.AiUiState
import com.example.ui.theme.BecharAiStart
import com.example.ui.theme.BecharBg
import com.example.ui.theme.BecharDeepTeal
import com.example.ui.theme.BecharError
import com.example.ui.theme.BecharErrorContainer
import com.example.ui.theme.BecharGreen
import com.example.ui.theme.BecharGreenDark
import com.example.ui.theme.BecharLine
import com.example.ui.theme.BecharMintPill
import com.example.ui.theme.BecharMintSoft
import com.example.ui.theme.BecharMuted
import com.example.ui.theme.BecharWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantSheet(
    isArabic: Boolean,
    strings: LocalizedStrings,
    questionInput: String,
    messages: List<AiChatMessage>,
    aiState: AiUiState,
    isListening: Boolean,
    isSpeaking: Boolean,
    onInputChange: (String) -> Unit,
    onSend: (String?) -> Unit,
    onRetry: () -> Unit,
    onClearChat: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onMicPermissionDenied: () -> Unit,
    onReadAloud: (String) -> Unit,
    onStopAudio: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartListening() else onMicPermissionDenied()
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

    val quickPrompts = listOf(
        strings.aiSampleQ1,
        strings.aiSampleQ2,
        strings.aiSampleQ3,
        strings.aiSampleQ4
    )

    LaunchedEffect(messages.size, aiState) {
        val totalItems = (if (messages.isEmpty()) 1 else messages.size) + 1
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BecharBg,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header
            Surface(
                color = BecharWhite,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_robot),
                        contentDescription = strings.aiTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, BecharGreen, CircleShape)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.aiTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = BecharDeepTeal
                        )
                        Text(
                            text = when {
                                isListening -> strings.aiStatusListening
                                aiState is AiUiState.Loading || aiState is AiUiState.Streaming -> strings.aiStatusThinking
                                else -> "● ${strings.aiOnlineBadge}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isListening) BecharError else BecharGreen
                        )
                    }

                    if (messages.isNotEmpty() || aiState !is AiUiState.Idle) {
                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier.testTag("ai_sheet_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = strings.aiNewChat,
                                tint = BecharMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("ai_sheet_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.aiClose,
                            tint = BecharDeepTeal,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = BecharLine, thickness = 1.dp)

            // Conversation list
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (messages.isEmpty() && aiState is AiUiState.Idle) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = BecharWhite,
                            border = BorderStroke(1.dp, BecharLine),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = BecharMintPill,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = BecharGreenDark,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = strings.aiTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = BecharDeepTeal
                                    )
                                }

                                Text(
                                    text = strings.aiWelcome,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BecharDeepTeal
                                )
                                Text(
                                    text = strings.aiHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BecharMuted
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = strings.aiQuickPromptsLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = BecharDeepTeal,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(quickPrompts) { prompt ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BecharWhite,
                            border = BorderStroke(1.dp, BecharAiStart.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSend(prompt) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = BecharGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = BecharDeepTeal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(
                            message = msg,
                            strings = strings,
                            isSpeaking = isSpeaking,
                            onReadAloud = onReadAloud,
                            onStopAudio = onStopAudio,
                            onCopy = {
                                copyToClipboard(context, msg.text)
                                onCopyMessage(strings.aiCopied)
                            }
                        )
                    }

                    if (aiState is AiUiState.Loading) {
                        item(key = "ai_loading_bubble") {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = if (isArabic) 18.dp else 4.dp,
                                    topEnd = if (isArabic) 4.dp else 18.dp,
                                    bottomStart = 18.dp,
                                    bottomEnd = 18.dp
                                ),
                                color = BecharWhite,
                                border = BorderStroke(1.dp, BecharLine)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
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
                            }
                        }
                    } else if (aiState is AiUiState.Streaming) {
                        item(key = "ai_streaming_bubble") {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = if (isArabic) 18.dp else 4.dp,
                                    topEnd = if (isArabic) 4.dp else 18.dp,
                                    bottomStart = 18.dp,
                                    bottomEnd = 18.dp
                                ),
                                color = BecharWhite,
                                border = BorderStroke(1.dp, BecharGreen.copy(alpha = 0.4f)),
                                modifier = Modifier.widthIn(max = 520.dp)
                            ) {
                                Text(
                                    text = aiState.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BecharDeepTeal,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else if (aiState is AiUiState.Error) {
                        item(key = "ai_error_bubble") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = BecharErrorContainer,
                                border = BorderStroke(1.dp, BecharError.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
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
                                            .testTag("ai_sheet_retry_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.aiRetry)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Follow-up chips once chat started
            if (messages.isNotEmpty() && aiState !is AiUiState.Loading && aiState !is AiUiState.Streaming) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickPrompts) { prompt ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = BecharWhite,
                            border = BorderStroke(1.dp, BecharLine),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onSend(prompt) }
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = BecharDeepTeal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // Active Voice Listening Pill
            AnimatedVisibility(visible = isListening) {
                Surface(
                    color = BecharErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = BecharError,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.aiListeningPrompt,
                            style = MaterialTheme.typography.labelLarge,
                            color = BecharError,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            HorizontalDivider(color = BecharLine, thickness = 1.dp)

            // Bottom composer bar
            Surface(color = BecharWhite) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = triggerMic,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isListening) BecharError else BecharMintSoft,
                            contentColor = if (isListening) BecharWhite else BecharGreenDark
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_sheet_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = if (isListening) strings.aiStopAudio else strings.aiSpeakNow,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = BecharBg,
                        border = BorderStroke(1.dp, BecharLine),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (questionInput.isEmpty()) {
                                Text(
                                    text = strings.aiInputHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BecharMuted,
                                    maxLines = 1
                                )
                            }
                            BasicTextField(
                                value = questionInput,
                                onValueChange = onInputChange,
                                maxLines = 3,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = BecharDeepTeal,
                                    fontSize = 15.sp
                                ),
                                cursorBrush = SolidColor(BecharGreen),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        if (questionInput.isNotBlank() && aiState !is AiUiState.Loading) {
                                            onSend(null)
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_sheet_input")
                            )
                        }
                    }

                    val canSend = questionInput.isNotBlank() &&
                        aiState !is AiUiState.Loading &&
                        aiState !is AiUiState.Streaming

                    IconButton(
                        onClick = { onSend(null) },
                        enabled = canSend,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = BecharGreen,
                            contentColor = BecharWhite,
                            disabledContainerColor = BecharLine,
                            disabledContentColor = BecharMuted
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_sheet_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = strings.aiSend,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: AiChatMessage,
    strings: LocalizedStrings,
    isSpeaking: Boolean,
    onReadAloud: (String) -> Unit,
    onStopAudio: () -> Unit,
    onCopy: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.Start else Alignment.End
    ) {
        Surface(
            shape = if (message.isUser) {
                RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
            } else {
                RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
            },
            color = if (message.isUser) BecharGreen else BecharWhite,
            border = if (message.isUser) null else BorderStroke(1.dp, BecharLine),
            shadowElevation = if (message.isUser) 1.dp else 2.dp,
            modifier = Modifier.widthIn(max = 540.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = if (message.isUser) BecharWhite else BecharDeepTeal
                    )
                }

                if (!message.isUser) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (isSpeaking) onStopAudio() else onReadAloud(message.text) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = BecharMintSoft.copy(alpha = 0.55f),
                                contentColor = BecharDeepTeal
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isSpeaking) strings.aiStopAudio else strings.aiReadAloud,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        OutlinedButton(
                            onClick = onCopy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = BecharWhite,
                                contentColor = BecharDeepTeal
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = strings.aiCopy,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Smart Assistant Reply", text))
}
