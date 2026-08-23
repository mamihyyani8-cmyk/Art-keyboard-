package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SnippetDao
import com.example.data.SnippetEntity
import com.example.data.TextBombGenerator
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextRepeaterScreen(
    snippetDao: SnippetDao,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }

    // Tab 0: Repeater
    var repeatMessage by remember { mutableStateOf("I LOVE YOU ❤️") }
    var repeatCount by remember { mutableFloatStateOf(10f) }
    var repeatSeparator by remember { mutableStateOf("\n") }

    // Tab 1: Emoji Letters
    var emojiLetterText by remember { mutableStateOf("HI") }
    var selectedEmoji by remember { mutableStateOf("❤️") }

    // Tab 2: Glitch / Zalgo
    var glitchInput by remember { mutableStateOf("Facemoji Power") }

    val emojis = listOf("❤️", "🔥", "✨", "⭐", "👑", "🍕", "🌸", "🎮", "💀", "💎")

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Text Repeater", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied! 📋", Toast.LENGTH_SHORT).show()
    }

    fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }

    fun saveAsSnippet(title: String, text: String) {
        scope.launch {
            snippetDao.insertSnippet(
                SnippetEntity(
                    title = title,
                    content = text,
                    category = "Repeater"
                )
            )
            Toast.makeText(context, "Saved to snippets! ⭐️", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Text Repeater & Bomb Maker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Spam, big emoji letters & glitch text",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Repeater 🔁", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Emoji Letters 🅰️", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Glitch Zalgo ⚡", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedTab == 0) {
                    // Repeater
                    item {
                        OutlinedTextField(
                            value = repeatMessage,
                            onValueChange = { repeatMessage = it },
                            label = { Text("Message to Repeat") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Repeat Count:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("${repeatCount.toInt()} times", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = repeatCount,
                                onValueChange = { repeatCount = it },
                                valueRange = 1f..100f,
                                steps = 98
                            )
                        }
                    }

                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Separator:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            FilterChip(
                                selected = repeatSeparator == "\n",
                                onClick = { repeatSeparator = "\n" },
                                label = { Text("New Line") }
                            )
                            FilterChip(
                                selected = repeatSeparator == " ",
                                onClick = { repeatSeparator = " " },
                                label = { Text("Space") }
                            )
                            FilterChip(
                                selected = repeatSeparator == " 🔥 ",
                                onClick = { repeatSeparator = " 🔥 " },
                                label = { Text("🔥 Fire") }
                            )
                        }
                    }

                    val repeatedResult = TextBombGenerator.repeatText(repeatMessage, repeatCount.toInt(), repeatSeparator)

                    item {
                        ResultCard(
                            resultText = repeatedResult,
                            onCopy = { copyToClipboard(repeatedResult) },
                            onShare = { shareText(repeatedResult) },
                            onSave = { saveAsSnippet("Repeat: $repeatMessage", repeatedResult) }
                        )
                    }
                } else if (selectedTab == 1) {
                    // Emoji letters
                    item {
                        OutlinedTextField(
                            value = emojiLetterText,
                            onValueChange = { emojiLetterText = it.take(5) },
                            label = { Text("Enter 1-4 Letters (e.g. HI, LOVE, YOU)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    item {
                        Text("Pick Emoji Building Block:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(emojis) { em ->
                                val isSelected = em == selectedEmoji
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { selectedEmoji = em }
                                        .padding(8.dp)
                                ) {
                                    Text(em, fontSize = 18.sp)
                                }
                            }
                        }
                    }

                    val emojiArtLetters = TextBombGenerator.makeEmojiLetters(emojiLetterText, selectedEmoji)

                    item {
                        ResultCard(
                            resultText = emojiArtLetters,
                            isMonospace = true,
                            onCopy = { copyToClipboard(emojiArtLetters) },
                            onShare = { shareText(emojiArtLetters) },
                            onSave = { saveAsSnippet("Emoji Art: $emojiLetterText", emojiArtLetters) }
                        )
                    }
                } else {
                    // Glitch Zalgo
                    item {
                        OutlinedTextField(
                            value = glitchInput,
                            onValueChange = { glitchInput = it },
                            label = { Text("Text to Glitch / Zalgo") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    val glitched = TextBombGenerator.glitchText(glitchInput)

                    item {
                        ResultCard(
                            resultText = glitched,
                            onCopy = { copyToClipboard(glitched) },
                            onShare = { shareText(glitched) },
                            onSave = { saveAsSnippet("Glitch: $glitchInput", glitched) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResultCard(
    resultText: String,
    isMonospace: Boolean = false,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Generated Output:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ContentCopy, "Copy", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onSave, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.BookmarkAdd, "Save", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Share, "Share", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp)
            ) {
                Text(
                    text = resultText.ifEmpty { "(Result will appear here)" },
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontFamily = if (isMonospace) FontFamily.Monospace else FontFamily.Default,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
