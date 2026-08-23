package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDatabase
import com.example.data.KeyboardPreferences
import com.example.ui.screens.DiyThemeStudioScreen
import com.example.ui.screens.EmojiArtScreen
import com.example.ui.screens.FontStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KaomojiVaultScreen
import com.example.ui.screens.NicknamesScreen
import com.example.ui.screens.SnippetsScreen
import com.example.ui.screens.TextRepeaterScreen
import com.example.ui.screens.ThemeSettingsScreen
import com.example.ui.screens.TranslatorStudioScreen
import com.example.ui.theme.MyApplicationTheme

enum class NavDestination(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    TRANSLATOR("Translate", Icons.Filled.Translate, Icons.Outlined.Translate),
    DIY_THEME("DIY Maker", Icons.Filled.Brush, Icons.Outlined.Brush),
    FONT_STUDIO("Fonts", Icons.Filled.TextFields, Icons.Outlined.TextFields),
    EMOJI_ART("Emoji Art", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    KAOMOJI("Kaomoji", Icons.Filled.Face, Icons.Outlined.Face),
    NICKNAMES("Nicknames", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    TEXT_REPEATER("Repeater", Icons.Filled.Repeat, Icons.Outlined.Repeat),
    SNIPPETS("Snippets", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    THEMES("Themes", Icons.Filled.Palette, Icons.Outlined.Palette)
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferences = KeyboardPreferences(this)
        val database = AppDatabase.getDatabase(this)
        val snippetDao = database.snippetDao()

        setContent {
            MyApplicationTheme {
                var currentDestination by remember { mutableStateOf(NavDestination.HOME) }

                // Main navigation bar items
                val bottomNavItems = listOf(
                    NavDestination.HOME,
                    NavDestination.TRANSLATOR,
                    NavDestination.DIY_THEME,
                    NavDestination.FONT_STUDIO,
                    NavDestination.EMOJI_ART
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = when (currentDestination) {
                                        NavDestination.HOME -> "Adi Roy Yani Art Keyboard"
                                        NavDestination.TRANSLATOR -> "Live Multilingual Translator"
                                        NavDestination.DIY_THEME -> "DIY Theme & Sound Studio"
                                        NavDestination.FONT_STUDIO -> "35+ Unicode Font Studio"
                                        NavDestination.EMOJI_ART -> "Emoji Art & Aesthetic Combos"
                                        NavDestination.KAOMOJI -> "200+ Japanese Kaomojis"
                                        NavDestination.NICKNAMES -> "VIP Gamer Nicknames & Bios"
                                        NavDestination.TEXT_REPEATER -> "Text Repeater & Glitch Bomb"
                                        NavDestination.SNIPPETS -> "My Keyboard Snippets (Room DB)"
                                        NavDestination.THEMES -> "Preset Keyboard Themes"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                titleContentColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            windowInsets = WindowInsets.navigationBars,
                            modifier = Modifier.testTag("bottom_nav_bar")
                        ) {
                            bottomNavItems.forEach { destination ->
                                val isSelected = currentDestination == destination
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { currentDestination = destination },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                                            contentDescription = destination.title,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = destination.title,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AnimatedContent(
                            targetState = currentDestination,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "ScreenTransition"
                        ) { destination ->
                            when (destination) {
                                NavDestination.HOME -> HomeScreen(
                                    preferences = preferences,
                                    onNavigateToFontStudio = { currentDestination = NavDestination.FONT_STUDIO },
                                    onNavigateToKaomoji = { currentDestination = NavDestination.KAOMOJI },
                                    onNavigateToSnippets = { currentDestination = NavDestination.SNIPPETS },
                                    onNavigateToThemes = { currentDestination = NavDestination.THEMES },
                                    onNavigateToDiyTheme = { currentDestination = NavDestination.DIY_THEME },
                                    onNavigateToEmojiArt = { currentDestination = NavDestination.EMOJI_ART },
                                    onNavigateToNicknames = { currentDestination = NavDestination.NICKNAMES },
                                    onNavigateToTextRepeater = { currentDestination = NavDestination.TEXT_REPEATER },
                                    onNavigateToTranslator = { currentDestination = NavDestination.TRANSLATOR }
                                )
                                NavDestination.TRANSLATOR -> TranslatorStudioScreen(
                                    snippetDao = snippetDao,
                                    onBack = { currentDestination = NavDestination.HOME }
                                )
                                NavDestination.DIY_THEME -> DiyThemeStudioScreen(
                                    preferences = preferences,
                                    onBack = { currentDestination = NavDestination.HOME }
                                )
                                NavDestination.FONT_STUDIO -> FontStudioScreen()
                                NavDestination.EMOJI_ART -> EmojiArtScreen(
                                    snippetDao = snippetDao,
                                    onBack = { currentDestination = NavDestination.HOME }
                                )
                                NavDestination.KAOMOJI -> KaomojiVaultScreen()
                                NavDestination.NICKNAMES -> NicknamesScreen(
                                    snippetDao = snippetDao,
                                    onBack = { currentDestination = NavDestination.HOME }
                                )
                                NavDestination.TEXT_REPEATER -> TextRepeaterScreen(
                                    snippetDao = snippetDao,
                                    onBack = { currentDestination = NavDestination.HOME }
                                )
                                NavDestination.SNIPPETS -> SnippetsScreen()
                                NavDestination.THEMES -> ThemeSettingsScreen(preferences = preferences)
                            }
                        }
                    }
                }
            }
        }
    }
}
