package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.GameProgress
import com.example.data.GameStage
import com.example.data.SurpriseConfig
import com.example.data.SurpriseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoaded: Boolean = false,
    val config: SurpriseConfig = SurpriseConfig(),
    val progress: GameProgress = GameProgress(),
    val showPersonalizeScreen: Boolean = false,
    val diceRollToken: Int = 0,
    val side1Options: List<String> = emptyList(),
    val side3Options: List<String> = emptyList(),
    val photoGridOrder: List<Int> = listOf(1, 0, 2, 3), // 0 = foto do casal, 1..3 = decoys
    val sideSolvedInPlace: Boolean = false,
    val activeHintMessage: String? = null,
    val side5Input: String = "",
    val statusBannerMessage: String? = null,
    val isSavingPhoto: Boolean = false,
    val revealReplayToken: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SurpriseRepository(application.applicationContext)
    val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val initialConfig = repository.configFlow.first()
            val initialProgress = repository.progressFlow.first()
            soundEngine.setMusicEnabled(initialProgress.musicEnabled)
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    config = initialConfig,
                    progress = initialProgress,
                    side1Options = initialConfig.side1Options().shuffled(),
                    side3Options = initialConfig.side3Options().shuffled(),
                    photoGridOrder = listOf(0, 1, 2, 3).shuffled()
                )
            }

            combine(repository.configFlow, repository.progressFlow) { cfg, prog -> cfg to prog }
                .collect { (cfg, prog) ->
                    _uiState.update { current ->
                        val shouldRefreshSide1 = current.config.side1CorrectDate != cfg.side1CorrectDate ||
                            current.config.side1WrongDate1 != cfg.side1WrongDate1 ||
                            current.config.side1WrongDate2 != cfg.side1WrongDate2 ||
                            current.config.side1WrongDate3 != cfg.side1WrongDate3
                        val shouldRefreshSide3 = current.config.side3CorrectAnswer != cfg.side3CorrectAnswer ||
                            current.config.side3FunnyOption1 != cfg.side3FunnyOption1 ||
                            current.config.side3FunnyOption2 != cfg.side3FunnyOption2 ||
                            current.config.side3FunnyOption3 != cfg.side3FunnyOption3

                        current.copy(
                            config = cfg,
                            progress = prog,
                            side1Options = if (shouldRefreshSide1) cfg.side1Options().shuffled() else current.side1Options,
                            side3Options = if (shouldRefreshSide3) cfg.side3Options().shuffled() else current.side3Options
                        )
                    }
                }
        }
    }

    fun setAppForeground(foreground: Boolean) {
        soundEngine.setAppActive(foreground)
    }

    fun toggleMusic() {
        val next = !_uiState.value.progress.musicEnabled
        soundEngine.setMusicEnabled(next)
        viewModelScope.launch {
            val updated = _uiState.value.progress.copy(musicEnabled = next)
            repository.saveProgress(updated)
        }
    }

    fun startRollToSide(targetSide: Int) {
        val side = targetSide.coerceIn(1, 6)
        soundEngine.playDiceRoll()
        _uiState.update {
            it.copy(
                diceRollToken = it.diceRollToken + 1,
                sideSolvedInPlace = false,
                activeHintMessage = null,
                side5Input = ""
            )
        }
        viewModelScope.launch {
            val rollingProgress = _uiState.value.progress.copy(
                stage = GameStage.ROLLING_TO_SIDE,
                currentSide = side,
                hasReadCurrentSide = false
            )
            repository.saveProgress(rollingProgress)
            delay(1350L)
            val readingProgress = rollingProgress.copy(
                stage = GameStage.READING_SIDE,
                currentSide = side,
                hasReadCurrentSide = false
            )
            repository.saveProgress(readingProgress)
        }
    }

    fun onStartPlayingTapped() {
        val progress = _uiState.value.progress
        val nextSide = if (progress.litSides.size >= 6) 6 else (1..6).firstOrNull { it !in progress.litSides } ?: 1
        startRollToSide(nextSide)
    }

    fun confirmReadCurrentSide() {
        soundEngine.playHint()
        viewModelScope.launch {
            val updated = _uiState.value.progress.copy(
                stage = GameStage.CHALLENGE_SIDE,
                hasReadCurrentSide = true
            )
            repository.saveProgress(updated)
        }
    }

    fun submitSide1Option(option: String) {
        val config = _uiState.value.config
        if (option.trim().equals(config.side1CorrectDate.trim(), ignoreCase = true)) {
            markCurrentSideSolved(1)
        } else {
            soundEngine.playHint()
            _uiState.update { it.copy(activeHintMessage = config.side1Hint) }
        }
    }

    fun submitSide2Photo(photoId: Int) {
        val config = _uiState.value.config
        if (photoId == 0) {
            markCurrentSideSolved(2)
        } else {
            soundEngine.playHint()
            _uiState.update { it.copy(activeHintMessage = config.side2Hint) }
        }
    }

    fun submitSide3Option(option: String) {
        val config = _uiState.value.config
        if (option.trim().equals(config.side3CorrectAnswer.trim(), ignoreCase = true)) {
            markCurrentSideSolved(3)
        } else {
            soundEngine.playHint()
            _uiState.update { it.copy(activeHintMessage = config.side3Hint) }
        }
    }

    fun completeSide4Hug() {
        if (!_uiState.value.sideSolvedInPlace) {
            markCurrentSideSolved(4)
        }
    }

    fun onSide5InputChange(text: String) {
        _uiState.update { it.copy(side5Input = text) }
    }

    fun showSide5Hint() {
        soundEngine.playHint()
        _uiState.update { it.copy(activeHintMessage = it.config.side5Hint) }
    }

    fun submitSide5Riddle() {
        val config = _uiState.value.config
        val answer = _uiState.value.side5Input
        if (config.checkSide5Answer(answer)) {
            markCurrentSideSolved(5)
        } else {
            soundEngine.playHint()
            _uiState.update {
                it.copy(
                    activeHintMessage = "Quase lá, ${config.displayName()}! Dica: ${config.side5Hint}"
                )
            }
        }
    }

    private fun markCurrentSideSolved(side: Int) {
        soundEngine.playSuccess()
        _uiState.update {
            it.copy(
                sideSolvedInPlace = true,
                activeHintMessage = null
            )
        }
        viewModelScope.launch {
            delay(280L)
            soundEngine.playFaceLit(side)
            val updated = _uiState.value.progress.copy(
                litSides = _uiState.value.progress.litSides + side
            )
            repository.saveProgress(updated)
        }
    }

    fun advanceToNextSide() {
        val current = _uiState.value.progress.currentSide
        val next = (current + 1).coerceAtMost(6)
        startRollToSide(next)
    }

    fun triggerFinalExplosion() {
        soundEngine.playExplosion()
        viewModelScope.launch {
            val updated = _uiState.value.progress.copy(
                stage = GameStage.EXPLODING_FINAL,
                currentSide = 6,
                litSides = setOf(1, 2, 3, 4, 5, 6),
                hasReadCurrentSide = true,
                hasEverCompleted = true
            )
            repository.saveProgress(updated)
            delay(2750L)
            _uiState.update { it.copy(revealReplayToken = it.revealReplayToken + 1) }
            repository.saveProgress(
                updated.copy(stage = GameStage.COMPLETED_REVEAL)
            )
        }
    }

    fun openRevealDirect() {
        _uiState.update { it.copy(revealReplayToken = it.revealReplayToken + 1) }
        viewModelScope.launch {
            val updated = _uiState.value.progress.copy(
                stage = GameStage.COMPLETED_REVEAL,
                currentSide = 6,
                litSides = setOf(1, 2, 3, 4, 5, 6),
                hasEverCompleted = true
            )
            repository.saveProgress(updated)
        }
    }

    fun replayFinalReveal() {
        triggerFinalExplosion()
    }

    fun restartGameKeepingConfig() {
        soundEngine.playDiceRoll()
        _uiState.update {
            it.copy(
                sideSolvedInPlace = false,
                activeHintMessage = null,
                side5Input = "",
                photoGridOrder = listOf(0, 1, 2, 3).shuffled(),
                side1Options = it.config.side1Options().shuffled(),
                side3Options = it.config.side3Options().shuffled(),
                showPersonalizeScreen = false,
                statusBannerMessage = "Jogo reiniciado. Suas respostas continuam salvas."
            )
        }
        viewModelScope.launch {
            repository.resetProgressOnly(
                keepMusic = _uiState.value.progress.musicEnabled,
                keepEverCompleted = false
            )
        }
    }

    fun openPersonalize() {
        _uiState.update { it.copy(showPersonalizeScreen = true, statusBannerMessage = null) }
    }

    fun closePersonalize() {
        _uiState.update { it.copy(showPersonalizeScreen = false) }
    }

    fun saveCustomization(config: SurpriseConfig) {
        viewModelScope.launch {
            repository.saveConfig(config)
            _uiState.update {
                it.copy(
                    statusBannerMessage = "Tudo salvo somente neste celular.",
                    side1Options = config.side1Options().shuffled(),
                    side3Options = config.side3Options().shuffled()
                )
            }
        }
    }

    fun pickCouplePhoto(uri: Uri) {
        _uiState.update { it.copy(isSavingPhoto = true) }
        viewModelScope.launch {
            val path = repository.saveCouplePhotoFromUri(uri)
            if (path != null) {
                val updated = _uiState.value.config.copy(couplePhotoPath = path)
                repository.saveConfig(updated)
                _uiState.update {
                    it.copy(
                        isSavingPhoto = false,
                        statusBannerMessage = "Foto do casal salva no aparelho."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSavingPhoto = false,
                        statusBannerMessage = "Não foi possível carregar esta foto. Tente outra."
                    )
                }
            }
        }
    }

    fun clearCouplePhoto() {
        viewModelScope.launch {
            repository.deleteSavedPhotoFile()
            val updated = _uiState.value.config.copy(couplePhotoPath = null)
            repository.saveConfig(updated)
            _uiState.update { it.copy(statusBannerMessage = "Voltando para a ilustração padrão.") }
        }
    }

    fun wipeEverything() {
        viewModelScope.launch {
            repository.wipeEverything()
            val defaults = SurpriseConfig()
            _uiState.update {
                it.copy(
                    config = defaults,
                    progress = GameProgress(),
                    side1Options = defaults.side1Options().shuffled(),
                    side3Options = defaults.side3Options().shuffled(),
                    photoGridOrder = listOf(0, 1, 2, 3).shuffled(),
                    sideSolvedInPlace = false,
                    activeHintMessage = null,
                    side5Input = "",
                    showPersonalizeScreen = false,
                    statusBannerMessage = "Tudo foi apagado e voltou ao padrão."
                )
            }
        }
    }

    fun consumeStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
