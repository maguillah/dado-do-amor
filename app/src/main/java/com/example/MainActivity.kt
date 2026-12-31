package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameStage
import com.example.data.getSideStory
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.components.GoldenActionButton
import com.example.ui.components.MagicDice3D
import com.example.ui.components.RomanticAtmosphereBackground
import com.example.ui.components.RomanticTopBar
import com.example.ui.components.SubtleSecondaryButton
import com.example.ui.components.VelvetSurfaceCard
import com.example.ui.screens.FinalRevealScreen
import com.example.ui.screens.PersonalizeScreen
import com.example.ui.screens.Side1MemoryChallenge
import com.example.ui.screens.Side2PhotoChallenge
import com.example.ui.screens.Side3PhraseChallenge
import com.example.ui.screens.Side4HugChallenge
import com.example.ui.screens.Side5RiddleChallenge
import com.example.ui.screens.Side6OpenDieChallenge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.DadoDoAmorTheme
import com.example.ui.theme.RoseBlush

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DadoDoAmorTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                DadoDoAmorApp(
                    state = state,
                    onToggleMusic = viewModel::toggleMusic,
                    onOpenPersonalize = viewModel::openPersonalize,
                    onClosePersonalize = viewModel::closePersonalize,
                    onStartPlaying = viewModel::onStartPlayingTapped,
                    onConfirmRead = viewModel::confirmReadCurrentSide,
                    onSide1Option = viewModel::submitSide1Option,
                    onSide2Photo = viewModel::submitSide2Photo,
                    onSide3Option = viewModel::submitSide3Option,
                    onSide4HoldTick = { progress -> viewModel.soundEngine.playHoldPulse(progress) },
                    onSide4Complete = viewModel::completeSide4Hug,
                    onSide5Input = viewModel::onSide5InputChange,
                    onSide5Hint = viewModel::showSide5Hint,
                    onSide5Submit = viewModel::submitSide5Riddle,
                    onNextSide = viewModel::advanceToNextSide,
                    onTriggerExplosion = viewModel::triggerFinalExplosion,
                    onOpenRevealDirect = viewModel::openRevealDirect,
                    onReplayReveal = viewModel::replayFinalReveal,
                    onPlayAgain = viewModel::restartGameKeepingConfig,
                    onSaveConfig = viewModel::saveCustomization,
                    onPickPhoto = viewModel::pickCouplePhoto,
                    onClearPhoto = viewModel::clearCouplePhoto,
                    onWipeAll = viewModel::wipeEverything,
                    onConsumeBanner = viewModel::consumeStatusBanner
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.setAppForeground(true)
    }

    override fun onPause() {
        viewModel.setAppForeground(false)
        super.onPause()
    }
}

@Composable
private fun DadoDoAmorApp(
    state: MainUiState,
    onToggleMusic: () -> Unit,
    onOpenPersonalize: () -> Unit,
    onClosePersonalize: () -> Unit,
    onStartPlaying: () -> Unit,
    onConfirmRead: () -> Unit,
    onSide1Option: (String) -> Unit,
    onSide2Photo: (Int) -> Unit,
    onSide3Option: (String) -> Unit,
    onSide4HoldTick: (Float) -> Unit,
    onSide4Complete: () -> Unit,
    onSide5Input: (String) -> Unit,
    onSide5Hint: () -> Unit,
    onSide5Submit: () -> Unit,
    onNextSide: () -> Unit,
    onTriggerExplosion: () -> Unit,
    onOpenRevealDirect: () -> Unit,
    onReplayReveal: () -> Unit,
    onPlayAgain: () -> Unit,
    onSaveConfig: (com.example.data.SurpriseConfig) -> Unit,
    onPickPhoto: (android.net.Uri) -> Unit,
    onClearPhoto: () -> Unit,
    onWipeAll: () -> Unit,
    onConsumeBanner: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onConsumeBanner()
        }
    }

    val heartIntensity = when (state.progress.stage) {
        GameStage.COMPLETED_REVEAL, GameStage.EXPLODING_FINAL -> 1.85f
        else -> 1f
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RomanticAtmosphereBackground(heartIntensity = heartIntensity)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            if (!state.isLoaded) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ChampagneGoldBright)
                }
            } else if (state.showPersonalizeScreen) {
                PersonalizeScreen(
                    config = state.config,
                    isSavingPhoto = state.isSavingPhoto,
                    onBack = onClosePersonalize,
                    onSave = onSaveConfig,
                    onPickPhoto = onPickPhoto,
                    onClearPhoto = onClearPhoto,
                    onRestartGameOnly = onPlayAgain,
                    onWipeEverything = onWipeAll
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    RomanticTopBar(
                        litSides = state.progress.litSides,
                        currentSide = state.progress.currentSide,
                        showProgress = state.progress.stage != GameStage.WELCOME &&
                            state.progress.stage != GameStage.COMPLETED_REVEAL,
                        musicEnabled = state.progress.musicEnabled,
                        onToggleMusic = onToggleMusic,
                        onOpenPersonalize = onOpenPersonalize
                    )

                    AnimatedContent(
                        targetState = state.progress.stage,
                        transitionSpec = {
                            (fadeIn(tween(420)) + slideInVertically { it / 16 }) togetherWith fadeOut(tween(260))
                        },
                        modifier = Modifier.weight(1f),
                        label = "stage_switch"
                    ) { stage ->
                        when (stage) {
                            GameStage.WELCOME -> WelcomeStage(
                                state = state,
                                onStartPlaying = onStartPlaying,
                                onOpenRevealDirect = onOpenRevealDirect,
                                onSecretTapPersonalize = onOpenPersonalize
                            )

                            GameStage.ROLLING_TO_SIDE -> RollingStage(
                                targetSide = state.progress.currentSide,
                                litSides = state.progress.litSides,
                                rollToken = state.diceRollToken
                            )

                            GameStage.READING_SIDE -> ReadingStage(
                                state = state,
                                onConfirmRead = onConfirmRead
                            )

                            GameStage.CHALLENGE_SIDE -> ChallengeStage(
                                state = state,
                                onSide1Option = onSide1Option,
                                onSide2Photo = onSide2Photo,
                                onSide3Option = onSide3Option,
                                onSide4HoldTick = onSide4HoldTick,
                                onSide4Complete = onSide4Complete,
                                onSide5Input = onSide5Input,
                                onSide5Hint = onSide5Hint,
                                onSide5Submit = onSide5Submit,
                                onNextSide = onNextSide,
                                onTriggerExplosion = onTriggerExplosion
                            )

                            GameStage.EXPLODING_FINAL -> ExplodingFinalStage(
                                litSides = state.progress.litSides
                            )

                            GameStage.COMPLETED_REVEAL -> FinalRevealScreen(
                                config = state.config,
                                replayToken = state.revealReplayToken,
                                onReplayReveal = onReplayReveal,
                                onPlayAgain = onPlayAgain
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
        )
    }
}

@Composable
private fun WelcomeStage(
    state: MainUiState,
    onStartPlaying: () -> Unit,
    onOpenRevealDirect: () -> Unit,
    onSecretTapPersonalize: () -> Unit
) {
    var secretTaps by remember { mutableIntStateOf(0) }
    val name = state.config.displayName()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "UM ANO DE NÓS",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    secretTaps += 1
                    if (secretTaps >= 5) {
                        secretTaps = 0
                        onSecretTapPersonalize()
                    }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Dado do Amor",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Uma surpresa preparada para você, $name.",
                style = MaterialTheme.typography.bodyLarge,
                color = RoseBlush,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            MagicDice3D(
                targetSide = 1,
                litSides = state.progress.litSides,
                isIdleSpinning = true,
                rollToken = 0,
                isExploding = false,
                onTap = onStartPlaying,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .widthIn(max = 290.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Toque no dado para rolar e abrir o primeiro desafio.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            GoldenActionButton(
                text = if (state.progress.litSides.isNotEmpty()) "Continuar jogando" else "Tocar e jogar",
                icon = Icons.Rounded.Casino,
                onClick = onStartPlaying,
                modifier = Modifier.testTag("start_play_button")
            )

            if (state.progress.hasEverCompleted) {
                Spacer(modifier = Modifier.height(10.dp))
                SubtleSecondaryButton(
                    text = "Rever a revelação final",
                    icon = Icons.Rounded.Visibility,
                    onClick = onOpenRevealDirect,
                    modifier = Modifier.testTag("welcome_review_reveal_button")
                )
            }
        }
    }
}

@Composable
private fun RollingStage(
    targetSide: Int,
    litSides: Set<Int>,
    rollToken: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Rolando o dado...",
            style = MaterialTheme.typography.headlineMedium,
            color = ChampagneGoldBright
        )
        Spacer(modifier = Modifier.height(18.dp))
        MagicDice3D(
            targetSide = targetSide,
            litSides = litSides,
            isIdleSpinning = false,
            rollToken = rollToken,
            isExploding = false,
            modifier = Modifier
                .fillMaxWidth(0.74f)
                .widthIn(max = 280.dp)
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Lado $targetSide de 6",
            style = MaterialTheme.typography.labelLarge,
            color = RoseBlush
        )
    }
}

@Composable
private fun ReadingStage(
    state: MainUiState,
    onConfirmRead: () -> Unit
) {
    val story = getSideStory(state.progress.currentSide, state.config)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MagicDice3D(
                targetSide = story.side,
                litSides = state.progress.litSides,
                isIdleSpinning = false,
                rollToken = 0,
                isExploding = false,
                modifier = Modifier.size(164.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            VelvetSurfaceCard(isHighlighted = story.side == 6) {
                Text(
                    text = "LADO ${story.side} DE 6",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = story.readingText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                GoldenActionButton(
                    text = story.buttonLabel,
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = onConfirmRead,
                    modifier = Modifier.testTag("confirm_read_button")
                )
            }
        }
    }
}

@Composable
private fun ChallengeStage(
    state: MainUiState,
    onSide1Option: (String) -> Unit,
    onSide2Photo: (Int) -> Unit,
    onSide3Option: (String) -> Unit,
    onSide4HoldTick: (Float) -> Unit,
    onSide4Complete: () -> Unit,
    onSide5Input: (String) -> Unit,
    onSide5Hint: () -> Unit,
    onSide5Submit: () -> Unit,
    onNextSide: () -> Unit,
    onTriggerExplosion: () -> Unit
) {
    val side = state.progress.currentSide
    val solved = state.sideSolvedInPlace || (side in state.progress.litSides && side < 6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MagicDice3D(
                targetSide = side,
                litSides = state.progress.litSides,
                isIdleSpinning = false,
                rollToken = 0,
                isExploding = false,
                modifier = Modifier.size(if (side == 6) 220.dp else 132.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "LADO $side DE 6",
                style = MaterialTheme.typography.labelMedium,
                color = if (solved) ChampagneGoldBright else ChampagneGold
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (side) {
                1 -> Side1MemoryChallenge(
                    config = state.config,
                    options = state.side1Options,
                    solved = solved,
                    hintMessage = state.activeHintMessage,
                    onSelectOption = onSide1Option,
                    onNext = onNextSide
                )
                2 -> Side2PhotoChallenge(
                    config = state.config,
                    photoGridOrder = state.photoGridOrder,
                    solved = solved,
                    hintMessage = state.activeHintMessage,
                    onSelectPhoto = onSide2Photo,
                    onNext = onNextSide
                )
                3 -> Side3PhraseChallenge(
                    config = state.config,
                    options = state.side3Options,
                    solved = solved,
                    hintMessage = state.activeHintMessage,
                    onSelectOption = onSide3Option,
                    onNext = onNextSide
                )
                4 -> Side4HugChallenge(
                    config = state.config,
                    solved = solved,
                    onHoldTick = onSide4HoldTick,
                    onCompleted = onSide4Complete,
                    onNext = onNextSide
                )
                5 -> Side5RiddleChallenge(
                    config = state.config,
                    input = state.side5Input,
                    solved = solved,
                    hintMessage = state.activeHintMessage,
                    onInputChange = onSide5Input,
                    onRequestHint = onSide5Hint,
                    onSubmit = onSide5Submit,
                    onNext = onNextSide
                )
                else -> Side6OpenDieChallenge(
                    config = state.config,
                    onExplode = onTriggerExplosion
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ExplodingFinalStage(litSides: Set<Int>) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        MagicDice3D(
            targetSide = 6,
            litSides = litSides + setOf(1, 2, 3, 4, 5, 6),
            isIdleSpinning = false,
            rollToken = 0,
            isExploding = true,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 380.dp)
        )
    }
}
