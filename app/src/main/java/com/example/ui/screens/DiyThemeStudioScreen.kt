package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyShape
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardTheme
import com.example.data.SoundFxType
import com.example.data.TapEffect
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiyThemeStudioScreen(
    preferences: KeyboardPreferences,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTheme by remember { mutableStateOf(preferences.getTheme()) }
    var selectedKeyShape by remember { mutableStateOf(preferences.getKeyShape()) }
    var selectedTapEffect by remember { mutableStateOf(preferences.getTapEffect()) }
    var selectedSoundFx by remember { mutableStateOf(preferences.getSoundFx()) }
    var isVibrationEnabled by remember { mutableStateOf(preferences.vibrationEnabled) }
    var isSoundEnabled by remember { mutableStateOf(preferences.soundEnabled) }

    // Live preview testing state
    var typedPreviewText by remember { mutableStateOf("Facemoji DIY ✨") }
    var activeEffectBurst by remember { mutableStateOf<String?>(null) }

    fun playSoundAndHaptic(effectType: SoundFxType) {
        if (isVibrationEnabled) {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(15, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(15)
            }
        }
        if (isSoundEnabled) {
            try {
                val tone = when (effectType) {
                    SoundFxType.RETRO_8BIT -> ToneGenerator.TONE_PROP_BEEP
                    SoundFxType.MECHANICAL -> ToneGenerator.TONE_PROP_ACK
                    SoundFxType.WATER_DROP -> ToneGenerator.TONE_CDMA_PIP
                    SoundFxType.TYPEWRITER -> ToneGenerator.TONE_PROP_PROMPT
                    SoundFxType.BUBBLE_POP -> ToneGenerator.TONE_PROP_BEEP2
                    SoundFxType.PIANO -> ToneGenerator.TONE_DTMF_1
                    SoundFxType.DEFAULT_CLICK -> ToneGenerator.TONE_PROP_BEEP
                    SoundFxType.NONE -> -1
                }
                if (tone != -1) {
                    val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60)
                    toneGen.startTone(tone, 30)
                }
            } catch (_: Exception) {}
        }
    }

    fun triggerTapBurst(char: String) {
        playSoundAndHaptic(selectedSoundFx)
        if (selectedTapEffect != TapEffect.NONE) {
            activeEffectBurst = selectedTapEffect.icon
            scope.launch {
                kotlinx.coroutines.delay(400)
                activeEffectBurst = null
            }
        }
    }

    fun saveThemeConfiguration() {
        preferences.themeId = selectedTheme.id
        preferences.keyShapeId = selectedKeyShape.id
        preferences.tapEffectId = selectedTapEffect.id
        preferences.soundFxId = selectedSoundFx.id
        preferences.vibrationEnabled = isVibrationEnabled
        preferences.soundEnabled = isSoundEnabled
        Toast.makeText(context, "DIY Theme Applied Successfully! 🎨", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "DIY Theme Studio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Design your own custom Facemoji keyboard",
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
                actions = {
                    Button(
                        onClick = { saveThemeConfiguration() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Apply", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Live Interactive Keyboard Preview ──
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(selectedTheme.backgroundColor)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        // Live typed display banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.25f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = typedPreviewText.ifEmpty { "Tap keys below to test..." },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(selectedTheme.keyTextColor)
                                )

                                AnimatedVisibility(
                                    visible = activeEffectBurst != null,
                                    enter = scaleIn() + fadeIn(),
                                    exit = scaleOut() + fadeOut()
                                ) {
                                    Text(
                                        text = activeEffectBurst ?: "",
                                        fontSize = 22.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Interactive Mini Keyboard Preview
                        PreviewKeyboardRow(
                            keys = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
                            theme = selectedTheme,
                            shape = selectedKeyShape,
                            onKeyTap = { key ->
                                typedPreviewText += key
                                triggerTapBurst(key)
                            }
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        PreviewKeyboardRow(
                            keys = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
                            theme = selectedTheme,
                            shape = selectedKeyShape,
                            onKeyTap = { key ->
                                typedPreviewText += key
                                triggerTapBurst(key)
                            }
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Shift key
                            PreviewKeyButton(
                                label = "⇧",
                                isAlt = true,
                                theme = selectedTheme,
                                shape = selectedKeyShape,
                                modifier = Modifier.weight(1.3f),
                                onClick = { triggerTapBurst("⇧") }
                            )

                            listOf("Z", "X", "C", "V", "B", "N", "M").forEach { key ->
                                PreviewKeyButton(
                                    label = key,
                                    isAlt = false,
                                    theme = selectedTheme,
                                    shape = selectedKeyShape,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        typedPreviewText += key
                                        triggerTapBurst(key)
                                    }
                                )
                            }

                            // Backspace key
                            PreviewKeyButton(
                                label = "⌫",
                                isAlt = true,
                                theme = selectedTheme,
                                shape = selectedKeyShape,
                                modifier = Modifier.weight(1.3f),
                                onClick = {
                                    if (typedPreviewText.isNotEmpty()) {
                                        typedPreviewText = typedPreviewText.dropLast(1)
                                    }
                                    triggerTapBurst("⌫")
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Space row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PreviewKeyButton(
                                label = "123",
                                isAlt = true,
                                theme = selectedTheme,
                                shape = selectedKeyShape,
                                modifier = Modifier.weight(1.5f),
                                onClick = { triggerTapBurst("123") }
                            )
                            PreviewKeyButton(
                                label = "😀",
                                isAlt = true,
                                theme = selectedTheme,
                                shape = selectedKeyShape,
                                modifier = Modifier.weight(1.2f),
                                onClick = {
                                    typedPreviewText += "🔥"
                                    triggerTapBurst("😀")
                                }
                            )
                            PreviewKeyButton(
                                label = "space",
                                isAlt = false,
                                theme = selectedTheme,
                                shape = selectedKeyShape,
                                modifier = Modifier.weight(4f),
                                onClick = {
                                    typedPreviewText += " "
                                    triggerTapBurst(" ")
                                }
                            )
                            PreviewKeyButton(
                                label = "✨",
                                isAlt = true,
                                theme = selectedTheme,
                                shape = selectedKeyShape,
                                modifier = Modifier.weight(1.5f),
                                onClick = {
                                    typedPreviewText += "✨"
                                    triggerTapBurst("✨")
                                }
                            )
                        }
                    }
                }
            }

            // ── Section 1: Color Themes & Wallpaper Presets ──
            item {
                StudioSectionHeader(
                    title = "1. Background & Theme Palette",
                    icon = Icons.Default.Palette
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(KeyboardTheme.values()) { theme ->
                        val isSelected = theme.id == selectedTheme.id
                        ThemePresetCard(
                            theme = theme,
                            isSelected = isSelected,
                            onClick = { selectedTheme = theme }
                        )
                    }
                }
            }

            // ── Section 2: Key Shape & Style ──
            item {
                StudioSectionHeader(
                    title = "2. Key Style & Geometry",
                    icon = Icons.Default.ColorLens
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeyShape.values().forEach { shape ->
                        val isSelected = shape == selectedKeyShape
                        KeyShapeCard(
                            shape = shape,
                            isSelected = isSelected,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedKeyShape = shape }
                        )
                    }
                }
            }

            // ── Section 3: Key Tap Animation FX ──
            item {
                StudioSectionHeader(
                    title = "3. Key Tap Particle FX",
                    icon = Icons.Default.AutoAwesome
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(TapEffect.values()) { effect ->
                        val isSelected = effect == selectedTapEffect
                        TapEffectChip(
                            effect = effect,
                            isSelected = isSelected,
                            onClick = {
                                selectedTapEffect = effect
                                triggerTapBurst(effect.icon)
                            }
                        )
                    }
                }
            }

            // ── Section 4: Key Click Sound FX ──
            item {
                StudioSectionHeader(
                    title = "4. Key Click Sound FX",
                    icon = Icons.Default.MusicNote
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(SoundFxType.values()) { sound ->
                        val isSelected = sound == selectedSoundFx
                        SoundFxChip(
                            sound = sound,
                            isSelected = isSelected,
                            onClick = {
                                selectedSoundFx = sound
                                playSoundAndHaptic(sound)
                            }
                        )
                    }
                }
            }

            // ── Section 5: Haptic & Sound Toggles ──
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Tactile Vibration Haptics",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Vibrate subtly on every keypress",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isVibrationEnabled,
                                onCheckedChange = { isVibrationEnabled = it }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Key Click Audio Feedback",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Play chosen sound FX on keystroke",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isSoundEnabled,
                                onCheckedChange = { isSoundEnabled = it }
                            )
                        }
                    }
                }
            }

            // ── Save Button ──
            item {
                Button(
                    onClick = { saveThemeConfiguration() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Save & Apply DIY Keyboard Theme ✨",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun PreviewKeyboardRow(
    keys: List<String>,
    theme: KeyboardTheme,
    shape: KeyShape,
    onKeyTap: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keys.forEach { key ->
            PreviewKeyButton(
                label = key,
                isAlt = false,
                theme = theme,
                shape = shape,
                modifier = Modifier.weight(1f),
                onClick = { onKeyTap(key) }
            )
        }
    }
}

@Composable
fun PreviewKeyButton(
    label: String,
    isAlt: Boolean,
    theme: KeyboardTheme,
    shape: KeyShape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = if (isAlt) Color(theme.keyAltBackgroundColor) else Color(theme.keyBackgroundColor)
    val cornerRadius = shape.cornerRadiusDp.dp

    Box(
        modifier = modifier
            .height(38.dp)
            .shadow(2.dp, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgColor)
            .then(
                if (shape == KeyShape.NEON_GLOW) {
                    Modifier.border(1.dp, Color(theme.accentColor), RoundedCornerShape(cornerRadius))
                } else Modifier
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = if (label.length > 2) 11.sp else 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(theme.keyTextColor)
        )
    }
}

@Composable
fun StudioSectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun ThemePresetCard(
    theme: KeyboardTheme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(130.dp)
            .height(115.dp)
            .clickable { onClick() }
            .then(
                if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Preview Swatch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(theme.backgroundColor))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp, 20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(theme.keyBackgroundColor)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("A", fontSize = 10.sp, color = Color(theme.keyTextColor), fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .size(24.dp, 20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(theme.accentColor)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✨", fontSize = 9.sp)
                    }
                }
            }

            Text(
                text = theme.displayName,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun KeyShapeCard(
    shape: KeyShape,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(75.dp)
            .clickable { onClick() }
            .then(
                if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp, 24.dp)
                    .clip(RoundedCornerShape(shape.cornerRadiusDp.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("K", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = shape.displayName.substringBefore(" "),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TapEffectChip(
    effect: TapEffect,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(effect.icon, fontSize = 14.sp)
            Text(
                text = effect.displayName,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SoundFxChip(
    sound: SoundFxType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(sound.icon, fontSize = 14.sp)
            Text(
                text = sound.displayName,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
