package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Country
import com.example.data.model.Difficulty
import com.example.data.repository.AchievementList
import com.example.data.repository.GameAchievement
import com.example.ui.*
import com.example.ui.components.FlagCanvas
import com.example.ui.theme.AccentGold
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.OffWhite
import com.example.ui.theme.frostedGlass
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.ui.draw.drawBehind

@Composable
fun VexillAppContent(viewModel: GameViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val newlyUnlocked by viewModel.newlyUnlockedAchievements.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // Exact dark canvas color #050B18 from theme
            .drawBehind {
                // 1. Top-Left: blue-600/30 (width: ~60%, height: ~50% in HTML)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x3D2563EB), // blue-600 with 24% opacity
                            Color.Transparent
                        ),
                        center = Offset(-size.width * 0.1f, -size.height * 0.1f),
                        radius = size.width * 0.8f
                    ),
                    center = Offset(-size.width * 0.1f, -size.height * 0.1f),
                    radius = size.width * 0.8f
                )

                // 2. Bottom-Right: indigo-900/40 (width: ~70%, height: ~60% in HTML)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x52312E81), // indigo-900 with 32% opacity
                            Color.Transparent
                        ),
                        center = Offset(size.width * 1.1f, size.height * 1.1f),
                        radius = size.width * 1.0f
                    ),
                    center = Offset(size.width * 1.1f, size.height * 1.1f),
                    radius = size.width * 1.0f
                )

                // 3. Top-Right-ish: amber-500/20 (width: ~30%, height: ~30% in HTML)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x26F59E0B), // amber-500 with 15% opacity
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.9f, size.height * 0.25f),
                        radius = size.width * 0.6f
                    ),
                    center = Offset(size.width * 0.9f, size.height * 0.25f),
                    radius = size.width * 0.6f
                )
            }
    ) {
        // Master Screen Router
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(280)) togetherWith fadeOut(animationSpec = tween(280))
            },
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                GameScreen.MAIN_MENU -> MainMenuScreen(viewModel)
                GameScreen.MODE_SELECTION -> ModeSelectionScreen(viewModel)
                GameScreen.DIFFICULTY_SELECTION -> DifficultySelectionScreen(viewModel)
                GameScreen.CHALLENGE_SELECTION -> ChallengeSelectionScreen(viewModel)
                GameScreen.GAMEPLAY -> GameplayScreen(viewModel)
                GameScreen.MULTIPLAYER_GAMEPLAY -> MultiplayerGameplayScreen(viewModel)
                GameScreen.RESULTS -> ResultsScreen(viewModel)
                GameScreen.LEADERBOARD -> LeaderboardScreen(viewModel)
                GameScreen.ACHIEVEMENTS -> AchievementsScreen(viewModel)
                GameScreen.SETTINGS -> SettingsScreen(viewModel)
                GameScreen.GAME_OVER -> GameOverScreen(viewModel)
            }
        }

        // Achievement celebration alert
        if (newlyUnlocked.isNotEmpty()) {
            UnlockedCelebrationDialog(
                achievements = newlyUnlocked,
                onDismiss = { viewModel.dismissAchievementCelebration() }
            )
        }
    }
}

// ==================== SCREEN 1: MAIN MENU ====================
@Composable
fun MainMenuScreen(viewModel: GameViewModel) {
    val infiniteTransition = rememberInfiniteTransition(label = "flagWave")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveOffset"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Logo / Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(100.dp)
                    .offset(y = waveOffset.dp)
            ) {
                // Background Glow
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(AccentGold.copy(alpha = 0.25f), CircleShape)
                )
                // Globe / Flag Icon
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = "Vexill Logo Icon",
                    tint = AccentGold,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "VEXILL",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.4f),
                        offset = Offset(2f, 4f),
                        blurRadius = 8f
                    )
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Explore • Learn • Conquer",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                ),
                color = AccentGold.copy(alpha = 0.9f)
            )
        }

        // Action Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MenuButton(
                text = "▶  PLAY GAME",
                tag = "play_button",
                color = MaterialTheme.colorScheme.primary,
                isGlass = false,
                onClick = { viewModel.navigateTo(GameScreen.MODE_SELECTION) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    MenuButton(
                        text = "🏆 LEADERBOARD",
                        tag = "menu_leaderboard",
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        textColor = MaterialTheme.colorScheme.onSurface,
                        isGlass = true,
                        onClick = { viewModel.navigateTo(GameScreen.LEADERBOARD) }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    MenuButton(
                        text = "🎖 MEDALS",
                        tag = "menu_achievements",
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        textColor = MaterialTheme.colorScheme.onSurface,
                        isGlass = true,
                        onClick = { viewModel.navigateTo(GameScreen.ACHIEVEMENTS) }
                    )
                }
            }

            MenuButton(
                text = "⚙  SETTINGS & PROFILE",
                tag = "menu_settings",
                color = MaterialTheme.colorScheme.surfaceVariant,
                textColor = MaterialTheme.colorScheme.onSurface,
                isGlass = true,
                onClick = { viewModel.navigateTo(GameScreen.SETTINGS) }
            )
        }

        // Footer / Version
        Text(
            text = "Vexillology Learning App v1.2",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

// Generic Polish Menu Button
@Composable
fun MenuButton(
    text: String,
    tag: String,
    color: Color,
    textColor: Color = Color.White,
    isGlass: Boolean = false,
    onClick: () -> Unit
) {
    if (isGlass) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .frostedGlass(
                    shape = RoundedCornerShape(16.dp),
                    backgroundAlpha = 0.06f,
                    borderAlpha = 0.12f
                )
                .clickable { onClick() }
                .testTag(tag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    } else {
        val gradientBrush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF3B82F6), Color(0xFF6366F1))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(6.dp, RoundedCornerShape(16.dp))
                .background(gradientBrush, RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .clickable { onClick() }
                .testTag(tag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                ),
                color = Color.White
            )
        }
    }
}

// ==================== SCREEN 2: MODE SELECTION ====================
@Composable
fun ModeSelectionScreen(viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) },
                modifier = Modifier.testTag("back_to_menu")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Select Game Mode",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cards layout
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ModeCard(
                title = "Classic Mode",
                description = "Test your flag speed across a standard deck of 10 trivia flags. 15s timer per question.",
                icon = Icons.Default.Schedule,
                accentColor = MaterialTheme.colorScheme.primary,
                onClick = { viewModel.selectMode(GameMode.CLASSIC) }
            )

            ModeCard(
                title = "Time Attack Mode",
                description = "Answer as many flags as you can in 60s. Combos boost scores exponentially! 🔥",
                icon = Icons.Default.FlashOn,
                accentColor = AccentGold,
                onClick = { viewModel.selectMode(GameMode.TIME_ATTACK) }
            )

            ModeCard(
                title = "Endless Survival Mode",
                description = "Play without limits, but beware! Three incorrect strikes and your expedition ends.",
                icon = Icons.Default.Favorite,
                accentColor = CoralRed,
                onClick = { viewModel.selectMode(GameMode.ENDLESS) }
            )

            ModeCard(
                title = "Daily Challenge Mode",
                description = "Venture into regional decks! Study African, European, Asian or the world's Hardest Flags.",
                icon = Icons.Default.School,
                accentColor = EmeraldGreen,
                onClick = { viewModel.selectMode(GameMode.CHALLENGE) }
            )

            ModeCard(
                title = "Local Head-to-Head Duel",
                description = "Two-player split-screen challenge! Sit opposite a friend and tap correct options fastest.",
                icon = Icons.Default.Group,
                accentColor = Color(0xFF8B5CF6),
                onClick = { viewModel.startMultiplayerGame() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .frostedGlass(shape = RoundedCornerShape(20.dp), backgroundAlpha = 0.08f, borderAlpha = 0.14f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        }
    }
}

// ==================== SCREEN 3: DIFFICULTY SELECTION ====================
@Composable
fun DifficultySelectionScreen(viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(GameScreen.MODE_SELECTION) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Text(
                text = "Select Difficulty",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DifficultyCard(
                title = "EASY",
                description = "World-famous countries (Japan, USA, Brazil, Germany...) with instantly distinguishable designs.",
                color = EmeraldGreen,
                onClick = { viewModel.selectDifficulty(Difficulty.EASY) }
            )

            DifficultyCard(
                title = "MEDIUM",
                description = "Moderately famous nations (Croatia, Lithuania, Australia, South Africa...). Simple crests and emblems.",
                color = AccentGold,
                onClick = { viewModel.selectDifficulty(Difficulty.MEDIUM) }
            )

            DifficultyCard(
                title = "HARD",
                description = "Flags with highly confusing and near-identical layouts (Chad vs Romania, Mali vs Guinea, Indonesia vs Monaco).",
                color = Color(0xFFF97316),
                onClick = { viewModel.selectDifficulty(Difficulty.HARD) }
            )

            DifficultyCard(
                title = "EXPERT",
                description = "Rare flags, remote territories, and islands containing intricate drawings (Kiribati, Dominica, Comoros, Bhutan).",
                color = CoralRed,
                onClick = { viewModel.selectDifficulty(Difficulty.EXPERT) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultyCard(
    title: String,
    description: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .frostedGlass(shape = RoundedCornerShape(20.dp), backgroundAlpha = 0.08f, borderAlpha = 0.14f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    ),
                    color = color
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                lineHeight = 20.sp
            )
        }
    }
}

// ==================== SCREEN 4: CHALLENGE SELECTION ====================
@Composable
fun ChallengeSelectionScreen(viewModel: GameViewModel) {
    val challenges = listOf(
        Pair("African Flags", "🌍  African Flags Expedition"),
        Pair("European Flags", "🇪🇺  European Flags Expedition"),
        Pair("Asian Flags", "🌏  Asian Regional Deck"),
        Pair("Caribbean & Americas Flags", "🇺🇲  Americas & Caribbean Deck"),
        Pair("Hardest Flags", "💀  Expert Vexillological Gauntlet")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(GameScreen.MODE_SELECTION) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Text(
                text = "Select Theme Gauntlet",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(challenges.size) { index ->
                val (key, name) = challenges[index]
                Card(
                    onClick = { viewModel.selectChallengeTheme(key) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlass(shape = RoundedCornerShape(18.dp), backgroundAlpha = 0.08f, borderAlpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Launch",
                            tint = EmeraldGreen
                        )
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 5: GAMEPLAY SCREEN ====================
@Composable
fun GameplayScreen(viewModel: GameViewModel) {
    val quizState by viewModel.quizState.collectAsState()
    val gameMode by viewModel.selectedMode.collectAsState()
    val currentQuestion = quizState.currentQuestion

    val percentage = if (gameMode == GameMode.TIME_ATTACK) {
        quizState.timeLeft / 60f
    } else {
        quizState.timeLeft / 15f
    }

    val progressColor = when {
        percentage < 0.25f -> CoralRed
        percentage < 0.5f -> AccentGold
        else -> EmeraldGreen
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP STATUS BAR
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Exit Button (Frosted glass minimal button)
            Button(
                onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(38.dp)
                    .frostedGlass(shape = RoundedCornerShape(10.dp), backgroundAlpha = 0.05f, borderAlpha = 0.12f)
            ) {
                Text(
                    text = "Quit",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Stats info
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (gameMode == GameMode.ENDLESS) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(3) { index ->
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Heart",
                                tint = if (index < quizState.lives) CoralRed else Color.Gray.copy(alpha = 0.3f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Flag ${quizState.questionIndex + 1}/${quizState.maxQuestions}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = "Score: ${quizState.score}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = AccentGold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // STREAK MULTIPLIER BANNER
        AnimatedVisibility(
            visible = quizState.streak > 0,
            enter = scaleIn(animationSpec = spring()) + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val multiplierText = when {
                    quizState.streak >= 9 -> "10x MULTIPLIER LEGENDARY! 🔥🔥🔥"
                    quizState.streak >= 4 -> "5x MULTIPLIER ON FIRE! 🔥🔥"
                    quizState.streak >= 2 -> "3x MULTIPLIER! 🔥"
                    else -> "2x MULTIPLIER Combo"
                }

                Box(
                    modifier = Modifier
                        .background(AccentGold.copy(alpha = 0.10f), RoundedCornerShape(10.dp))
                        .border(1.dp, AccentGold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Streak: ${quizState.streak}  | $multiplierText",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = AccentGold
                    )
                }
            }
        }

        // MAIN FLAG DISPLAY (Framed in floating glass sheet)
        Box(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (currentQuestion != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .frostedGlass(shape = RoundedCornerShape(28.dp), backgroundAlpha = 0.08f, borderAlpha = 0.18f)
                        .padding(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FlagCanvas(
                            country = currentQuestion,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Which country's flag is this?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // FOUR MULTIPLE CHOICE OPTION CARDS (With glass response transitions)
        Column(
            modifier = Modifier
                .weight(1.5f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            quizState.options.forEachIndexed { idx, option ->
                val isSelected = quizState.selectedOptionIndex == idx
                val isCorrectAnswer = option.code == currentQuestion?.code
                val isLocked = quizState.selectedOptionIndex != null

                val optionCardModifier = when {
                    !isLocked -> Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .frostedGlass(shape = RoundedCornerShape(16.dp), backgroundAlpha = 0.05f, borderAlpha = 0.12f)
                    isCorrectAnswer -> Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(EmeraldGreen.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                        .border(2.dp, EmeraldGreen, RoundedCornerShape(16.dp))
                    isSelected && !isCorrectAnswer -> Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(CoralRed.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                        .border(2.dp, CoralRed, RoundedCornerShape(16.dp))
                    else -> Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
                }

                Card(
                    onClick = {
                        if (!isLocked) viewModel.selectAnswerOption(idx)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = optionCardModifier.testTag("option_${idx}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold
                            ),
                            color = if (isLocked && isCorrectAnswer) EmeraldGreen else MaterialTheme.colorScheme.onSurface
                        )

                        // Icon checkmarks on submission
                        if (isLocked) {
                            if (isCorrectAnswer) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = EmeraldGreen
                                )
                            } else if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Cancel,
                                    contentDescription = "Incorrect",
                                    tint = CoralRed
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // TIMER PROGRESS BAR (FROSTED FOOTER CARD)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frostedGlass(shape = RoundedCornerShape(24.dp), backgroundAlpha = 0.06f, borderAlpha = 0.12f)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Timer emoji badge inside glass circle
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(AccentGold.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, AccentGold.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "⏱", fontSize = 18.sp, color = AccentGold)
                }

                // Progress Info & Bar
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (gameMode == GameMode.TIME_ATTACK) "TIME REMAINING" else "STATION TIMER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "${quizState.timeLeft}s",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = progressColor
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { percentage },
                        color = progressColor,
                        trackColor = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }
    }

    // INTERACTIVE EDUCATION DIALOG
    if (quizState.showFactsAfterAnswer && currentQuestion != null) {
        EducationFactsDialog(
            country = currentQuestion,
            wasCorrect = quizState.isAnswerCorrect,
            onClose = { viewModel.proceedFromFacts() }
        )
    }
}

// ==================== EDUCATIONAL DIALOG ====================
@Composable
fun EducationFactsDialog(
    country: Country,
    wasCorrect: Boolean,
    onClose: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .frostedGlass(shape = RoundedCornerShape(24.dp), backgroundAlpha = 0.12f, borderAlpha = 0.20f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header feedback icon
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            if (wasCorrect) EmeraldGreen.copy(alpha = 0.15f) else CoralRed.copy(alpha = 0.15f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (wasCorrect) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (wasCorrect) EmeraldGreen else CoralRed,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (wasCorrect) "Guessed Correctly! 🎉" else "Almost Had It!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (wasCorrect) EmeraldGreen else CoralRed
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Flag mini preview
                FlagCanvas(
                    country = country,
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .padding(bottom = 12.dp)
                )

                Text(
                    text = country.name,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stats table Grid (Glass Panel representation)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.White.copy(alpha = 0.04f),
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FactRow("Capital City", country.capital, "🏛")
                    FactRow("Population", country.population, "👥")
                    FactRow("Continent", country.continent, "🌍")
                    FactRow("Currency", country.currency, "💵")
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Fun Fact Paragraph
                Text(
                    text = "Did You Know?",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = AccentGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = country.trivia,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Gradient button for confirmation
                val gradientBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF3B82F6), Color(0xFF6366F1))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .background(gradientBrush, RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .clickable { onClose() }
                        .testTag("continue_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CONTINUE",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun FactRow(label: String, valStr: String, emoji: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "$emoji  ", fontSize = 14.sp)
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        Text(
            text = valStr,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ==================== SCREEN 6: RESULTS SCREEN ====================
@Composable
fun ResultsScreen(viewModel: GameViewModel) {
    val quizState by viewModel.quizState.collectAsState()
    val gameMode by viewModel.selectedMode.collectAsState()

    val titleMessage = when {
        quizState.score >= 200 -> "Spectacular Vexillologist! 🏆"
        quizState.score >= 80 -> "Well Played, Explorer! 🌍"
        else -> "Keep Practicing! 🚶"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(40.dp))

            // Trophy Star animation
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Trophy",
                tint = AccentGold,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Session Finished",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            Text(
                text = titleMessage,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Points BoxCard (Frosted Glass summary panel)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .frostedGlass(shape = RoundedCornerShape(20.dp), backgroundAlpha = 0.08f, borderAlpha = 0.16f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FINAL SCORE",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${quizState.score}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = AccentGold
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Highest Streak", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text("${quizState.highestStreak} 🔥", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AccentGold))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Deck Mode", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(gameMode.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Home Menu frosted glass action
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .frostedGlass(
                        shape = RoundedCornerShape(14.dp),
                        backgroundAlpha = 0.05f,
                        borderAlpha = 0.12f
                    )
                    .clickable { viewModel.navigateTo(GameScreen.MAIN_MENU) }
                    .testTag("result_home_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "HOME MENU",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Play Again vibrant action
            val gradientBrush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF3B82F6), Color(0xFF6366F1))
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .shadow(4.dp, RoundedCornerShape(14.dp))
                    .background(gradientBrush, RoundedCornerShape(14.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                    .clickable { viewModel.startNewGame() }
                    .testTag("play_again_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PLAY AGAIN",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                )
            }
        }
    }
}

// ==================== SCREEN 7: LEADERBOARD SCREEN ====================
@Composable
fun LeaderboardScreen(viewModel: GameViewModel) {
    val entries by viewModel.leaderboardEntries.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "High Scores",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            IconButton(onClick = { viewModel.clearLeaderboardData() }) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear", tint = CoralRed)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Leaderboard Lists
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Leaderboard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No records logged yet!\nPlay a round to claim the throne.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(entries) { index, entry ->
                    val rankText = when (index) {
                        0 -> "🥇"
                        1 -> "🥈"
                        2 -> "🥉"
                        else -> "${index + 1}."
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .frostedGlass(shape = RoundedCornerShape(12.dp), backgroundAlpha = 0.05f, borderAlpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = rankText,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.width(36.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = entry.playerName,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Mode: ${entry.mode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            Text(
                                text = "${entry.score} pts",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentGold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 8: ACHIEVEMENTS SCREEN ====================
@Composable
fun AchievementsScreen(viewModel: GameViewModel) {
    val unlockedIds by viewModel.unlockedAchievementIds.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Text(
                text = "Medals & Badges",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid/List of achievements
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(AchievementList.list) { _, ach ->
                val isUnlocked = unlockedIds.contains(ach.id)

                val containerColor = if (isUnlocked) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlass(
                            shape = RoundedCornerShape(16.dp),
                            backgroundAlpha = if (isUnlocked) 0.08f else 0.03f,
                            borderAlpha = if (isUnlocked) 0.16f else 0.06f
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Badge Icon
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(
                                    if (isUnlocked) AccentGold.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.12f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isUnlocked) ach.icon else "🔒",
                                fontSize = 24.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ach.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = ach.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Req: ${ach.requirementText}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = AccentGold.copy(alpha = 0.8f)
                                )
                            )
                        }

                        if (isUnlocked) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Unlocked",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCREEN 9: SETTINGS SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: GameViewModel) {
    val stats by viewModel.userStats.collectAsState()
    val nameInput by viewModel.playerName.collectAsState()
    var tempName by remember { mutableStateOf(nameInput) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = "Player Dashboard",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Player Profile Name Input
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .frostedGlass(shape = RoundedCornerShape(16.dp), backgroundAlpha = 0.08f, borderAlpha = 0.14f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PLAYER NAME",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = {
                            tempName = it
                            viewModel.setPlayerName(it)
                        },
                        singleLine = true,
                        placeholder = { Text("Explorer") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(12.dp))
                            .testTag("name_text_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // General Player stats report
            Text(
                text = "My Progress Overview",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .frostedGlass(shape = RoundedCornerShape(16.dp), backgroundAlpha = 0.08f, borderAlpha = 0.14f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatReportingRow("Rounds Completed", "${stats.gamesPlayed}")
                    StatReportingRow("Total Points Earned", "${stats.totalPoints} pts")
                    StatReportingRow("Highest Level Correct Streak", "${stats.highestStreak} 🔥")
                    val successRate = if (stats.totalCorrect + stats.totalIncorrect > 0) {
                        (stats.totalCorrect * 100) / (stats.totalCorrect + stats.totalIncorrect)
                    } else 0
                    StatReportingRow("Accuracy Rating", "$successRate%")
                }
            }
        }

        // Action controls
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { viewModel.resetAppGlobalData() },
                colors = ButtonDefaults.buttonColors(containerColor = CoralRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_data_btn")
            ) {
                Text("RESET GLOBAL EXPEDITION DATA", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun StatReportingRow(label: String, valStr: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = valStr,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
        )
    }
}

// ==================== SCREEN 10: MULTIPLAYER SCREEN ====================
@Composable
fun MultiplayerGameplayScreen(viewModel: GameViewModel) {
    val multiState by viewModel.multiplayerState.collectAsState()

    if (multiState.isGameOver) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = AccentGold,
                    modifier = Modifier.size(96.dp)
                )

                Text(
                    text = "Dueling Finished!",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
                )

                Text(
                    text = "${multiState.winnerName} WINS THE DUEL!",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = AccentGold
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(0.8f),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Player 1", style = MaterialTheme.typography.bodyMedium)
                        Text("${multiState.player1Score} pts", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Player 2", style = MaterialTheme.typography.bodyMedium)
                        Text("${multiState.player2Score} pts", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.navigateTo(GameScreen.MODE_SELECTION) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("BACK TO MENU", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    } else {
        // Active split screen match!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // === TOP HALF: PLAYER 1 (Rotated 180 degrees!) ===
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .rotate(180f)
                    .background(
                        when (multiState.animateFlash) {
                            "P1_CORRECT" -> EmeraldGreen.copy(alpha = 0.25f)
                            "P1_WRONG" -> CoralRed.copy(alpha = 0.25f)
                            else -> Color.Transparent
                        }
                    )
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f))
                    .padding(16.dp)
            ) {
                MultiplayerPlayerSector(
                    score = multiState.player1Score,
                    streak = multiState.player1Streak,
                    blocked = multiState.player1Blocked,
                    options = multiState.options,
                    onClickOption = { optionIdx -> viewModel.submitMultiplayerAnswer(1, optionIdx) },
                    playerNum = 1
                )
            }

            // === CENTER BAR: CURRENT TARGET FLAG ===
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .frostedGlass(shape = RoundedCornerShape(0.dp), backgroundAlpha = 0.08f, borderAlpha = 0.15f)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (multiState.currentQuestion != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick surrender/Quit in middle
                        IconButton(onClick = { viewModel.navigateTo(GameScreen.MODE_SELECTION) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Surrender", tint = CoralRed)
                        }

                        FlagCanvas(
                            country = multiState.currentQuestion!!,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 8.dp)
                        )

                        Text(
                            text = "First to\n100 pts",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(60.dp)
                        )
                    }
                }
            }

            // === BOTTOM HALF: PLAYER 2 (Facing normal!) ===
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        when (multiState.animateFlash) {
                            "P2_CORRECT" -> EmeraldGreen.copy(alpha = 0.25f)
                            "P2_WRONG" -> CoralRed.copy(alpha = 0.25f)
                            else -> Color.Transparent
                        }
                    )
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f))
                    .padding(16.dp)
            ) {
                MultiplayerPlayerSector(
                    score = multiState.player2Score,
                    streak = multiState.player2Streak,
                    blocked = multiState.player2Blocked,
                    options = multiState.options,
                    onClickOption = { optionIdx -> viewModel.submitMultiplayerAnswer(2, optionIdx) },
                    playerNum = 2
                )
            }
        }
    }
}

@Composable
fun MultiplayerPlayerSector(
    score: Int,
    streak: Int,
    blocked: Boolean,
    options: List<Country>,
    onClickOption: (Int) -> Unit,
    playerNum: Int
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Player Sector Score Panel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PLAYER $playerNum",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (streak > 0) {
                    Text(text = "🔥 x$streak ", style = MaterialTheme.typography.bodySmall, color = AccentGold)
                }
                Text(
                    text = "$score pts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AccentGold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // State indicator: Blocked
        if (blocked) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⌛ WRONG RESPONSE\nBlocked for this Flag",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CoralRed
                    ),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Options buttons
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEachIndexed { idx, country ->
                    Button(
                        onClick = { onClickOption(idx) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .frostedGlass(shape = RoundedCornerShape(12.dp), backgroundAlpha = 0.05f, borderAlpha = 0.12f)
                    ) {
                        Text(
                            text = country.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ==================== UNLOCKED CELEBRATION DIALOG ====================
@Composable
fun UnlockedCelebrationDialog(
    achievements: List<GameAchievement>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .frostedGlass(shape = RoundedCornerShape(24.dp), backgroundAlpha = 0.12f, borderAlpha = 0.20f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = AccentGold,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "EXPEDITION MEDAL EARNED! 🎖",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    color = AccentGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                achievements.forEach { ach ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White.copy(alpha = 0.04f),
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = ach.icon, fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = ach.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                    text = ach.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Gradient confirmation button
                val gradientBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF3B82F6), Color(0xFF6366F1))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .background(gradientBrush, RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "EXCELLENT!",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}

// ==================== SCREEN 11: GAME OVER SCREEN ====================
@Composable
fun GameOverScreen(viewModel: GameViewModel) {
    val quizState by viewModel.quizState.collectAsState()
    val currentQuestion = quizState.currentQuestion

    // Shake Animation State
    val shakeOffset = remember { Animatable(0f) }

    // Flag Drop Animation State
    val flagOffset = remember { Animatable(-1000f) }
    val flagScale = remember { Animatable(0.4f) }
    val flagRotation = remember { Animatable(-25f) }

    // Fire Ignition Control State
    val fireAlpha = remember { Animatable(0f) }

    // GAME OVER Text Fade-In State
    val gameOverAlpha = remember { Animatable(0f) }

    // Score Animation State
    val scoreAlpha = remember { Animatable(0f) }
    val scoreValue = remember { Animatable(0f) }

    // Buttons Slide Up State
    val buttonsOffset = remember { Animatable(400f) }
    val buttonsAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 1. Stop background music immediately
        viewModel.stopBackgroundMusic()
        // Play deep game over buzz/sound
        viewModel.playSound(isCorrect = false)

        // 2. Perform briefly screen shake
        val shakeSequence = listOf(-28f, 28f, -22f, 22f, -16f, 16f, -10f, 10f, -5f, 5f, 0f)
        for (offset in shakeSequence) {
            shakeOffset.animateTo(offset, tween(35, easing = LinearEasing))
        }
    }

    LaunchedEffect(Unit) {
        // 3. Drop Flag onto the screen (bounce spring)
        delay(250)
        launch {
            flagOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        launch {
            flagScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        launch {
            flagRotation.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }

        // 4. Ignite fire at corner of the flag display
        delay(400)
        fireAlpha.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        // 5. "GAME OVER" Text fades in
        delay(950)
        gameOverAlpha.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        // 6. Score appears (fades in and counts up)
        delay(1600)
        launch {
            scoreAlpha.animateTo(1f, tween(600))
        }
        launch {
            scoreValue.animateTo(
                targetValue = quizState.score.toFloat(),
                animationSpec = tween(1500, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(Unit) {
        // 7. Buttons slide up from the bottom
        delay(2600)
        launch {
            buttonsOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow))
        }
        launch {
            buttonsAlpha.animateTo(1f, tween(800))
        }
    }

    // Apply the shake offset horizontally to the entire screen layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset(x = shakeOffset.value.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Screen Title Section (Space buffer)
            Spacer(modifier = Modifier.height(16.dp))

            // FLAG CONTAINER (FLAG DROPS DOWN)
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationY = flagOffset.value
                        scaleX = flagScale.value
                        scaleY = flagScale.value
                        rotationZ = flagRotation.value
                    },
                contentAlignment = Alignment.Center
            ) {
                if (currentQuestion != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .aspectRatio(1.5f)
                            .frostedGlass(shape = RoundedCornerShape(24.dp), backgroundAlpha = 0.12f, borderAlpha = 0.22f)
                            .padding(16.dp)
                    ) {
                        // Flag picture
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            FlagCanvas(
                                country = currentQuestion,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Fire ignites at bottom-left corner
                        if (fireAlpha.value > 0f) {
                            AnimatedFireCorner(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = (-12).dp, y = 24.dp)
                                    .graphicsLayer { alpha = fireAlpha.value }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // "GAME OVER" TEXT & SCORE PANEL
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1.1f)
            ) {
                // Majestic bold GAME OVER header with custom shadow
                Text(
                    text = "GAME OVER",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp,
                        shadow = Shadow(
                            color = CoralRed.copy(alpha = 0.5f),
                            offset = Offset(2f, 4f),
                            blurRadius = 8f
                        )
                    ),
                    color = CoralRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { alpha = gameOverAlpha.value }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Score Display
                Column(
                    modifier = Modifier.graphicsLayer { alpha = scoreAlpha.value },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "LAST STAND SCORE",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${scoreValue.value.toInt()}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = AccentGold,
                            shadow = Shadow(
                                color = AccentGold.copy(alpha = 0.3f),
                                offset = Offset(0f, 2f),
                                blurRadius = 6f
                            )
                        )
                    )
                    Text(
                        text = "in Endless Mode",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SLIDING BUTTONS CONTAINER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationY = buttonsOffset.value
                        alpha = buttonsAlpha.value
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Home Menu Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .frostedGlass(
                                shape = RoundedCornerShape(16.dp),
                                backgroundAlpha = 0.05f,
                                borderAlpha = 0.12f
                            )
                            .clickable { viewModel.navigateTo(GameScreen.MAIN_MENU) }
                            .testTag("gameover_home_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "HOME MENU",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Play Again Button (Horizontal gradient)
                    val gradientBrush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFEF4444), Color(0xFFF97316))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .height(54.dp)
                            .shadow(6.dp, RoundedCornerShape(16.dp))
                            .background(gradientBrush, RoundedCornerShape(16.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .clickable { viewModel.startNewGame() }
                            .testTag("gameover_replay_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CHALLENGE AGAIN",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedFireCorner(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "Flames")
    
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlameScale1"
    )
    val scale2 by infiniteTransition.animateFloat(
        initialValue = 1.2f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlameScale2"
    )
    val scale3 by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlameScale3"
    )

    Box(
        modifier = modifier
            .size(100.dp)
            .drawBehind {
                val width = size.width
                val height = size.height

                // Flame 1: Red outer
                val redPath = Path().apply {
                    moveTo(width * 0.9f, height)
                    quadraticBezierTo(
                        width * 0.5f, height * (1f - 0.7f * scale1),
                        width * 0.2f * scale1, height * (1f - 0.9f * scale1)
                    )
                    quadraticBezierTo(
                        width * 0.1f, height * 0.8f,
                        width, height
                    )
                }
                drawPath(redPath, Brush.radialGradient(
                    colors = listOf(Color(0xFFEF4444).copy(alpha = 0.8f), Color.Transparent),
                    center = Offset(width * 0.3f, height * 0.5f),
                    radius = width * 0.7f
                ))

                // Flame 2: Orange middle
                val orangePath = Path().apply {
                    moveTo(width * 0.85f, height)
                    quadraticBezierTo(
                        width * 0.6f, height * (1f - 0.6f * scale2),
                        width * 0.3f * scale2, height * (1f - 0.8f * scale2)
                    )
                    quadraticBezierTo(
                        width * 0.2f, height * 0.7f,
                        width, height
                    )
                }
                drawPath(orangePath, Brush.radialGradient(
                    colors = listOf(Color(0xFFF97316).copy(alpha = 0.9f), Color.Transparent),
                    center = Offset(width * 0.4f, height * 0.6f),
                    radius = width * 0.5f
                ))

                // Flame 3: Yellow core
                val yellowPath = Path().apply {
                    moveTo(width * 0.8f, height)
                    quadraticBezierTo(
                        width * 0.7f, height * (1f - 0.4f * scale3),
                        width * 0.4f * scale3, height * (1f - 0.6f * scale3)
                    )
                    quadraticBezierTo(
                        width * 0.3f, height * 0.6f,
                        width, height
                    )
                }
                drawPath(yellowPath, Brush.radialGradient(
                    colors = listOf(Color(0xFFFBBF24), Color.Transparent),
                    center = Offset(width * 0.5f, height * 0.7f),
                    radius = width * 0.3f
                ))
            }
    )
}
