package com.example.keyboard

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmojiArtItem
import com.example.data.EmojiComboItem
import com.example.data.EmojiData
import com.example.data.FontStyle
import com.example.data.KaomojiData
import com.example.data.KeyShape
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardTheme
import com.example.data.LanguageItem
import com.example.data.NicknameGenerator
import com.example.data.SnippetEntity
import com.example.data.SoundFxType
import com.example.data.TapEffect
import com.example.data.TranslationEngine
import com.example.data.UnicodeFontData
import com.example.data.WordPredictionEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class KeyboardPanel {
    LETTERS,
    SYMBOLS_1,
    SYMBOLS_2,
    NUMBER_PAD,
    EMOJI,
    KAOMOJI,
    EMOJI_ART,
    NICKNAMES,
    SNIPPETS,
    THEMES,
    TRANSLATE
}

enum class ShiftState {
    OFF,
    SHIFTED,
    CAPS_LOCKED
}

@Composable
fun KeyboardLayoutView(
    preferences: KeyboardPreferences,
    fieldType: KeyboardFieldType = KeyboardFieldType.TEXT,
    actionLabel: String = "Enter",
    actionId: Int = 0,
    surroundingText: String = "",
    onKeyTyped: (String) -> Unit,
    onReplaceCurrentWord: (String) -> Unit = {},
    onDelete: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onSwitchIme: () -> Unit,
    onCloseKeyboard: () -> Unit,
    onFeedback: () -> Unit,
    snippetsList: List<SnippetEntity> = emptyList(),
    modifier: Modifier = Modifier
) {
    var activeTheme by remember { mutableStateOf(preferences.getTheme()) }
    var activeFont by remember { mutableStateOf(UnicodeFontData.getFontById(preferences.activeFontId)) }
    var currentPanel by remember {
        mutableStateOf(
            if (fieldType == KeyboardFieldType.NUMBER || fieldType == KeyboardFieldType.PHONE || fieldType == KeyboardFieldType.NUMBER_PIN) {
                KeyboardPanel.NUMBER_PAD
            } else {
                KeyboardPanel.LETTERS
            }
        )
    }
    var shiftState by remember { mutableStateOf(ShiftState.OFF) }
    var selectedEmojiCategory by remember { mutableStateOf(EmojiData.categories[0].id) }
    var selectedKaomojiGroup by remember { mutableStateOf(KaomojiData.groups[0].id) }
    var selectedArtCategory by remember { mutableStateOf("All") }
    var showFontRibbonInsteadOfSuggestions by remember { mutableStateOf(false) }

    // Translation State
    var sourceLang by remember { mutableStateOf(TranslationEngine.getLanguage(preferences.translateSourceLang)) }
    var targetLang by remember { mutableStateOf(TranslationEngine.getLanguage(preferences.translateTargetLang)) }
    var translateInputText by remember { mutableStateOf("") }
    var translatedResultText by remember { mutableStateOf("") }
    var isTranslating by remember { mutableStateOf(false) }

    // Dynamic Predictions
    val wordPredictions = remember(surroundingText) {
        WordPredictionEngine.getPredictions(surroundingText)
    }

    val keyShape = preferences.getKeyShape()
    val tapEffect = preferences.getTapEffect()

    // ToneGenerator for audio click FX
    val toneGenerator = remember {
        try {
            ToneGenerator(AudioManager.STREAM_SYSTEM, 60)
        } catch (_: Exception) {
            null
        }
    }

    fun playClickSound() {
        if (!preferences.soundEnabled) return
        try {
            val toneType = when (preferences.getSoundFx()) {
                SoundFxType.DEFAULT_CLICK -> ToneGenerator.TONE_PROP_BEEP
                SoundFxType.MECHANICAL -> ToneGenerator.TONE_PROP_PROMPT
                SoundFxType.WATER_DROP -> ToneGenerator.TONE_PROP_BEEP2
                SoundFxType.RETRO_8BIT -> ToneGenerator.TONE_DTMF_D
                SoundFxType.TYPEWRITER -> ToneGenerator.TONE_PROP_BEEP
                SoundFxType.BUBBLE_POP -> ToneGenerator.TONE_PROP_ACK
                SoundFxType.PIANO -> ToneGenerator.TONE_DTMF_1
                SoundFxType.NONE -> -1
            }
            if (toneType != -1) {
                toneGenerator?.startTone(toneType, 25)
            }
        } catch (_: Exception) {}
    }

    var lastTappedParticle by remember { mutableStateOf<String?>(null) }
    var particleTrigger by remember { mutableStateOf(0) }

    fun triggerTapEffect() {
        playClickSound()
        onFeedback()
        if (tapEffect != TapEffect.NONE) {
            val symbol = when (tapEffect) {
                TapEffect.HEARTS -> listOf("💖", "💕", "💘", "💗").random()
                TapEffect.STARS -> listOf("⭐", "🌟", "✨", "💫").random()
                TapEffect.FIRE -> listOf("🔥", "💥", "⚡", "✨").random()
                TapEffect.SPARKLES -> listOf("✨", "🌸", "🎀", "🪄").random()
                TapEffect.CYBER_BURST -> listOf("⚡", "🔮", "💎", "👾").random()
                TapEffect.CHERRY_BLOSSOM -> listOf("🌸", "🌺", "💮", "🍃").random()
                TapEffect.MUSIC_NOTES -> listOf("🎵", "🎶", "🎼", "🎸").random()
                TapEffect.NONE -> null
            }
            lastTappedParticle = symbol
            particleTrigger++
        }
    }

    // Auto translate when typing in translate mode
    LaunchedEffect(translateInputText, sourceLang, targetLang) {
        if (translateInputText.isBlank()) {
            translatedResultText = ""
            return@LaunchedEffect
        }
        isTranslating = true
        delay(300) // Debounce
        val result = TranslationEngine.translate(
            text = translateInputText,
            fromLang = sourceLang.code,
            toLang = targetLang.code
        )
        translatedResultText = result
        isTranslating = false
    }

    val bgColor = Color(activeTheme.backgroundColor)
    val keyBgColor = Color(activeTheme.keyBackgroundColor)
    val keyAltBgColor = Color(activeTheme.keyAltBackgroundColor)
    val keyTextColor = Color(activeTheme.keyTextColor)
    val accentColor = Color(activeTheme.accentColor)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .testTag("adi_roy_keyboard_root"),
        color = bgColor
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── Top Navigation & Category Toolbar ──
                KeyboardTopBar(
                    currentPanel = currentPanel,
                    onPanelSelected = { panel ->
                        triggerTapEffect()
                        currentPanel = panel
                    },
                    onCloseKeyboard = onCloseKeyboard,
                    keyTextColor = keyTextColor,
                    accentColor = accentColor,
                    keyAltBgColor = keyAltBgColor
                )

                Spacer(modifier = Modifier.height(3.dp))

                // ── Smart Suggestions & Font Ribbon Switcher Bar ──
                if (currentPanel == KeyboardPanel.LETTERS) {
                    SuggestionOrFontBar(
                        showFontRibbon = showFontRibbonInsteadOfSuggestions,
                        onToggleMode = {
                            showFontRibbonInsteadOfSuggestions = !showFontRibbonInsteadOfSuggestions
                        },
                        predictions = wordPredictions,
                        onSuggestionClicked = { word ->
                            triggerTapEffect()
                            onReplaceCurrentWord(word)
                        },
                        activeFont = activeFont,
                        onFontSelected = { font ->
                            triggerTapEffect()
                            activeFont = font
                            preferences.activeFontId = font.id
                        },
                        keyBgColor = keyBgColor,
                        keyAltBgColor = keyAltBgColor,
                        keyTextColor = keyTextColor,
                        accentColor = accentColor
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }

                // ── Main Content Area ──
                when (currentPanel) {
                    KeyboardPanel.LETTERS -> {
                        LettersMatrix(
                            activeFont = activeFont,
                            shiftState = shiftState,
                            keyBgColor = keyBgColor,
                            keyAltBgColor = keyAltBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor,
                            keyShape = keyShape,
                            showNumberRow = preferences.numberRowEnabled,
                            onCharTyped = { charStr ->
                                triggerTapEffect()
                                onKeyTyped(charStr)
                                if (shiftState == ShiftState.SHIFTED) {
                                    shiftState = ShiftState.OFF
                                }
                            },
                            onShiftClicked = {
                                triggerTapEffect()
                                shiftState = when (shiftState) {
                                    ShiftState.OFF -> ShiftState.SHIFTED
                                    ShiftState.SHIFTED -> ShiftState.CAPS_LOCKED
                                    ShiftState.CAPS_LOCKED -> ShiftState.OFF
                                }
                            },
                            onDelete = {
                                triggerTapEffect()
                                onDelete()
                            }
                        )
                    }
                    KeyboardPanel.NUMBER_PAD -> {
                        NumberDialerPad(
                            keyBgColor = keyBgColor,
                            keyAltBgColor = keyAltBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor,
                            keyShape = keyShape,
                            onCharTyped = { charStr ->
                                triggerTapEffect()
                                onKeyTyped(charStr)
                            },
                            onDelete = {
                                triggerTapEffect()
                                onDelete()
                            },
                            onEnter = {
                                triggerTapEffect()
                                onEnter()
                            },
                            onReturnToLetters = {
                                triggerTapEffect()
                                currentPanel = KeyboardPanel.LETTERS
                            }
                        )
                    }
                    KeyboardPanel.SYMBOLS_1 -> {
                        SymbolsMatrix(
                            isPage2 = false,
                            keyBgColor = keyBgColor,
                            keyAltBgColor = keyAltBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor,
                            keyShape = keyShape,
                            onCharTyped = { charStr ->
                                triggerTapEffect()
                                onKeyTyped(charStr)
                            },
                            onSwitchPage = {
                                triggerTapEffect()
                                currentPanel = KeyboardPanel.SYMBOLS_2
                            },
                            onDelete = {
                                triggerTapEffect()
                                onDelete()
                            }
                        )
                    }
                    KeyboardPanel.SYMBOLS_2 -> {
                        SymbolsMatrix(
                            isPage2 = true,
                            keyBgColor = keyBgColor,
                            keyAltBgColor = keyAltBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor,
                            keyShape = keyShape,
                            onCharTyped = { charStr ->
                                triggerTapEffect()
                                onKeyTyped(charStr)
                            },
                            onSwitchPage = {
                                triggerTapEffect()
                                currentPanel = KeyboardPanel.SYMBOLS_1
                            },
                            onDelete = {
                                triggerTapEffect()
                                onDelete()
                            }
                        )
                    }
                    KeyboardPanel.TRANSLATE -> {
                        LiveTranslatorKeyboardPanel(
                            sourceLang = sourceLang,
                            targetLang = targetLang,
                            onSourceLangChange = {
                                sourceLang = it
                                preferences.translateSourceLang = it.code
                            },
                            onTargetLangChange = {
                                targetLang = it
                                preferences.translateTargetLang = it.code
                            },
                            onSwapLangs = {
                                val temp = sourceLang
                                sourceLang = targetLang
                                targetLang = temp
                                preferences.translateSourceLang = sourceLang.code
                                preferences.translateTargetLang = targetLang.code
                            },
                            inputText = translateInputText,
                            onInputTextChange = { translateInputText = it },
                            translatedText = translatedResultText,
                            isTranslating = isTranslating,
                            onCommitTranslation = { textToCommit ->
                                triggerTapEffect()
                                onKeyTyped(textToCommit)
                                translateInputText = ""
                                translatedResultText = ""
                            },
                            keyBgColor = keyBgColor,
                            keyAltBgColor = keyAltBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor
                        )
                    }
                    KeyboardPanel.EMOJI -> {
                        EmojiGridPanel(
                            selectedCategory = selectedEmojiCategory,
                            onCategorySelected = {
                                triggerTapEffect()
                                selectedEmojiCategory = it
                            },
                            onEmojiSelected = { emoji ->
                                triggerTapEffect()
                                onKeyTyped(emoji)
                            },
                            keyBgColor = keyBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor
                        )
                    }
                    KeyboardPanel.KAOMOJI -> {
                        KaomojiPanel(
                            selectedGroup = selectedKaomojiGroup,
                            onGroupSelected = {
                                triggerTapEffect()
                                selectedKaomojiGroup = it
                            },
                            onKaomojiSelected = { kaomoji ->
                                triggerTapEffect()
                                onKeyTyped(kaomoji)
                            },
                            keyBgColor = keyBgColor,
                            keyAltBgColor = keyAltBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor
                        )
                    }
                    KeyboardPanel.EMOJI_ART -> {
                        EmojiArtKeyboardPanel(
                            selectedCategory = selectedArtCategory,
                            onCategorySelected = {
                                triggerTapEffect()
                                selectedArtCategory = it
                            },
                            onArtSelected = { art ->
                                triggerTapEffect()
                                onKeyTyped(art)
                            },
                            keyBgColor = keyBgColor,
                            keyAltBgColor = keyAltBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor
                        )
                    }
                    KeyboardPanel.NICKNAMES -> {
                        NicknamesKeyboardPanel(
                            onNicknameSelected = { tag ->
                                triggerTapEffect()
                                onKeyTyped(tag)
                            },
                            keyBgColor = keyBgColor,
                            keyAltBgColor = keyAltBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor
                        )
                    }
                    KeyboardPanel.SNIPPETS -> {
                        SnippetsPanel(
                            snippetsList = snippetsList,
                            onSnippetSelected = { snippet ->
                                triggerTapEffect()
                                onKeyTyped(snippet)
                            },
                            keyBgColor = keyBgColor,
                            keyTextColor = keyTextColor,
                            accentColor = accentColor
                        )
                    }
                    KeyboardPanel.THEMES -> {
                        ThemesPickerPanel(
                            currentTheme = activeTheme,
                            onSelectTheme = { theme ->
                                triggerTapEffect()
                                activeTheme = theme
                                preferences.themeId = theme.id
                            },
                            keyTextColor = keyTextColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // ── Bottom System Row with Field Awareness (Email, URL, Standard) ──
                if (currentPanel != KeyboardPanel.NUMBER_PAD) {
                    BottomSystemRow(
                        currentPanel = currentPanel,
                        fieldType = fieldType,
                        activeFont = activeFont,
                        actionLabel = actionLabel,
                        keyBgColor = keyBgColor,
                        keyAltBgColor = keyAltBgColor,
                        keyTextColor = keyTextColor,
                        accentColor = accentColor,
                        keyShape = keyShape,
                        onPanelChange = { panel ->
                            triggerTapEffect()
                            currentPanel = panel
                        },
                        onSpace = {
                            triggerTapEffect()
                            onSpace()
                        },
                        onEnter = {
                            triggerTapEffect()
                            onEnter()
                        },
                        onSwitchIme = {
                            triggerTapEffect()
                            onSwitchIme()
                        },
                        onPunctuation = { punct ->
                            triggerTapEffect()
                            onKeyTyped(punct)
                        }
                    )
                }
            }

            // Tap Particle Float Effect
            lastTappedParticle?.let { particle ->
                FloatingParticleView(
                    particle = particle,
                    trigger = particleTrigger
                )
            }
        }
    }
}

@Composable
fun SuggestionOrFontBar(
    showFontRibbon: Boolean,
    onToggleMode: () -> Unit,
    predictions: List<String>,
    onSuggestionClicked: (String) -> Unit,
    activeFont: FontStyle,
    onFontSelected: (FontStyle) -> Unit,
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(keyAltBgColor.copy(alpha = 0.4f))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Toggle Switch button
        Box(
            modifier = Modifier
                .height(28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (showFontRibbon) accentColor else keyAltBgColor)
                .clickable { onToggleMode() }
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (showFontRibbon) "𝕬 Fonts" else "✨ Smart",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (showFontRibbon) Color.White else keyTextColor
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        if (showFontRibbon) {
            // Font selector ribbon
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(UnicodeFontData.fontStyles) { font ->
                    val isSelected = font.id == activeFont.id
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) accentColor else keyBgColor)
                            .clickable { onFontSelected(font) }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = font.name,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else keyTextColor,
                            maxLines = 1
                        )
                    }
                }
            }
        } else {
            // Autocomplete prediction candidates
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(predictions) { candidate ->
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(keyBgColor)
                            .clickable { onSuggestionClicked(candidate) }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = candidate,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = keyTextColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveTranslatorKeyboardPanel(
    sourceLang: LanguageItem,
    targetLang: LanguageItem,
    onSourceLangChange: (LanguageItem) -> Unit,
    onTargetLangChange: (LanguageItem) -> Unit,
    onSwapLangs: () -> Unit,
    inputText: String,
    onInputTextChange: (String) -> Unit,
    translatedText: String,
    isTranslating: Boolean,
    onCommitTranslation: (String) -> Unit,
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color
) {
    var showSourceDropdown by remember { mutableStateOf(false) }
    var showTargetDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Language Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Source Language Pill
            Box {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(keyAltBgColor)
                        .clickable { showSourceDropdown = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${sourceLang.flag} ${sourceLang.name} ▾",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = keyTextColor
                    )
                }
                DropdownMenu(
                    expanded = showSourceDropdown,
                    onDismissRequest = { showSourceDropdown = false }
                ) {
                    TranslationEngine.supportedLanguages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text("${lang.flag} ${lang.name}") },
                            onClick = {
                                onSourceLangChange(lang)
                                showSourceDropdown = false
                            }
                        )
                    }
                }
            }

            // Swap Button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentColor)
                    .clickable { onSwapLangs() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "Swap Languages",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Target Language Pill
            Box {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(keyAltBgColor)
                        .clickable { showTargetDropdown = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${targetLang.flag} ${targetLang.name} ▾",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = keyTextColor
                    )
                }
                DropdownMenu(
                    expanded = showTargetDropdown,
                    onDismissRequest = { showTargetDropdown = false }
                ) {
                    TranslationEngine.supportedLanguages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text("${lang.flag} ${lang.name}") },
                            onClick = {
                                onTargetLangChange(lang)
                                showTargetDropdown = false
                            }
                        )
                    }
                }
            }
        }

        // Live Translation Input Box
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputTextChange,
            placeholder = { Text("Type sentence to translate...", fontSize = 12.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = keyBgColor,
                unfocusedContainerColor = keyBgColor,
                focusedTextColor = keyTextColor,
                unfocusedTextColor = keyTextColor,
                focusedIndicatorColor = accentColor,
                unfocusedIndicatorColor = keyAltBgColor
            ),
            trailingIcon = {
                if (inputText.isNotEmpty()) {
                    IconButton(onClick = { onInputTextChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = keyTextColor, modifier = Modifier.size(16.dp))
                    }
                }
            },
            singleLine = true
        )

        // Translation Result Card with Send/Commit Button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = keyAltBgColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Translation (${targetLang.name}):",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (isTranslating) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = accentColor)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Translating...", fontSize = 12.sp, color = keyTextColor.copy(alpha = 0.7f))
                        }
                    } else {
                        Text(
                            text = if (translatedText.isNotEmpty()) translatedText else "...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = keyTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (translatedText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor)
                            .clickable { onCommitTranslation(translatedText) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Send", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NumberDialerPad(
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color,
    keyShape: KeyShape,
    onCharTyped: (String) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    onReturnToLetters: () -> Unit
) {
    val shape = getShapeFromPreference(keyShape)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Row 1: 1, 2, 3, Delete
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("1", "2", "3").forEach { num ->
                KeyButton(
                    text = num,
                    modifier = Modifier.weight(1f),
                    bgColor = keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    fontSize = 22.sp,
                    onClick = { onCharTyped(num) }
                )
            }
            RepeatableDeleteButton(
                modifier = Modifier.weight(1f),
                bgColor = keyAltBgColor,
                iconColor = keyTextColor,
                shape = shape,
                onDelete = onDelete
            )
        }

        // Row 2: 4, 5, 6, +
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("4", "5", "6", "+").forEach { sym ->
                KeyButton(
                    text = sym,
                    modifier = Modifier.weight(1f),
                    bgColor = if (sym == "+") keyAltBgColor else keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    fontSize = 22.sp,
                    onClick = { onCharTyped(sym) }
                )
            }
        }

        // Row 3: 7, 8, 9, -
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("7", "8", "9", "-").forEach { sym ->
                KeyButton(
                    text = sym,
                    modifier = Modifier.weight(1f),
                    bgColor = if (sym == "-") keyAltBgColor else keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    fontSize = 22.sp,
                    onClick = { onCharTyped(sym) }
                )
            }
        }

        // Row 4: ABC, 0, ., Done/Enter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KeyButton(
                text = "ABC",
                modifier = Modifier.weight(1f),
                bgColor = keyAltBgColor,
                textColor = accentColor,
                shape = shape,
                fontSize = 16.sp,
                onClick = onReturnToLetters
            )
            KeyButton(
                text = "0",
                modifier = Modifier.weight(1f),
                bgColor = keyBgColor,
                textColor = keyTextColor,
                shape = shape,
                fontSize = 22.sp,
                onClick = { onCharTyped("0") }
            )
            KeyButton(
                text = ".",
                modifier = Modifier.weight(1f),
                bgColor = keyBgColor,
                textColor = keyTextColor,
                shape = shape,
                fontSize = 22.sp,
                onClick = { onCharTyped(".") }
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(shape)
                    .background(accentColor)
                    .clickable { onEnter() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Done",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun FloatingParticleView(particle: String, trigger: Int) {
    var isVisible by remember(trigger) { mutableStateOf(true) }
    val offsetY = remember(trigger) { Animatable(0f) }
    val alphaVal = remember(trigger) { Animatable(1f) }

    LaunchedEffect(trigger) {
        offsetY.snapTo(0f)
        alphaVal.snapTo(1f)
        isVisible = true
        launch {
            offsetY.animateTo(-60f, animationSpec = tween(400))
        }
        launch {
            alphaVal.animateTo(0f, animationSpec = tween(400))
            isVisible = false
        }
    }

    if (isVisible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = particle,
                fontSize = 32.sp,
                modifier = Modifier
                    .offset(y = offsetY.value.dp)
                    .alpha(alphaVal.value)
            )
        }
    }
}

fun getShapeFromPreference(shapeType: KeyShape): Shape {
    return when (shapeType) {
        KeyShape.ROUNDED_RECT -> RoundedCornerShape(8.dp)
        KeyShape.FULL_ROUND -> RoundedCornerShape(16.dp)
        KeyShape.PILL -> RoundedCornerShape(24.dp)
        KeyShape.SQUARE -> RoundedCornerShape(4.dp)
        KeyShape.NEON_GLOW -> RoundedCornerShape(10.dp)
        KeyShape.SHADOW_3D -> RoundedCornerShape(12.dp)
    }
}

@Composable
fun KeyboardTopBar(
    currentPanel: KeyboardPanel,
    onPanelSelected: (KeyboardPanel) -> Unit,
    onCloseKeyboard: () -> Unit,
    keyTextColor: Color,
    accentColor: Color,
    keyAltBgColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Mode Selectors
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    TopBarChip(
                        text = "🌐 Translate",
                        isSelected = currentPanel == KeyboardPanel.TRANSLATE,
                        textColor = keyTextColor,
                        accentColor = accentColor,
                        bgColor = keyAltBgColor,
                        onClick = { onPanelSelected(KeyboardPanel.TRANSLATE) }
                    )
                }
                item {
                    TopBarChip(
                        text = "𝕬 Fonts",
                        isSelected = currentPanel == KeyboardPanel.LETTERS,
                        textColor = keyTextColor,
                        accentColor = accentColor,
                        bgColor = keyAltBgColor,
                        onClick = { onPanelSelected(KeyboardPanel.LETTERS) }
                    )
                }
                item {
                    TopBarChip(
                        text = "123 Num",
                        isSelected = currentPanel == KeyboardPanel.NUMBER_PAD,
                        textColor = keyTextColor,
                        accentColor = accentColor,
                        bgColor = keyAltBgColor,
                        onClick = { onPanelSelected(KeyboardPanel.NUMBER_PAD) }
                    )
                }
                item {
                    TopBarChip(
                        text = "😀 Emojis",
                        isSelected = currentPanel == KeyboardPanel.EMOJI,
                        textColor = keyTextColor,
                        accentColor = accentColor,
                        bgColor = keyAltBgColor,
                        onClick = { onPanelSelected(KeyboardPanel.EMOJI) }
                    )
                }
                item {
                    TopBarChip(
                        text = "🌸 Kaomoji",
                        isSelected = currentPanel == KeyboardPanel.KAOMOJI,
                        textColor = keyTextColor,
                        accentColor = accentColor,
                        bgColor = keyAltBgColor,
                        onClick = { onPanelSelected(KeyboardPanel.KAOMOJI) }
                    )
                }
                item {
                    TopBarChip(
                        text = "✨ Art/Combos",
                        isSelected = currentPanel == KeyboardPanel.EMOJI_ART,
                        textColor = keyTextColor,
                        accentColor = accentColor,
                        bgColor = keyAltBgColor,
                        onClick = { onPanelSelected(KeyboardPanel.EMOJI_ART) }
                    )
                }
                item {
                    TopBarChip(
                        text = "🎮 Tags",
                        isSelected = currentPanel == KeyboardPanel.NICKNAMES,
                        textColor = keyTextColor,
                        accentColor = accentColor,
                        bgColor = keyAltBgColor,
                        onClick = { onPanelSelected(KeyboardPanel.NICKNAMES) }
                    )
                }
                item {
                    TopBarChip(
                        text = "📋 Snippets",
                        isSelected = currentPanel == KeyboardPanel.SNIPPETS,
                        textColor = keyTextColor,
                        accentColor = accentColor,
                        bgColor = keyAltBgColor,
                        onClick = { onPanelSelected(KeyboardPanel.SNIPPETS) }
                    )
                }
            }

            // Quick Theme & Dismiss actions
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (currentPanel == KeyboardPanel.THEMES) accentColor else keyAltBgColor.copy(alpha = 0.5f))
                        .clickable { onPanelSelected(KeyboardPanel.THEMES) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Themes",
                        tint = if (currentPanel == KeyboardPanel.THEMES) Color.White else keyTextColor,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(keyAltBgColor.copy(alpha = 0.5f))
                        .clickable { onCloseKeyboard() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardHide,
                        contentDescription = "Hide Keyboard",
                        tint = keyTextColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TopBarChip(
    text: String,
    isSelected: Boolean,
    textColor: Color,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) accentColor else bgColor.copy(alpha = 0.6f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else textColor
        )
    }
}

@Composable
fun LettersMatrix(
    activeFont: FontStyle,
    shiftState: ShiftState,
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color,
    keyShape: KeyShape,
    showNumberRow: Boolean,
    onCharTyped: (String) -> Unit,
    onShiftClicked: () -> Unit,
    onDelete: () -> Unit
) {
    val row0 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val row1 = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P")
    val row2 = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
    val row3 = listOf("Z", "X", "C", "V", "B", "N", "M")

    val isUppercase = shiftState != ShiftState.OFF
    val shape = getShapeFromPreference(keyShape)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Number Row
        if (showNumberRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row0.forEach { numChar ->
                    val styledNum = activeFont.transform(numChar)
                    KeyButton(
                        text = styledNum,
                        modifier = Modifier.weight(1f),
                        bgColor = keyBgColor,
                        textColor = keyTextColor,
                        shape = shape,
                        height = 36.dp,
                        fontSize = 14.sp,
                        onClick = { onCharTyped(styledNum) }
                    )
                }
            }
        }

        // Row 1 (Q-P)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row1.forEach { letter ->
                val targetChar = if (isUppercase) letter[0] else letter[0].lowercaseChar()
                val styledText = activeFont.transformChar(targetChar)
                KeyButton(
                    text = styledText,
                    modifier = Modifier.weight(1f),
                    bgColor = keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    height = 42.dp,
                    fontSize = 17.sp,
                    onClick = { onCharTyped(styledText) }
                )
            }
        }

        // Row 2 (A-L) with side spacers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Spacer(modifier = Modifier.weight(0.5f))
            row2.forEach { letter ->
                val targetChar = if (isUppercase) letter[0] else letter[0].lowercaseChar()
                val styledText = activeFont.transformChar(targetChar)
                KeyButton(
                    text = styledText,
                    modifier = Modifier.weight(1f),
                    bgColor = keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    height = 42.dp,
                    fontSize = 17.sp,
                    onClick = { onCharTyped(styledText) }
                )
            }
            Spacer(modifier = Modifier.weight(0.5f))
        }

        // Row 3 (Shift, Z-M, Delete)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val shiftBg = when (shiftState) {
                ShiftState.CAPS_LOCKED -> accentColor
                ShiftState.SHIFTED -> keyAltBgColor
                ShiftState.OFF -> keyAltBgColor
            }
            val shiftIconColor = when (shiftState) {
                ShiftState.CAPS_LOCKED -> Color.White
                ShiftState.SHIFTED -> accentColor
                ShiftState.OFF -> keyTextColor
            }

            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .height(42.dp)
                    .clip(shape)
                    .background(shiftBg)
                    .clickable { onShiftClicked() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Shift",
                    tint = shiftIconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Letters Z-M
            row3.forEach { letter ->
                val targetChar = if (isUppercase) letter[0] else letter[0].lowercaseChar()
                val styledText = activeFont.transformChar(targetChar)
                KeyButton(
                    text = styledText,
                    modifier = Modifier.weight(1f),
                    bgColor = keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    height = 42.dp,
                    fontSize = 17.sp,
                    onClick = { onCharTyped(styledText) }
                )
            }

            RepeatableDeleteButton(
                modifier = Modifier.weight(1.3f),
                bgColor = keyAltBgColor,
                iconColor = keyTextColor,
                shape = shape,
                onDelete = onDelete
            )
        }
    }
}

@Composable
fun SymbolsMatrix(
    isPage2: Boolean,
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color,
    keyShape: KeyShape,
    onCharTyped: (String) -> Unit,
    onSwitchPage: () -> Unit,
    onDelete: () -> Unit
) {
    val page1Row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val page1Row2 = listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\"")
    val page1Row3 = listOf(".", ",", "?", "!", "'")

    val page2Row1 = listOf("[", "]", "{", "}", "#", "%", "^", "*", "+", "=")
    val page2Row2 = listOf("_", "\\", "|", "~", "<", ">", "€", "£", "¥", "•")
    val page2Row3 = listOf(".", ",", "?", "!", "'")

    val row1 = if (isPage2) page2Row1 else page1Row1
    val row2 = if (isPage2) page2Row2 else page1Row2
    val row3 = if (isPage2) page2Row3 else page1Row3
    val shape = getShapeFromPreference(keyShape)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row1.forEach { sym ->
                KeyButton(
                    text = sym,
                    modifier = Modifier.weight(1f),
                    bgColor = keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    height = 42.dp,
                    fontSize = 17.sp,
                    onClick = { onCharTyped(sym) }
                )
            }
        }

        // Row 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row2.forEach { sym ->
                KeyButton(
                    text = sym,
                    modifier = Modifier.weight(1f),
                    bgColor = keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    height = 42.dp,
                    fontSize = 17.sp,
                    onClick = { onCharTyped(sym) }
                )
            }
        }

        // Row 3: Page Switcher | Symbols | Delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeyButton(
                text = if (isPage2) "1/2" else "2/2",
                modifier = Modifier.weight(1.4f),
                bgColor = keyAltBgColor,
                textColor = keyTextColor,
                shape = shape,
                height = 42.dp,
                fontSize = 14.sp,
                onClick = onSwitchPage
            )

            row3.forEach { sym ->
                KeyButton(
                    text = sym,
                    modifier = Modifier.weight(1f),
                    bgColor = keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    height = 42.dp,
                    fontSize = 17.sp,
                    onClick = { onCharTyped(sym) }
                )
            }

            RepeatableDeleteButton(
                modifier = Modifier.weight(1.4f),
                bgColor = keyAltBgColor,
                iconColor = keyTextColor,
                shape = shape,
                onDelete = onDelete
            )
        }
    }
}

@Composable
fun EmojiGridPanel(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onEmojiSelected: (String) -> Unit,
    keyBgColor: Color,
    keyTextColor: Color,
    accentColor: Color
) {
    val category = EmojiData.categories.firstOrNull { it.id == selectedCategory } ?: EmojiData.categories[0]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        // Category Tabs
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(EmojiData.categories) { cat ->
                val isSelected = cat.id == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accentColor else keyBgColor.copy(alpha = 0.5f))
                        .clickable { onCategorySelected(cat.id) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${cat.icon} ${cat.name}",
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else keyTextColor
                    )
                }
            }
        }

        // Emoji Grid
        Box(modifier = Modifier.weight(1f)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(8),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(category.emojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(keyBgColor.copy(alpha = 0.5f))
                            .clickable { onEmojiSelected(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun KaomojiPanel(
    selectedGroup: String,
    onGroupSelected: (String) -> Unit,
    onKaomojiSelected: (String) -> Unit,
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color
) {
    val group = KaomojiData.groups.firstOrNull { it.id == selectedGroup } ?: KaomojiData.groups[0]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        // Group Selector Tabs
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(KaomojiData.groups) { grp ->
                val isSelected = grp.id == selectedGroup
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accentColor else keyAltBgColor)
                        .clickable { onGroupSelected(grp.id) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${grp.name} ${grp.icon}",
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else keyTextColor
                    )
                }
            }
        }

        // Kaomoji Chips Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(group.items) { kaomoji ->
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(keyBgColor)
                        .clickable { onKaomojiSelected(kaomoji) }
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = kaomoji,
                        fontSize = 13.sp,
                        color = keyTextColor,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun EmojiArtKeyboardPanel(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onArtSelected: (String) -> Unit,
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color
) {
    val categories = listOf("All", "Love", "Party", "Gaming", "Aesthetic", "Cute", "Mood")

    val combos: List<EmojiComboItem> = if (selectedCategory == "All") {
        EmojiData.emojiCombos
    } else {
        EmojiData.emojiCombos.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val artPieces: List<EmojiArtItem> = if (selectedCategory == "All") {
        EmojiData.emojiArts
    } else {
        EmojiData.emojiArts.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(categories) { cat ->
                val isSelected = cat == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accentColor else keyAltBgColor)
                        .clickable { onCategorySelected(cat) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else keyTextColor
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(combos) { combo ->
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(keyBgColor)
                        .clickable { onArtSelected(combo.combo) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = combo.combo,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = combo.title,
                            fontSize = 9.sp,
                            color = keyTextColor.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            items(artPieces) { art ->
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(keyBgColor)
                        .clickable { onArtSelected(art.art) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = art.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = art.art.take(15) + "...",
                            fontSize = 9.sp,
                            color = keyTextColor.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NicknamesKeyboardPanel(
    onNicknameSelected: (String) -> Unit,
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color
) {
    val sampleTags: List<String> = remember {
        NicknameGenerator.generateVariations("AdiRoy") +
                NicknameGenerator.generateVariations("VIP") +
                NicknameGenerator.generateVariations("Gamer") +
                NicknameGenerator.generateVariations("Legend")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(2.dp)
    ) {
        Text(
            text = "Adi Roy Gamer Tags & Bio Styles (Tap to insert)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 2.dp, horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(sampleTags) { tag ->
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(keyBgColor)
                        .clickable { onNicknameSelected(tag) }
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tag,
                        fontSize = 12.sp,
                        color = keyTextColor,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SnippetsPanel(
    snippetsList: List<SnippetEntity>,
    onSnippetSelected: (String) -> Unit,
    keyBgColor: Color,
    keyTextColor: Color,
    accentColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(4.dp)
    ) {
        Text(
            text = "Saved Snippets & Text Art (Tap to Paste)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = keyTextColor,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(snippetsList) { snippet ->
                Box(
                    modifier = Modifier
                        .height(52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(keyBgColor)
                        .clickable { onSnippetSelected(snippet.content) }
                        .padding(6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = snippet.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = snippet.content,
                            fontSize = 10.sp,
                            color = keyTextColor.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            items(KaomojiData.decorators) { decor ->
                Box(
                    modifier = Modifier
                        .height(52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(keyBgColor)
                        .clickable { onSnippetSelected(decor.content) }
                        .padding(6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = decor.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            maxLines = 1
                        )
                        Text(
                            text = decor.content,
                            fontSize = 10.sp,
                            color = keyTextColor.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ThemesPickerPanel(
    currentTheme: KeyboardTheme,
    onSelectTheme: (KeyboardTheme) -> Unit,
    keyTextColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(4.dp)
    ) {
        Text(
            text = "Select Keyboard Theme",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = keyTextColor,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(KeyboardTheme.values()) { theme ->
                val isSelected = theme.id == currentTheme.id
                Box(
                    modifier = Modifier
                        .height(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(theme.backgroundColor))
                        .clickable { onSelectTheme(theme) }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = theme.displayName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = Color(theme.keyTextColor)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color(theme.accentColor),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomSystemRow(
    currentPanel: KeyboardPanel,
    fieldType: KeyboardFieldType,
    activeFont: FontStyle,
    actionLabel: String,
    keyBgColor: Color,
    keyAltBgColor: Color,
    keyTextColor: Color,
    accentColor: Color,
    keyShape: KeyShape,
    onPanelChange: (KeyboardPanel) -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onSwitchIme: () -> Unit,
    onPunctuation: (String) -> Unit
) {
    val shape = getShapeFromPreference(keyShape)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isSymbols = currentPanel == KeyboardPanel.SYMBOLS_1 || currentPanel == KeyboardPanel.SYMBOLS_2
        KeyButton(
            text = if (isSymbols) "ABC" else "?123",
            modifier = Modifier.weight(1.2f),
            bgColor = keyAltBgColor,
            textColor = keyTextColor,
            shape = shape,
            fontSize = 14.sp,
            onClick = {
                if (isSymbols) {
                    onPanelChange(KeyboardPanel.LETTERS)
                } else {
                    onPanelChange(KeyboardPanel.SYMBOLS_1)
                }
            }
        )

        // Globe / Next Keyboard Switcher key
        Box(
            modifier = Modifier
                .weight(0.9f)
                .height(44.dp)
                .clip(shape)
                .background(keyAltBgColor)
                .clickable { onSwitchIme() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = "Switch Keyboard",
                tint = keyTextColor,
                modifier = Modifier.size(18.dp)
            )
        }

        // Emoji Toggle Key
        Box(
            modifier = Modifier
                .weight(0.9f)
                .height(44.dp)
                .clip(shape)
                .background(keyAltBgColor)
                .clickable {
                    if (currentPanel == KeyboardPanel.EMOJI) {
                        onPanelChange(KeyboardPanel.LETTERS)
                    } else {
                        onPanelChange(KeyboardPanel.EMOJI)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "😎", fontSize = 17.sp)
        }

        // Field Specific Row Layout
        when (fieldType) {
            KeyboardFieldType.EMAIL -> {
                KeyButton(
                    text = "@",
                    modifier = Modifier.weight(0.9f),
                    bgColor = keyBgColor,
                    textColor = accentColor,
                    shape = shape,
                    fontSize = 16.sp,
                    onClick = { onPunctuation("@") }
                )
                Box(
                    modifier = Modifier
                        .weight(2.4f)
                        .height(44.dp)
                        .clip(shape)
                        .background(keyBgColor)
                        .clickable { onSpace() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "space",
                        fontSize = 12.sp,
                        color = keyTextColor.copy(alpha = 0.6f)
                    )
                }
                KeyButton(
                    text = ".com",
                    modifier = Modifier.weight(1.2f),
                    bgColor = keyAltBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    fontSize = 12.sp,
                    onClick = { onPunctuation(".com") }
                )
            }
            KeyboardFieldType.URI -> {
                KeyButton(
                    text = "/",
                    modifier = Modifier.weight(0.8f),
                    bgColor = keyBgColor,
                    textColor = accentColor,
                    shape = shape,
                    fontSize = 16.sp,
                    onClick = { onPunctuation("/") }
                )
                Box(
                    modifier = Modifier
                        .weight(2.4f)
                        .height(44.dp)
                        .clip(shape)
                        .background(keyBgColor)
                        .clickable { onSpace() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "space",
                        fontSize = 12.sp,
                        color = keyTextColor.copy(alpha = 0.6f)
                    )
                }
                KeyButton(
                    text = ".com",
                    modifier = Modifier.weight(1.2f),
                    bgColor = keyAltBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    fontSize = 12.sp,
                    onClick = { onPunctuation(".com") }
                )
            }
            else -> {
                // Standard spacebar
                Box(
                    modifier = Modifier
                        .weight(3.4f)
                        .height(44.dp)
                        .clip(shape)
                        .background(keyBgColor)
                        .clickable { onSpace() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (activeFont.id == "normal") "space" else "space • ${activeFont.name}",
                        fontSize = 12.sp,
                        color = keyTextColor.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                KeyButton(
                    text = ".",
                    modifier = Modifier.weight(0.9f),
                    bgColor = keyBgColor,
                    textColor = keyTextColor,
                    shape = shape,
                    fontSize = 16.sp,
                    onClick = { onPunctuation(".") }
                )
            }
        }

        // Action / Enter Key (Dynamic icon & color)
        Box(
            modifier = Modifier
                .weight(1.4f)
                .height(44.dp)
                .clip(shape)
                .background(accentColor)
                .clickable { onEnter() },
            contentAlignment = Alignment.Center
        ) {
            when (actionLabel.lowercase()) {
                "search" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                "send" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                "go" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Go", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                "done" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                else -> {
                    Text(
                        text = actionLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun KeyButton(
    text: String,
    modifier: Modifier = Modifier,
    bgColor: Color,
    textColor: Color,
    shape: Shape = RoundedCornerShape(6.dp),
    height: Dp = 42.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 16.sp,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(bgColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun RepeatableDeleteButton(
    modifier: Modifier = Modifier,
    bgColor: Color,
    iconColor: Color,
    shape: Shape = RoundedCornerShape(6.dp),
    onDelete: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            onDelete()
            delay(400)
            while (isActive && isPressed) {
                onDelete()
                delay(60)
            }
        }
    }

    Box(
        modifier = modifier
            .height(42.dp)
            .clip(shape)
            .background(bgColor)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Backspace,
            contentDescription = "Backspace",
            tint = iconColor,
            modifier = Modifier.size(18.dp)
        )
    }
}
