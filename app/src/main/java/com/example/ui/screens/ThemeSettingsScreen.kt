package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardTheme
import com.example.keyboard.KeyboardLayoutView

@Composable
fun ThemeSettingsScreen(
    preferences: KeyboardPreferences,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }

    var currentTheme by remember { mutableStateOf(preferences.getTheme()) }
    var vibrationEnabled by remember { mutableStateOf(preferences.vibrationEnabled) }
    var soundEnabled by remember { mutableStateOf(preferences.soundEnabled) }
    var numberRowEnabled by remember { mutableStateOf(preferences.numberRowEnabled) }
    var previewTypedText by remember { mutableStateOf("Test typing here...") }

    fun testVibrate() {
        if (vibrationEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(30)
                }
            } catch (e: Exception) {}
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Theme Selector Section
        item {
            Text(
                text = "Keyboard Visual Themes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Choose your favorite aesthetic keyboard style.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(KeyboardTheme.values()) { theme ->
                    val isSelected = theme.id == currentTheme.id
                    ThemeOptionCard(
                        theme = theme,
                        isSelected = isSelected,
                        onSelect = {
                            currentTheme = theme
                            preferences.themeId = theme.id
                            testVibrate()
                            Toast.makeText(context, "Applied ${theme.displayName}", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // Feedback & Behavior Toggles
        item {
            Text(
                text = "Haptics & Keyboard Behavior",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingToggleRow(
                        title = "Haptic Vibration",
                        description = "Tactile vibration feedback on every keypress",
                        icon = Icons.Default.Vibration,
                        isChecked = vibrationEnabled,
                        onCheckedChange = {
                            vibrationEnabled = it
                            preferences.vibrationEnabled = it
                            if (it) testVibrate()
                        }
                    )

                    SettingToggleRow(
                        title = "Key Click Sounds",
                        description = "Play subtle audio click sound when typing",
                        icon = Icons.Default.VolumeUp,
                        isChecked = soundEnabled,
                        onCheckedChange = {
                            soundEnabled = it
                            preferences.soundEnabled = it
                        }
                    )

                    SettingToggleRow(
                        title = "Dedicated Number Row",
                        description = "Display 1234567890 row on the main keyboard",
                        icon = Icons.Default.Settings,
                        isChecked = numberRowEnabled,
                        onCheckedChange = {
                            numberRowEnabled = it
                            preferences.numberRowEnabled = it
                        }
                    )
                }
            }
        }

        // Live Preview Section
        item {
            Text(
                text = "Live Theme & Typing Preview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = previewTypedText,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    KeyboardLayoutView(
                        preferences = preferences,
                        onKeyTyped = { ch ->
                            if (previewTypedText == "Test typing here...") {
                                previewTypedText = ch
                            } else {
                                previewTypedText += ch
                            }
                            testVibrate()
                        },
                        onDelete = {
                            if (previewTypedText.isNotEmpty() && previewTypedText != "Test typing here...") {
                                previewTypedText = previewTypedText.dropLast(1)
                            }
                            testVibrate()
                        },
                        onSpace = {
                            previewTypedText += " "
                            testVibrate()
                        },
                        onEnter = {
                            previewTypedText += "\n"
                            testVibrate()
                        },
                        onSwitchIme = {},
                        onCloseKeyboard = {},
                        onFeedback = { testVibrate() },
                        actionLabel = "Done"
                    )
                }
            }
        }
    }
}

@Composable
fun ThemeOptionCard(
    theme: KeyboardTheme,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val themeBg = Color(theme.backgroundColor)
    val themeKeyBg = Color(theme.keyBackgroundColor)
    val themeKeyText = Color(theme.keyTextColor)
    val themeAccent = Color(theme.accentColor)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .clickable { onSelect() }
            .testTag("theme_card_${theme.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = themeBg),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, themeAccent) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = theme.displayName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeKeyText,
                    maxLines = 1
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(themeAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Visual mini keyboard mock representation
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(themeKeyBg)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(theme.keyAltBackgroundColor))
                    )
                    Box(
                        modifier = Modifier
                            .weight(2.5f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(themeKeyBg)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1.5f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(themeAccent)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
