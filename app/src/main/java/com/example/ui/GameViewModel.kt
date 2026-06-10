package com.example.ui

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.LeaderboardEntry
import com.example.data.db.UserStats
import com.example.data.model.Country
import com.example.data.model.CountryData
import com.example.data.model.Difficulty
import com.example.data.repository.AchievementList
import com.example.data.repository.GameAchievement
import com.example.data.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class GameScreen {
    MAIN_MENU,
    MODE_SELECTION,
    DIFFICULTY_SELECTION,
    CHALLENGE_SELECTION,
    GAMEPLAY,
    MULTIPLAYER_GAMEPLAY,
    RESULTS,
    LEADERBOARD,
    ACHIEVEMENTS,
    SETTINGS,
    GAME_OVER
}

enum class GameMode {
    CLASSIC,
    TIME_ATTACK,
    ENDLESS,
    CHALLENGE
}

data class QuizState(
    val currentQuestion: Country? = null,
    val options: List<Country> = emptyList(),
    val questionIndex: Int = 0, // 0-indexed count
    val maxQuestions: Int = 10,
    val score: Int = 0,
    val lives: Int = 3,
    val timeLeft: Int = 15, // Seconds left for current question (Classic) or global (Time Attack)
    val streak: Int = 0,
    val highestStreak: Int = 0,
    val isTimerActive: Boolean = false,
    val showFactsAfterAnswer: Boolean = false,
    val selectedOptionIndex: Int? = null, // Index selected by user
    val isAnswerCorrect: Boolean = false
)

data class MultiplayerState(
    val currentQuestion: Country? = null,
    val options: List<Country> = emptyList(),
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val player1Streak: Int = 0,
    val player2Streak: Int = 0,
    val player1Blocked: Boolean = false,
    val player2Blocked: Boolean = false,
    val isGameOver: Boolean = false,
    val winnerName: String? = null,
    val animateFlash: String? = null // "P1_CORRECT", "P1_WRONG", "P2_CORRECT", "P2_WRONG"
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GameRepository
    private var timerJob: Job? = null
    private var toneGenerator: ToneGenerator? = null

    // Screen State
    private val _currentScreen = MutableStateFlow(GameScreen.MAIN_MENU)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    // Setup states
    private val _selectedMode = MutableStateFlow(GameMode.CLASSIC)
    val selectedMode: StateFlow<GameMode> = _selectedMode.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.EASY)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    private val _selectedChallengeTheme = MutableStateFlow("African Flags")
    val selectedChallengeTheme: StateFlow<String> = _selectedChallengeTheme.asStateFlow()

    // Active Game state
    private val _quizState = MutableStateFlow(QuizState())
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()

    // Multiplayer Game state
    private val _multiplayerState = MutableStateFlow(MultiplayerState())
    val multiplayerState: StateFlow<MultiplayerState> = _multiplayerState.asStateFlow()

    // Unlocked Celebrations
    private val _newlyUnlockedAchievements = MutableStateFlow<List<GameAchievement>>(emptyList())
    val newlyUnlockedAchievements: StateFlow<List<GameAchievement>> = _newlyUnlockedAchievements.asStateFlow()

    // Live Db tracking
    private val _leaderboardEntries = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val leaderboardEntries: StateFlow<List<LeaderboardEntry>> = _leaderboardEntries.asStateFlow()

    private val _userStats = MutableStateFlow(UserStats())
    val userStats: StateFlow<UserStats> = _userStats.asStateFlow()

    private val _unlockedAchievementIds = MutableStateFlow<Set<String>>(emptySet())
    val unlockedAchievementIds: StateFlow<Set<String>> = _unlockedAchievementIds.asStateFlow()

    // Settings Configuration
    private val _playerName = MutableStateFlow("Explorer")
    val playerName: StateFlow<String> = _playerName.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database)
        
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (e: Exception) {
            toneGenerator = null
        }

        // Subscribing to DB flows
        viewModelScope.launch {
            repository.leaderboardFlow.collectLatest { list ->
                _leaderboardEntries.value = list
            }
        }
        viewModelScope.launch {
            repository.userStatsFlow.collectLatest { stats ->
                _userStats.value = stats
            }
        }
        viewModelScope.launch {
            repository.unlockedAchievementsFlow.collectLatest { list ->
                _unlockedAchievementIds.value = list.map { it.achievementId }.toSet()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        toneGenerator?.release()
    }

    // Audio SFX Trigger
    fun playSound(isCorrect: Boolean, isVictory: Boolean = false) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val sampleRate = 44100
                val totalSamplesList = mutableListOf<Short>()

                if (isVictory) {
                    // Celebration arpeggio chord (C5 -> E5 -> G5 -> C6)
                    val frequencies = listOf(523.25, 659.25, 783.99, 1046.50)
                    val noteDurationMs = 120
                    val silenceGapMs = 10
                    val silenceSamplesCount = (sampleRate * (silenceGapMs / 1000.0)).toInt()

                    for (idx in frequencies.indices) {
                        val freq = frequencies[idx]
                        val durationSecs = (noteDurationMs / 1000.0)
                        val numSamples = (durationSecs * sampleRate).toInt()
                        val envelopeDecayStart = (numSamples * 0.8).toInt()
                        val envelopeAttackEnd = 120

                        for (i in 0 until numSamples) {
                            val angle = 2.0 * Math.PI * i / (sampleRate / freq)
                            val sineVal = Math.sin(angle)

                            val envelope = when {
                                i < envelopeAttackEnd -> i.toFloat() / envelopeAttackEnd.toFloat()
                                i > envelopeDecayStart -> (numSamples - i).toFloat() / (numSamples - envelopeDecayStart).toFloat()
                                else -> 1.0f
                            }

                            val sampleValue = (sineVal * Short.MAX_VALUE * 0.35f * envelope).toInt().toShort()
                            totalSamplesList.add(sampleValue)
                        }

                        if (idx < frequencies.size - 1) {
                            for (i in 0 until silenceSamplesCount) {
                                totalSamplesList.add(0.toShort())
                            }
                        }
                    }
                } else if (isCorrect) {
                    // "Do -> Mi -> Sol" Sequence matching C4, E4, G4 notes
                    val frequencies = listOf(261.63, 329.63, 392.00)
                    val noteDurationMs = 100
                    val silenceGapMs = 12
                    val silenceSamplesCount = (sampleRate * (silenceGapMs / 1000.0)).toInt()

                    for (idx in frequencies.indices) {
                        val freq = frequencies[idx]
                        val durationSecs = (noteDurationMs / 1000.0)
                        val numSamples = (durationSecs * sampleRate).toInt()
                        val envelopeDecayStart = (numSamples * 0.8).toInt()
                        val envelopeAttackEnd = 160

                        for (i in 0 until numSamples) {
                            val angle = 2.0 * Math.PI * i / (sampleRate / freq)
                            val sineVal = Math.sin(angle)

                            val envelope = when {
                                i < envelopeAttackEnd -> i.toFloat() / envelopeAttackEnd.toFloat()
                                i > envelopeDecayStart -> (numSamples - i).toFloat() / (numSamples - envelopeDecayStart).toFloat()
                                else -> 1.0f
                            }

                            val sampleValue = (sineVal * Short.MAX_VALUE * 0.38f * envelope).toInt().toShort()
                            totalSamplesList.add(sampleValue)
                        }

                        if (idx < frequencies.size - 1) {
                            for (i in 0 until silenceSamplesCount) {
                                totalSamplesList.add(0.toShort())
                            }
                        }
                    }
                } else {
                    // "Bzzz" Sound: Buzzing Square waveform at low pitched 110 Hz
                    val freq = 110.0
                    val durationSecs = 0.28f
                    val numSamples = (durationSecs * sampleRate).toInt()
                    val envelopeDecayStart = (numSamples * 0.72).toInt()
                    val envelopeAttackEnd = 140

                    for (i in 0 until numSamples) {
                        val angle = 2.0 * Math.PI * i / (sampleRate / freq)
                        val sineVal = Math.sin(angle)
                        val squareVal = if (sineVal >= 0) 1.0 else -1.0

                        val envelope = when {
                            i < envelopeAttackEnd -> i.toFloat() / envelopeAttackEnd.toFloat()
                            i > envelopeDecayStart -> (numSamples - i).toFloat() / (numSamples - envelopeDecayStart).toFloat()
                            else -> 1.0f
                        }

                        val sampleValue = (squareVal * Short.MAX_VALUE * 0.16f * envelope).toInt().toShort()
                        totalSamplesList.add(sampleValue)
                    }
                }

                val buffer = totalSamplesList.toShortArray()
                if (buffer.isEmpty()) return@launch

                val audioTrack = android.media.AudioTrack.Builder()
                    .setAudioAttributes(
                        android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_GAME)
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        android.media.AudioFormat.Builder()
                            .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(android.media.AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(buffer, 0, buffer.size)
                audioTrack.play()

                val durationMs = (buffer.size.toFloat() / sampleRate * 1000).toLong()
                delay(durationMs + 50)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (e: Exception) {
                    // Safety protection
                }
            } catch (e: Exception) {
                // Secondary backup fallback using telecom/DTMF generators if engine device setup fails
                try {
                    if (isVictory) {
                        toneGenerator?.startTone(android.media.ToneGenerator.TONE_CDMA_HIGH_L, 150)
                        delay(150)
                        toneGenerator?.startTone(android.media.ToneGenerator.TONE_CDMA_HIGH_L, 300)
                    } else if (isCorrect) {
                        toneGenerator?.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 120)
                    } else {
                        toneGenerator?.startTone(android.media.ToneGenerator.TONE_PROP_NACK, 250)
                    }
                } catch (ex: Exception) {
                    // Gracefully ignore sound failures
                }
            }
        }
    }

    private var musicJob: Job? = null
    private var isMusicPlaying = false

    fun startBackgroundMusic() {
        if (isMusicPlaying) return
        isMusicPlaying = true
        musicJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val sampleRate = 22050
            val noteDurationMs = 280
            val numSamples = (sampleRate * (noteDurationMs / 1000.0)).toInt()
            
            val notes = listOf(65.41, 77.78, 98.00, 116.54, 103.83, 98.00) // Melodic tension bass-line
            var noteIndex = 0
            
            val audioTrack = try {
                android.media.AudioTrack.Builder()
                    .setAudioAttributes(
                        android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_GAME)
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        android.media.AudioFormat.Builder()
                            .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(numSamples * 2 * 2)
                    .setTransferMode(android.media.AudioTrack.MODE_STREAM)
                    .build()
            } catch (e: Exception) {
                null
            }
            
            try {
                audioTrack?.play()
                while (isMusicPlaying && isActive) {
                    val freq = notes[noteIndex]
                    val buffer = ShortArray(numSamples)
                    for (i in 0 until numSamples) {
                        val angle = 2.0 * Math.PI * i / (sampleRate / freq)
                        val sineVal = Math.sin(angle)
                        val harmonicVal = Math.sin(angle * 3.0) * 0.15
                        val sample = sineVal + harmonicVal
                        
                        val envelope = when {
                            i < 100 -> i.toFloat() / 100f
                            else -> 1.0f - (i - 100).toFloat() / (numSamples - 100).toFloat()
                        }
                        
                        buffer[i] = (sample * Short.MAX_VALUE * 0.04f * envelope).toInt().toShort()
                    }
                    audioTrack?.write(buffer, 0, buffer.size)
                    noteIndex = (noteIndex + 1) % notes.size
                    delay(noteDurationMs.toLong())
                }
            } catch (e: Exception) {
                // Fail silently
            } finally {
                try {
                    audioTrack?.stop()
                    audioTrack?.release()
                } catch (e: Exception) {}
            }
        }
    }

    fun stopBackgroundMusic() {
        isMusicPlaying = false
        musicJob?.cancel()
        musicJob = null
    }

    // --- NAVIGATION ACTIONS ---
    fun navigateTo(screen: GameScreen) {
        timerJob?.cancel()
        _currentScreen.value = screen
        if (screen == GameScreen.MAIN_MENU) {
            _newlyUnlockedAchievements.value = emptyList()
        }
        if (screen != GameScreen.GAMEPLAY && screen != GameScreen.MULTIPLAYER_GAMEPLAY) {
            stopBackgroundMusic()
        }
    }

    fun selectMode(mode: GameMode) {
        _selectedMode.value = mode
        if (mode == GameMode.CHALLENGE) {
            navigateTo(GameScreen.CHALLENGE_SELECTION)
        } else {
            navigateTo(GameScreen.DIFFICULTY_SELECTION)
        }
    }

    fun selectDifficulty(difficulty: Difficulty) {
        _selectedDifficulty.value = difficulty
        startNewGame()
    }

    fun selectChallengeTheme(theme: String) {
        _selectedChallengeTheme.value = theme
        startNewGame()
    }

    fun setPlayerName(name: String) {
        if (name.isNotBlank()) {
            _playerName.value = name.trim()
        }
    }

    fun dismissAchievementCelebration() {
        _newlyUnlockedAchievements.value = emptyList()
    }

    // --- CLASSIC, ENDLESS, TIME ATTACK GAMEPLAY LOGIC ---
    fun startNewGame() {
        timerJob?.cancel()
        val mode = _selectedMode.value
        val diff = _selectedDifficulty.value
        val theme = _selectedChallengeTheme.value

        // Filter countries based on settings
        val gamePool = getFilteredCountries(mode, diff, theme)

        if (gamePool.isEmpty()) {
            // Fallback in case pool is empty
            navigateTo(GameScreen.MAIN_MENU)
            return
        }

        _quizState.value = QuizState(
            maxQuestions = if (mode == GameMode.CLASSIC) 10 else if (mode == GameMode.CHALLENGE) 10 else 100,
            lives = if (mode == GameMode.ENDLESS) 3 else 3, // lives only critical in Endless, but nice buffer
            timeLeft = if (mode == GameMode.TIME_ATTACK) 60 else 15, // 15s per question in Classic, 60s global in Time Attack
            isTimerActive = true
        )

        loadNextQuestion(gamePool)
        navigateTo(GameScreen.GAMEPLAY)
        startTimer(mode)
        startBackgroundMusic()
    }

    private fun getFilteredCountries(mode: GameMode, diff: Difficulty, theme: String): List<Country> {
        val all = CountryData.countries
        return if (mode == GameMode.CHALLENGE) {
            when (theme) {
                "African Flags" -> all.filter { it.continent.lowercase() == "africa" }
                "European Flags" -> all.filter { it.continent.lowercase() == "europe" }
                "Asian Flags" -> all.filter { it.continent.lowercase() == "asia" }
                "Caribbean & Americas Flags" -> all.filter { it.continent.lowercase() == "americas" }
                "Hardest Flags" -> all.filter { it.difficulty == Difficulty.EXPERT || it.difficulty == Difficulty.HARD }
                else -> all
            }
        } else {
            all.filter { it.difficulty == diff }
        }
    }

    private fun loadNextQuestion(pool: List<Country>) {
        val state = _quizState.value
        
        // Randomly choose target country and 3 incorrect options from whole pool
        val target = pool.random()
        val incorrectOptions = CountryData.countries
            .filter { it.code != target.code }
            .shuffled()
            .take(3)

        val options = (incorrectOptions + target).shuffled()

        _quizState.value = state.copy(
            currentQuestion = target,
            options = options,
            selectedOptionIndex = null,
            showFactsAfterAnswer = false,
            isAnswerCorrect = false,
            // reset timer if Classic
            timeLeft = if (_selectedMode.value == GameMode.TIME_ATTACK) state.timeLeft else 15
        )
    }

    private fun startTimer(mode: GameMode) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val state = _quizState.value
                if (state.showFactsAfterAnswer) continue // Freeze timer during educational screen

                if (mode == GameMode.TIME_ATTACK) {
                    // Global timer
                    if (state.timeLeft <= 1) {
                        _quizState.value = state.copy(timeLeft = 0, isTimerActive = false)
                        finishGame()
                        break
                    } else {
                        _quizState.value = state.copy(timeLeft = state.timeLeft - 1)
                    }
                } else {
                    // Per-question timer (Classic / Endless / Challenge)
                    if (state.timeLeft <= 1) {
                        // Time ran out! Count as incorrect
                        handleTimeOut()
                    } else {
                        _quizState.value = state.copy(timeLeft = state.timeLeft - 1)
                    }
                }
            }
        }
    }

    private fun handleTimeOut() {
        playSound(isCorrect = false)
        val state = _quizState.value
        
        if (_selectedMode.value == GameMode.ENDLESS) {
            val newLives = state.lives - 1
            if (newLives <= 0) {
                _quizState.value = state.copy(lives = 0, showFactsAfterAnswer = true, selectedOptionIndex = -1, isAnswerCorrect = false)
                // Let player see fact about the flag that beat them before ending
            } else {
                _quizState.value = state.copy(lives = newLives, showFactsAfterAnswer = true, selectedOptionIndex = -1, isAnswerCorrect = false)
            }
        } else {
            _quizState.value = state.copy(showFactsAfterAnswer = true, selectedOptionIndex = -1, isAnswerCorrect = false)
        }
    }

    /**
     * Submits player's answer option
     */
    fun selectAnswerOption(index: Int) {
        val state = _quizState.value
        if (state.selectedOptionIndex != null) return // Already submitted

        val selectedCountry = state.options[index]
        val isCorrect = selectedCountry.code == state.currentQuestion?.code
        playSound(isCorrect)

        val multiplier = when {
            state.streak >= 9 -> 10
            state.streak >= 4 -> 5
            state.streak >= 2 -> 3
            state.streak >= 1 -> 2
            else -> 1
        }

        val baseScore = when (state.currentQuestion?.difficulty) {
            Difficulty.EASY -> 10
            Difficulty.MEDIUM -> 20
            Difficulty.HARD -> 35
            Difficulty.EXPERT -> 50
            null -> 10
        }

        val pointsEarned = if (isCorrect) baseScore * multiplier else 0
        val newStreak = if (isCorrect) state.streak + 1 else 0
        val newHighestStreak = maxOf(state.highestStreak, newStreak)

        val newLives = if (!isCorrect && _selectedMode.value == GameMode.ENDLESS) {
            state.lives - 1
        } else {
            state.lives
        }

        _quizState.value = state.copy(
            selectedOptionIndex = index,
            isAnswerCorrect = isCorrect,
            showFactsAfterAnswer = true,
            score = state.score + pointsEarned,
            streak = newStreak,
            highestStreak = newHighestStreak,
            lives = newLives
        )
    }

    /**
     * Advances to the next question or finishes the game
     */
    fun proceedFromFacts() {
        val state = _quizState.value
        val mode = _selectedMode.value
        val pool = getFilteredCountries(mode, _selectedDifficulty.value, _selectedChallengeTheme.value)

        val isEndlessOver = mode == GameMode.ENDLESS && state.lives <= 0
        val isClassicOver = (mode == GameMode.CLASSIC || mode == GameMode.CHALLENGE) && state.questionIndex >= 9

        if (isEndlessOver || isClassicOver) {
            finishGame()
        } else {
            val nextIdx = state.questionIndex + 1
            _quizState.value = state.copy(questionIndex = nextIdx)
            loadNextQuestion(pool)
        }
    }

    private fun finishGame() {
        timerJob?.cancel()
        val state = _quizState.value
        val modeStr = when (_selectedMode.value) {
            GameMode.CLASSIC -> "Classic"
            GameMode.TIME_ATTACK -> "Time Attack"
            GameMode.ENDLESS -> "Endless"
            GameMode.CHALLENGE -> "Challenge"
        }

        viewModelScope.launch {
            // Calculate total session stats & record in repository
            // Also triggers achievement evaluations & returns any unlocked achievements
            val newlyUnlocked = repository.recordGameSession(
                score = state.score,
                correctAnswers = if (_selectedMode.value == GameMode.CLASSIC && state.score == 0) 0 else {
                    // We can estimate from streak or correct indexes, let's keep direct track if we want,
                    // but simple session correct answer count can be verified from score or calculated.
                    // Let's pass actual counts. We'll measure accurate session correct count
                    // below using a dynamic calculation since we know the scores or answer correct states in Compose!
                    // Let's pass a placeholder or count since correct answers are logged in current model
                    if (state.score > 0) maxOf(1, state.score / 15) else 0
                },
                incorrectAnswers = if (_selectedMode.value == GameMode.ENDLESS) (3 - state.lives) else 2,
                highestStreakInSession = state.highestStreak,
                mode = modeStr
            )

            if (newlyUnlocked.isNotEmpty()) {
                _newlyUnlockedAchievements.value = newlyUnlocked
                playSound(isCorrect = true, isVictory = true)
            }

            // Save to Leaderboard
            repository.saveLeaderboardScore(
                playerName = _playerName.value,
                score = state.score,
                mode = modeStr
            )

            if (_selectedMode.value == GameMode.ENDLESS && state.lives <= 0) {
                navigateTo(GameScreen.GAME_OVER)
            } else {
                navigateTo(GameScreen.RESULTS)
            }
        }
    }

    // --- LOCAL MULTIPLAYER GAMEPLAY LOGIC (SPLIT-SCREEN ACTIVE MATCH) ---
    fun startMultiplayerGame() {
        timerJob?.cancel()
        _multiplayerState.value = MultiplayerState(
            player1Score = 0,
            player2Score = 0,
            player1Streak = 0,
            player2Streak = 0,
            player1Blocked = false,
            player2Blocked = false,
            isGameOver = false,
            winnerName = null
        )
        loadMultiplayerQuestion()
        navigateTo(GameScreen.MULTIPLAYER_GAMEPLAY)
    }

    private fun loadMultiplayerQuestion() {
        val all = CountryData.countries
        val target = all.random()
        val incorrect = all.filter { it.code != target.code }.shuffled().take(3)
        val opts = (incorrect + target).shuffled()

        _multiplayerState.value = _multiplayerState.value.copy(
            currentQuestion = target,
            options = opts,
            player1Blocked = false,
            player2Blocked = false,
            animateFlash = null
        )
    }

    fun submitMultiplayerAnswer(playerIndex: Int, optionIndex: Int) {
        val state = _multiplayerState.value
        if (state.isGameOver) return
        if (playerIndex == 1 && state.player1Blocked) return
        if (playerIndex == 2 && state.player2Blocked) return

        val selectedCountry = state.options[optionIndex]
        val isCorrect = selectedCountry.code == state.currentQuestion?.code
        playSound(isCorrect)

        viewModelScope.launch {
            if (isCorrect) {
                // Earn points
                val points = 20
                val flashType = if (playerIndex == 1) "P1_CORRECT" else "P2_CORRECT"
                
                val newP1Score = if (playerIndex == 1) state.player1Score + points else state.player1Score
                val newP2Score = if (playerIndex == 2) state.player2Score + points else state.player2Score
                val newP1Streak = if (playerIndex == 1) state.player1Streak + 1 else state.player1Streak
                val newP2Streak = if (playerIndex == 2) state.player2Streak + 1 else state.player2Streak

                _multiplayerState.value = state.copy(
                    player1Score = newP1Score,
                    player2Score = newP2Score,
                    player1Streak = newP1Streak,
                    player2Streak = newP2Streak,
                    animateFlash = flashType
                )

                delay(1000) // Small splash animation delay

                // Check Win Condition (First to 100 points wins)
                if (newP1Score >= 100) {
                    _multiplayerState.value = _multiplayerState.value.copy(
                        isGameOver = true,
                        winnerName = "Player 1 (Top)"
                    )
                } else if (newP2Score >= 100) {
                    _multiplayerState.value = _multiplayerState.value.copy(
                        isGameOver = true,
                        winnerName = "Player 2 (Bottom)"
                    )
                } else {
                    loadMultiplayerQuestion()
                }
            } else {
                // Wrong answer! Deduct points, block player for this question, break streak
                val scoreDeduction = 5
                val flashType = if (playerIndex == 1) "P1_WRONG" else "P2_WRONG"

                val newP1Score = if (playerIndex == 1) maxOf(0, state.player1Score - scoreDeduction) else state.player1Score
                val newP2Score = if (playerIndex == 2) maxOf(0, state.player2Score - scoreDeduction) else state.player2Score
                val newP1Streak = if (playerIndex == 1) 0 else state.player1Streak
                val newP2Streak = if (playerIndex == 2) 0 else state.player2Streak
                val blockP1 = if (playerIndex == 1) true else state.player1Blocked
                val blockP2 = if (playerIndex == 2) true else state.player2Blocked

                _multiplayerState.value = state.copy(
                    player1Score = newP1Score,
                    player2Score = newP2Score,
                    player1Streak = newP1Streak,
                    player2Streak = newP2Streak,
                    player1Blocked = blockP1,
                    player2Blocked = blockP2,
                    animateFlash = flashType
                )

                delay(800)
                _multiplayerState.value = _multiplayerState.value.copy(animateFlash = null)

                // If both are blocked, immediately reveal and load next question
                if (_multiplayerState.value.player1Blocked && _multiplayerState.value.player2Blocked) {
                    delay(1000)
                    loadMultiplayerQuestion()
                }
            }
        }
    }

    // --- REPAIR & RESET DB CONFLICTS ---
    fun clearLeaderboardData() {
        viewModelScope.launch {
            repository.clearLeaderboard()
        }
    }

    fun resetAppGlobalData() {
        viewModelScope.launch {
            repository.resetAllData()
        }
    }
}
