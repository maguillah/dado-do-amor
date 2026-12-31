package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SurpriseConfig
import com.example.ui.components.CouplePhotoImage
import com.example.ui.components.GoldenActionButton
import com.example.ui.components.SubtleSecondaryButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.RoseBlush
import kotlinx.coroutines.delay

@Composable
fun FinalRevealScreen(
    config: SurpriseConfig,
    replayToken: Int,
    onReplayReveal: () -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val words = remember(config.finalDeclaration) {
        config.finalDeclaration.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    var visibleWordCount by remember(replayToken, config.finalDeclaration) { mutableIntStateOf(0) }
    val photoScale = remember(replayToken) { Animatable(0.72f) }
    val photoAlpha = remember(replayToken) { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "reveal_glow")
    val gentleBreath by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.028f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    LaunchedEffect(replayToken, words.size) {
        photoAlpha.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(replayToken) {
        photoScale.animateTo(1f, tween(1150, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(replayToken, config.finalDeclaration) {
        visibleWordCount = 0
        delay(550L)
        for (i in 1..words.size) {
            visibleWordCount = i
            val w = words[i - 1]
            val pauseMs = when {
                w.endsWith(".") || w.endsWith("!") || w.endsWith("?") -> 380L
                w.endsWith(",") || w.endsWith("—") || w.endsWith(";") -> 230L
                else -> 135L
            }
            delay(pauseMs)
        }
    }

    val scrollState = rememberScrollState()
    val cdCouple = stringResource(R.string.cd_couple_photo)
    val revealedText = words.take(visibleWordCount).joinToString(" ")
    val isFinishedTyping = visibleWordCount >= words.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ChampagneGoldBright,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "UM ANO DE NÓS",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGoldBright
                )
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ChampagneGoldBright,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Feliz 1 Ano, ${config.displayName()}",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Grande foto do casal emergindo em moldura dourada luminosa
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .scale(photoScale.value * gentleBreath)
                    .alpha(photoAlpha.value),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .shadow(
                            elevation = 28.dp,
                            shape = RoundedCornerShape(30.dp),
                            ambientColor = ChampagneGoldBright,
                            spotColor = ChampagneGold
                        )
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ChampagneGoldBright, ChampagneGold, RoseBlush)
                            )
                        )
                )
                CouplePhotoImage(
                    photoPath = config.couplePhotoPath,
                    contentDescription = cdCouple,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(27.dp))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Declaração aparecendo palavra por palavra
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isFinishedTyping) {
                        visibleWordCount = words.size
                    },
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = RoseBlush,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (revealedText.isNotEmpty()) revealedText else "...",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        lineHeight = MaterialTheme.typography.titleLarge.lineHeight * 1.25f
                    )
                    if (!isFinishedTyping) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "toque para mostrar tudo",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botões discretos para rever e jogar de novo
            GoldenActionButton(
                text = "Rever a revelação",
                icon = Icons.Rounded.AutoAwesome,
                onClick = onReplayReveal,
                modifier = Modifier.testTag("replay_reveal_button")
            )
            Spacer(modifier = Modifier.height(10.dp))
            SubtleSecondaryButton(
                text = "Jogar de novo",
                icon = Icons.Rounded.Replay,
                onClick = onPlayAgain,
                modifier = Modifier.testTag("play_again_button")
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
