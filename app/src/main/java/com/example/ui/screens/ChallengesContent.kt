package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SurpriseConfig
import com.example.ui.components.ChoiceOptionCard
import com.example.ui.components.CouplePhotoImage
import com.example.ui.components.CuteHintBanner
import com.example.ui.components.GoldenActionButton
import com.example.ui.components.SuccessCelebrationBlock
import com.example.ui.components.VelvetSurfaceCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.RoseBlush
import com.example.ui.theme.RoseDeep
import com.example.ui.theme.VelvetNight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun Side1MemoryChallenge(
    config: SurpriseConfig,
    options: List<String>,
    solved: Boolean,
    hintMessage: String?,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit
) {
    var wrongChoices by remember { mutableStateOf(setOf<String>()) }

    VelvetSurfaceCard(isHighlighted = solved) {
        AnimatedContent(
            targetState = solved,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "s1_state"
        ) { isDone ->
            if (isDone) {
                SuccessCelebrationBlock(
                    message = config.side1SuccessMessage,
                    extraClue = "Lado 1 aceso em dourado!",
                    nextButtonText = "Girar para o próximo lado",
                    onNext = onNext
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = config.side1Question,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    options.forEachIndexed { idx, opt ->
                        ChoiceOptionCard(
                            text = opt,
                            isSelectedWrong = opt in wrongChoices,
                            onClick = {
                                if (!opt.trim().equals(config.side1CorrectDate.trim(), ignoreCase = true)) {
                                    wrongChoices = wrongChoices + opt
                                }
                                onSelectOption(opt)
                            },
                            modifier = Modifier
                                .padding(vertical = 5.dp)
                                .testTag("side1_option_$idx")
                        )
                    }
                    CuteHintBanner(hintText = hintMessage)
                }
            }
        }
    }
}

@Composable
fun Side2PhotoChallenge(
    config: SurpriseConfig,
    photoGridOrder: List<Int>,
    solved: Boolean,
    hintMessage: String?,
    onSelectPhoto: (Int) -> Unit,
    onNext: () -> Unit
) {
    var wrongIds by remember { mutableStateOf(setOf<Int>()) }
    val cdCouple = stringResource(R.string.cd_couple_photo)
    val cdDecoy = stringResource(R.string.cd_decoy_photo)
    val previewPainterCoffee = if (LocalInspectionMode.current) painterResource(R.drawable.img_decoy_coffee) else null
    val previewPainterRings = if (LocalInspectionMode.current) painterResource(R.drawable.img_decoy_rings) else null
    val previewPainterSunset = if (LocalInspectionMode.current) painterResource(R.drawable.img_decoy_sunset) else null

    VelvetSurfaceCard(isHighlighted = solved) {
        AnimatedContent(
            targetState = solved,
            transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(220)) },
            label = "s2_state"
        ) { isDone ->
            if (isDone) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(2.dp, ChampagneGoldBright, RoundedCornerShape(22.dp))
                    ) {
                        CouplePhotoImage(
                            photoPath = config.couplePhotoPath,
                            contentDescription = cdCouple,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(VelvetNight.copy(alpha = 0.72f))
                                .border(1.dp, ChampagneGoldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = RoseBlush,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    SuccessCelebrationBlock(
                        message = config.side2SuccessMessage,
                        extraClue = "Pista do próximo lado: ${config.side2NextClue}",
                        nextButtonText = "Girar para o próximo lado",
                        onNext = onNext
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = config.side2Prompt,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    val rows = photoGridOrder.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { photoId ->
                                    val isWrong = photoId in wrongIds
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .testTag("side2_photo_$photoId")
                                            .clickable {
                                                if (photoId != 0) wrongIds = wrongIds + photoId
                                                onSelectPhoto(photoId)
                                            },
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(
                                            width = if (isWrong) 2.dp else 1.dp,
                                            color = if (isWrong) RoseBlush.copy(alpha = 0.7f) else ChampagneGold.copy(alpha = 0.35f)
                                        )
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            when (photoId) {
                                                0 -> CouplePhotoImage(
                                                    photoPath = config.couplePhotoPath,
                                                    contentDescription = cdCouple,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                1 -> AsyncImage(
                                                    model = R.drawable.img_decoy_coffee,
                                                    contentDescription = cdDecoy,
                                                    placeholder = previewPainterCoffee,
                                                    error = previewPainterCoffee,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                2 -> AsyncImage(
                                                    model = R.drawable.img_decoy_rings,
                                                    contentDescription = cdDecoy,
                                                    placeholder = previewPainterRings,
                                                    error = previewPainterRings,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                else -> AsyncImage(
                                                    model = R.drawable.img_decoy_sunset,
                                                    contentDescription = cdDecoy,
                                                    placeholder = previewPainterSunset,
                                                    error = previewPainterSunset,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            if (isWrong) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(VelvetNight.copy(alpha = 0.45f))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    CuteHintBanner(hintText = hintMessage)
                }
            }
        }
    }
}

@Composable
fun Side3PhraseChallenge(
    config: SurpriseConfig,
    options: List<String>,
    solved: Boolean,
    hintMessage: String?,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit
) {
    var wrongChoices by remember { mutableStateOf(setOf<String>()) }

    VelvetSurfaceCard(isHighlighted = solved) {
        AnimatedContent(
            targetState = solved,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "s3_state"
        ) { isDone ->
            if (isDone) {
                SuccessCelebrationBlock(
                    message = config.side3SuccessMessage,
                    extraClue = "\"${config.side3CorrectAnswer}\"",
                    nextButtonText = "Girar para o próximo lado",
                    onNext = onNext
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = config.side3Prompt,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    options.forEachIndexed { idx, opt ->
                        ChoiceOptionCard(
                            text = opt,
                            isSelectedWrong = opt in wrongChoices,
                            onClick = {
                                if (!opt.trim().equals(config.side3CorrectAnswer.trim(), ignoreCase = true)) {
                                    wrongChoices = wrongChoices + opt
                                }
                                onSelectOption(opt)
                            },
                            modifier = Modifier
                                .padding(vertical = 5.dp)
                                .testTag("side3_option_$idx")
                        )
                    }
                    CuteHintBanner(hintText = hintMessage)
                }
            }
        }
    }
}

@Composable
fun Side4HugChallenge(
    config: SurpriseConfig,
    solved: Boolean,
    onHoldTick: (Float) -> Unit,
    onCompleted: () -> Unit,
    onNext: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val holdProgress = remember { Animatable(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var releasedEarly by remember { mutableStateOf(false) }
    val cdHeart = stringResource(R.string.cd_hold_heart)

    val infinite = rememberInfiniteTransition(label = "heart_beat")
    val idlePulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val scale by animateFloatAsState(
        targetValue = if (isHolding) 1.14f else idlePulse,
        animationSpec = spring(stiffness = 280f),
        label = "heart_scale"
    )

    VelvetSurfaceCard(isHighlighted = solved) {
        AnimatedContent(
            targetState = solved,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "s4_state"
        ) { isDone ->
            if (isDone) {
                SuccessCelebrationBlock(
                    message = config.side4SuccessMessage,
                    extraClue = "Lado 4 aceso em dourado!",
                    nextButtonText = "Girar para o próximo lado",
                    onNext = onNext
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = config.side4Instruction,
                        style = MaterialTheme.typography.displaySmall,
                        color = ChampagneGoldBright,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = config.side4Subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(26.dp))

                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .testTag("hug_heart_hold_button")
                            .semantics { contentDescription = cdHeart }
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    isHolding = true
                                    releasedEarly = false
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val job = scope.launch {
                                        val totalSteps = 25
                                        for (step in 1..totalSteps) {
                                            val frac = step.toFloat() / totalSteps
                                            holdProgress.animateTo(frac, tween(95, easing = LinearEasing))
                                            if (step % 5 == 0) {
                                                onHoldTick(frac)
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            delay(5)
                                        }
                                        isHolding = false
                                        onCompleted()
                                    }
                                    waitForUpOrCancellation()
                                    if (job.isActive) {
                                        job.cancel()
                                        isHolding = false
                                        if (holdProgress.value < 0.99f) {
                                            releasedEarly = true
                                            scope.launch {
                                                holdProgress.animateTo(0f, tween(320))
                                            }
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 7.dp.toPx()
                            drawCircle(
                                color = ChampagneGold.copy(alpha = 0.18f),
                                style = Stroke(width = stroke)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(RoseBlush, ChampagneGoldBright, ChampagneGold, RoseBlush)
                                ),
                                startAngle = -90f,
                                sweepAngle = holdProgress.value * 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .scale(scale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            RoseBlush.copy(alpha = if (isHolding) 0.95f else 0.72f),
                                            RoseDeep.copy(alpha = 0.95f)
                                        )
                                    )
                                )
                                .border(2.dp, ChampagneGoldBright.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = ChampagneGoldBright,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isHolding) {
                            "Segurando o abraço..."
                        } else {
                            "Toque e segure o coração"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isHolding) ChampagneGoldBright else MaterialTheme.colorScheme.secondary
                    )
                    if (releasedEarly && !isHolding) {
                        CuteHintBanner(
                            hintText = "Não solta ainda! Segure o coraçãozinho por 2 segundos enquanto me abraça."
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Side5RiddleChallenge(
    config: SurpriseConfig,
    input: String,
    solved: Boolean,
    hintMessage: String?,
    onInputChange: (String) -> Unit,
    onRequestHint: () -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    VelvetSurfaceCard(isHighlighted = solved) {
        AnimatedContent(
            targetState = solved,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "s5_state"
        ) { isDone ->
            if (isDone) {
                SuccessCelebrationBlock(
                    message = config.side5SuccessMessage,
                    extraClue = "Resposta: ${config.side5Answer}",
                    nextButtonText = "Girar para o último lado",
                    onNext = onNext
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = config.side5Riddle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    OutlinedTextField(
                        value = input,
                        onValueChange = onInputChange,
                        singleLine = true,
                        placeholder = { Text("Escreva sua resposta aqui...") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            cursorColor = ChampagneGoldBright,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("side5_answer_input")
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    GoldenActionButton(
                        text = "Conferir resposta",
                        onClick = onSubmit,
                        enabled = input.isNotBlank(),
                        modifier = Modifier.testTag("side5_submit_button")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onRequestHint,
                        modifier = Modifier.testTag("side5_hint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = RoseBlush,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Quero uma dica fofa",
                            color = RoseBlush,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    CuteHintBanner(hintText = hintMessage)
                }
            }
        }
    }
}

@Composable
fun Side6OpenDieChallenge(
    config: SurpriseConfig,
    onExplode: () -> Unit
) {
    VelvetSurfaceCard(isHighlighted = true) {
        Text(
            text = "Os 6 lados acenderam!",
            style = MaterialTheme.typography.headlineMedium,
            color = ChampagneGoldBright,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = config.side6Prompt,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        GoldenActionButton(
            text = "Abrir o Dado do Amor",
            icon = Icons.Rounded.AutoAwesome,
            onClick = onExplode,
            modifier = Modifier.testTag("open_final_die_button")
        )
    }
}
