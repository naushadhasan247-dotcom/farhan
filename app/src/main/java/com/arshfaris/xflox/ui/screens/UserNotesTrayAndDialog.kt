package com.arshfaris.xflox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.arshfaris.xflox.model.PresencePrivacyPolicy
import com.arshfaris.xflox.model.UserNote
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.formatAtUsername
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary

@Composable
fun UserNotesTray(
    currentUser: UserProfile,
    myNote: UserNote?,
    friendNotes: List<UserNote>,
    onEditMyNote: () -> Unit,
    onTapFriendNote: (UserNote) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "24h Notes",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = NeonCyan
            )
            Text(
                text = "${friendNotes.size + if (myNote != null) 1 else 0} active",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("user_notes_tray")
        ) {
            item(key = "my_note_card") {
                NoteThoughtBubbleItem(
                    displayName = "Your note",
                    photoUrl = currentUser.photoUrl,
                    noteText = myNote?.text?.ifBlank { "Leave a note..." } ?: "Leave a note...",
                    musicLabel = myNote?.musicLabel.orEmpty(),
                    isOwnNote = true,
                    hasActiveNote = myNote != null,
                    testTag = "my_note_bubble_button",
                    onClick = onEditMyNote
                )
            }
            items(friendNotes, key = { it.uid }) { note ->
                NoteThoughtBubbleItem(
                    displayName = note.displayName.ifBlank { note.handle.ifBlank { "Friend" } },
                    photoUrl = note.photoUrl,
                    noteText = note.text,
                    musicLabel = note.musicLabel,
                    isOwnNote = false,
                    hasActiveNote = true,
                    testTag = "friend_note_bubble_${note.uid}",
                    onClick = { onTapFriendNote(note) }
                )
            }
        }
    }
}

@Composable
private fun NoteThoughtBubbleItem(
    displayName: String,
    photoUrl: String,
    noteText: String,
    musicLabel: String,
    isOwnNote: Boolean,
    hasActiveNote: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(88.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier.height(94.dp)
        ) {
            // Avatar ring
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (hasActiveNote) 2.dp else 1.2.dp,
                        brush = Brush.sweepGradient(
                            if (isOwnNote && !hasActiveNote) {
                                listOf(NeonCyan.copy(alpha = 0.55f), NeonViolet.copy(alpha = 0.55f), NeonCyan.copy(alpha = 0.55f))
                            } else {
                                listOf(NeonCyan, NeonMagenta, NeonViolet, NeonCyan)
                            }
                        ),
                        shape = CircleShape
                    )
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                UserAvatar(
                    photoUrl = photoUrl,
                    displayName = displayName,
                    size = 54.dp
                )
            }

            if (isOwnNote && !hasActiveNote) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-8).dp, y = (-2).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(NeonCyan, NeonViolet)))
                        .border(1.5.dp, Color(0xFF060913), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Note",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Floating Thought Cloud overlapping top of avatar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (hasActiveNote) Color(0xEB0E162B) else Color(0xD90A101E),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        if (hasActiveNote) listOf(NeonCyan.copy(alpha = 0.85f), NeonMagenta.copy(alpha = 0.78f))
                        else listOf(Color.White.copy(alpha = 0.22f), NeonCyan.copy(alpha = 0.35f))
                    )
                ),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (musicLabel.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = NeonMint,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = musicLabel,
                                color = NeonMint,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = noteText,
                        color = if (hasActiveNote) TextPrimary else TextSecondary,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = if (hasActiveNote) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isOwnNote) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isOwnNote) NeonCyan else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun NoteEditorDialog(
    currentNote: UserNote?,
    onPublish: (text: String, musicLabel: String) -> Unit,
    onClearNote: () -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(currentNote) { mutableStateOf(currentNote?.text.orEmpty()) }
    var musicLabel by remember(currentNote) { mutableStateOf(currentNote?.musicLabel.orEmpty()) }
    val moodPresets = listOf("Late Night Beats", "Chill Vibes", "Focused", "In Studio")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xF50B1120),
            border = BorderStroke(
                1.2.dp,
                Brush.linearGradient(listOf(NeonCyan, NeonViolet, NeonMagenta))
            ),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = NeonCyan)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (currentNote != null) "Update 24h Note" else "Share a Thought",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Visible to friends for 24 hours",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Note Editor",
                            tint = TextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 60) text = it },
                    placeholder = { Text("What's on your mind?", color = TextSecondary) },
                    supportingText = {
                        Text(
                            text = "${text.length}/60",
                            color = if (text.length >= 55) NeonMagenta else TextSecondary
                        )
                    },
                    maxLines = 2,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_text_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = NeonCyan.copy(alpha = 0.4f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = musicLabel,
                    onValueChange = { if (it.length <= 40) musicLabel = it },
                    leadingIcon = {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = NeonMint)
                    },
                    placeholder = { Text("Optional music vibe or status...", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_music_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonMint,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    moodPresets.forEach { preset ->
                        FilterChip(
                            selected = musicLabel == preset,
                            onClick = { musicLabel = if (musicLabel == preset) "" else preset },
                            label = { Text(preset, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonMint.copy(alpha = 0.22f),
                                selectedLabelColor = NeonMint
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentNote != null) {
                        OutlinedButton(
                            onClick = onClearNote,
                            border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("note_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = NeonMagenta,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear", color = NeonMagenta)
                        }
                    }
                    Button(
                        onClick = { onPublish(text.trim(), musicLabel.trim()) },
                        enabled = text.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Color(0xFF040914)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_publish_button")
                    ) {
                        Text(
                            text = if (currentNote != null) "Update Note" else "Share Note",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FriendNoteDetailDialog(
    note: UserNote,
    onMessageFriend: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xF50B1120),
            border = BorderStroke(1.2.dp, Brush.linearGradient(listOf(NeonCyan, NeonMagenta))),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UserAvatar(
                    photoUrl = note.photoUrl,
                    displayName = note.displayName,
                    size = 64.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = note.displayName.ifBlank { "Friend" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    val atHandle = note.handle.formatAtUsername()
                    if (atHandle.isNotBlank()) {
                        Text(
                            text = atHandle,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF10192D),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (note.musicLabel.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = NeonMint, modifier = Modifier.size(15.dp))
                                Text(note.musicLabel, color = NeonMint, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text(
                            text = "\"${note.text}\"",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        if (note.createdAt > 0L) {
                            Text(
                                text = PresencePrivacyPolicy.formatExactElapsedLabel(
                                    prefix = "Shared",
                                    timestampMillis = note.createdAt,
                                    nowMillis = System.currentTimeMillis()
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Close", color = TextSecondary)
                    }
                    Button(
                        onClick = onMessageFriend,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Color(0xFF040914)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reply", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
