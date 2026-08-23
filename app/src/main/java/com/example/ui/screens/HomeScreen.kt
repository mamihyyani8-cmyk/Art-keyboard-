package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.FontStyle
import com.example.data.KeyboardPreferences
import com.example.data.UnicodeFontData
import com.example.keyboard.KeyboardLayoutView

@Composable
fun HomeScreen(
    preferences: KeyboardPreferences,
    onNavigateToFontStudio: () -> Unit,
    onNavigateToKaomoji: () -> Unit,
    onNavigateToSnippets: () -> Unit,
    onNavigateToThemes: () -> Unit,
    onNavigateToDiyTheme: () -> Unit,
    onNavigateToEmojiArt: () -> Unit,
    onNavigateToNicknames: () -> Unit,
    onNavigateToTextRepeater: () -> Unit,
    onNavigateToTranslator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isImeEnabled by remember { mutableStateOf(false) }
    var isImeSelected by remember { mutableStateOf(false) }

    fun checkImeStatus() {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val packageName = context.packageName
        val enabledImeList = imm?.enabledInputMethodList ?: emptyList()
        isImeEnabled = enabledImeList.any { it.packageName == packageName }

        val currentIme = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: ""
        isImeSelected = currentIme.contains(packageName)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                checkImeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        checkImeStatus()
    }

    var sandboxText by remember { mutableStateOf("") }
    var activeSandboxFont by remember { mutableStateOf(UnicodeFontData.fontStyles[0]) }
    var showEmbeddedKeyboard by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Header Hero Banner ──
        item {
            AdiRoyHeroBanner(
                onDiyClick = onNavigateToDiyTheme,
                onTranslateClick = onNavigateToTranslator
            )
        }

        // ── Activation & Setup Card ──
        item {
            ActivationWizardCard(
                isImeEnabled = isImeEnabled,
                isImeSelected = isImeSelected,
                onEnableClick = {
                    val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                    context.startActivity(intent)
                },
                onSelectClick = {
                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                    imm?.showInputMethodPicker()
                }
            )
        }

        // ── Interactive Live Typing Sandbox ──
        item {
            SandboxCard(
                text = sandboxText,
                onTextChanged = { sandboxText = it },
                activeFont = activeSandboxFont,
                onFontSelected = { activeSandboxFont = it },
                showEmbeddedKeyboard = showEmbeddedKeyboard,
                onToggleEmbeddedKeyboard = { showEmbeddedKeyboard = !showEmbeddedKeyboard },
                onClear = { sandboxText = "" },
                onCopy = {
                    if (sandboxText.isNotEmpty()) {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Adi Roy Art Text", sandboxText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied to clipboard! 📋", Toast.LENGTH_SHORT).show()
                    }
                },
                onAppendText = { addition ->
                    sandboxText += addition
                }
            )
        }

        // ── Embedded Interactive Keyboard Preview ──
        if (showEmbeddedKeyboard) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Interactive Adi Roy Yani Art Keyboard Preview",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        KeyboardLayoutView(
                            preferences = preferences,
                            onKeyTyped = { str ->
                                sandboxText += str
                            },
                            onReplaceCurrentWord = { word ->
                                val lastSpace = sandboxText.lastIndexOf(' ')
                                sandboxText = if (lastSpace >= 0) {
                                    sandboxText.substring(0, lastSpace + 1) + word + " "
                                } else {
                                    "$word "
                                }
                            },
                            onDelete = {
                                if (sandboxText.isNotEmpty()) {
                                    sandboxText = sandboxText.dropLast(1)
                                }
                            },
                            onSpace = {
                                sandboxText += " "
                            },
                            onEnter = {
                                sandboxText += "\n"
                            },
                            onSwitchIme = {
                                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                imm?.showInputMethodPicker()
                            },
                            onCloseKeyboard = {
                                showEmbeddedKeyboard = false
                            },
                            onFeedback = {},
                            actionLabel = "Done"
                        )
                    }
                }
            }
        }

        // ── Studio Tools Header ──
        item {
            Text(
                text = "Adi Roy Creative Tools",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Row 1: Live Translator + DIY Theme Studio
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureCard(
                    title = "Live Translator",
                    subtitle = "40+ Languages in Keyboard",
                    icon = Icons.Default.Translate,
                    gradient = listOf(Color(0xFF0EA5E9), Color(0xFF2563EB)),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToTranslator
                )
                FeatureCard(
                    title = "DIY Theme Studio",
                    subtitle = "Custom styles, sound & FX",
                    icon = Icons.Default.Brush,
                    gradient = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6)),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToDiyTheme
                )
            }
        }

        // Row 2: 35+ Font Studio + Emoji Art & Combos
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureCard(
                    title = "35+ Font Studio",
                    subtitle = "Gothic, Script, Bubbles",
                    icon = Icons.Default.TextFields,
                    gradient = listOf(Color(0xFF6366F1), Color(0xFF3B82F6)),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToFontStudio
                )
                FeatureCard(
                    title = "Emoji Art & Combos",
                    subtitle = "Aesthetic chains & ASCII",
                    icon = Icons.Default.AutoAwesome,
                    gradient = listOf(Color(0xFFF59E0B), Color(0xFFEF4444)),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToEmojiArt
                )
            }
        }

        // Row 3: Kaomoji Vault + Gamer Nicknames
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureCard(
                    title = "Kaomoji Vault",
                    subtitle = "200+ Japanese emoticons",
                    icon = Icons.Default.Face,
                    gradient = listOf(Color(0xFF10B981), Color(0xFF06B6D4)),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToKaomoji
                )
                FeatureCard(
                    title = "Gamer Nicknames",
                    subtitle = "PUBG, FF, MLBB & Bios",
                    icon = Icons.Default.SportsEsports,
                    gradient = listOf(Color(0xFF8B5CF6), Color(0xFFD946EF)),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToNicknames
                )
            }
        }

        // Row 4: Text Repeater + Snippets & Themes
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureCard(
                    title = "Text Repeater",
                    subtitle = "Bomb, glitch & big letters",
                    icon = Icons.Default.Repeat,
                    gradient = listOf(Color(0xFFF97316), Color(0xFFEA580C)),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToTextRepeater
                )
                FeatureCard(
                    title = "Preset Themes",
                    subtitle = "VIP Gold, Cyber, Neon",
                    icon = Icons.Default.Palette,
                    gradient = listOf(Color(0xFFF43F5E), Color(0xFFFB7185)),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToThemes
                )
            }
        }
    }
}

@Composable
fun AdiRoyHeroBanner(
    onDiyClick: () -> Unit,
    onTranslateClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E1B4B),
                            Color(0xFF4C1D95),
                            Color(0xFF7C3AED)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "👑 Adi Roy Yani Art",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFD700)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFD700).copy(alpha = 0.2f))
                            .clickable { onTranslateClick() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🌐 Translator",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "All-in-one smart keyboard with live multilingual translation, 35+ Unicode fonts, smart predictions, Japanese kaomojis, emoji combos, VIP gamer tags & custom themes.",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Stats strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HeroStatItem("40+", "Languages")
                    HeroStatItem("35+", "Fonts")
                    HeroStatItem("200+", "Kaomojis")
                    HeroStatItem("VIP", "Gold Themes")
                }
            }
        }
    }
}

@Composable
fun HeroStatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.75f)
        )
    }
}

@Composable
fun ActivationWizardCard(
    isImeEnabled: Boolean,
    isImeSelected: Boolean,
    onEnableClick: () -> Unit,
    onSelectClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("activation_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Keyboard Setup Wizard",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val allReady = isImeEnabled && isImeSelected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (allReady) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFF59E0B).copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (allReady) "✓ Active & Ready" else "Setup Required",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (allReady) Color(0xFF10B981) else Color(0xFFD97706)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Step 1: Enable
            SetupStepRow(
                stepNumber = "1",
                title = "Enable Adi Roy Keyboard in Settings",
                description = "Turn on 'Adi Roy Yani Art Keyboard' in Android input settings.",
                isCompleted = isImeEnabled,
                buttonText = if (isImeEnabled) "Enabled ✓" else "Enable",
                onClick = onEnableClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Step 2: Switch / Select
            SetupStepRow(
                stepNumber = "2",
                title = "Select Active Keyboard",
                description = "Set Adi Roy Keyboard as your active default input method.",
                isCompleted = isImeSelected,
                buttonText = if (isImeSelected) "Active ✓" else "Select",
                onClick = onSelectClick
            )
        }
    }
}

@Composable
fun SetupStepRow(
    stepNumber: String,
    title: String,
    description: String,
    isCompleted: Boolean,
    buttonText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isCompleted) Color(0xFF10B981) else MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = stepNumber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 14.sp
            )
        }

        Button(
            onClick = onClick,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCompleted) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
            )
        ) {
            Text(text = buttonText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SandboxCard(
    text: String,
    onTextChanged: (String) -> Unit,
    activeFont: FontStyle,
    onFontSelected: (FontStyle) -> Unit,
    showEmbeddedKeyboard: Boolean,
    onToggleEmbeddedKeyboard: () -> Unit,
    onClear: () -> Unit,
    onCopy: () -> Unit,
    onAppendText: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sandbox_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Interactive Test Sandbox",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy text",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear text",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sandbox Font Selector Row
            Text(
                text = "Apply Live Font Style:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(UnicodeFontData.fontStyles.take(8)) { font ->
                    val isSelected = font.id == activeFont.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable {
                                onFontSelected(font)
                                if (text.isNotEmpty()) {
                                    onTextChanged(font.transform(text))
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = font.name,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Text Input Box
            OutlinedTextField(
                value = text,
                onValueChange = onTextChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .testTag("sandbox_input"),
                placeholder = {
                    Text(
                        text = "Tap to type or try the Adi Roy Yani Art keyboard here...",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Character & Word Counter + Toggle Embedded Keyboard Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${text.length} chars • ${text.split("\\s+".toRegex()).filter { it.isNotBlank() }.size} words",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = onToggleEmbeddedKeyboard,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showEmbeddedKeyboard) "Hide Preview" else "Open In-App Preview",
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick preset chips to try
            Text(
                text = "Quick Sample Text:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    SampleChip(text = "𝕬𝖉𝖎 𝕽𝖔𝖞 𝕱𝖔𝖓𝖙 👑") { onAppendText(" 𝕬𝖉𝖎 𝕽𝖔𝖞 𝕱𝖔𝖓𝖙 👑") }
                }
                item {
                    SampleChip(text = "👑 Adi Roy VIP ✨") { onAppendText(" 👑 Adi Roy VIP ✨") }
                }
                item {
                    SampleChip(text = "❤️‍🔥💍 Love Combo") { onAppendText(" ❤️‍🔥💍👩‍❤️‍👨✨") }
                }
                item {
                    SampleChip(text = "꧁༒☬AdiRoy☬༒꧂") { onAppendText(" ꧁༒☬AdiRoy☬༒꧂") }
                }
                item {
                    SampleChip(text = "(づ｡◕‿‿◕｡)づ") { onAppendText(" (づ｡◕‿‿◕｡)づ") }
                }
            }
        }
    }
}

@Composable
fun SampleChip(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(115.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
