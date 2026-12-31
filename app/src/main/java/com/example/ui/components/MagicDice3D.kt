package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ChampagneGoldDeep
import com.example.ui.theme.RoseBlush
import com.example.ui.theme.VelvetCardElevated
import com.example.ui.theme.VelvetNight
import com.example.ui.theme.VelvetWine
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun dot(other: Vec3) = x * other.x + y * other.y + z * other.z
    fun cross(other: Vec3) = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )
    fun normalized(): Vec3 {
        val len = sqrt(x * x + y * y + z * z).coerceAtLeast(0.0001f)
        return Vec3(x / len, y / len, z / len)
    }
}

private data class DieFaceDef(
    val number: Int,
    val center: Vec3,
    val uAxis: Vec3,
    val vAxis: Vec3,
    val normal: Vec3,
    val pips: List<Pair<Float, Float>>
)

private val DIE_FACES = listOf(
    DieFaceDef(
        number = 1,
        center = Vec3(0f, 0f, 1f),
        uAxis = Vec3(1f, 0f, 0f),
        vAxis = Vec3(0f, 1f, 0f),
        normal = Vec3(0f, 0f, 1f),
        pips = listOf(0f to 0f)
    ),
    DieFaceDef(
        number = 6,
        center = Vec3(0f, 0f, -1f),
        uAxis = Vec3(-1f, 0f, 0f),
        vAxis = Vec3(0f, 1f, 0f),
        normal = Vec3(0f, 0f, -1f),
        pips = listOf(
            -0.46f to -0.50f, 0.46f to -0.50f,
            -0.46f to 0f, 0.46f to 0f,
            -0.46f to 0.50f, 0.46f to 0.50f
        )
    ),
    DieFaceDef(
        number = 2,
        center = Vec3(1f, 0f, 0f),
        uAxis = Vec3(0f, 0f, -1f),
        vAxis = Vec3(0f, 1f, 0f),
        normal = Vec3(1f, 0f, 0f),
        pips = listOf(-0.46f to -0.46f, 0.46f to 0.46f)
    ),
    DieFaceDef(
        number = 5,
        center = Vec3(-1f, 0f, 0f),
        uAxis = Vec3(0f, 0f, 1f),
        vAxis = Vec3(0f, 1f, 0f),
        normal = Vec3(-1f, 0f, 0f),
        pips = listOf(
            -0.46f to -0.46f, 0.46f to -0.46f,
            0f to 0f,
            -0.46f to 0.46f, 0.46f to 0.46f
        )
    ),
    DieFaceDef(
        number = 3,
        center = Vec3(0f, -1f, 0f),
        uAxis = Vec3(1f, 0f, 0f),
        vAxis = Vec3(0f, 0f, 1f),
        normal = Vec3(0f, -1f, 0f),
        pips = listOf(-0.48f to -0.48f, 0f to 0f, 0.48f to 0.48f)
    ),
    DieFaceDef(
        number = 4,
        center = Vec3(0f, 1f, 0f),
        uAxis = Vec3(1f, 0f, 0f),
        vAxis = Vec3(0f, 0f, -1f),
        normal = Vec3(0f, 1f, 0f),
        pips = listOf(
            -0.46f to -0.46f, 0.46f to -0.46f,
            -0.46f to 0.46f, 0.46f to 0.46f
        )
    )
)

private fun targetAnglesForSide(side: Int): Pair<Float, Float> {
    // Ângulos em graus (rx, ry) que posicionam o lado desejado voltado para a câmera (+Z)
    // com leve inclinação charmosa para revelar profundidade 3D.
    val tiltX = 11f
    val tiltY = -12f
    return when (side) {
        1 -> (0f + tiltX) to (0f + tiltY)
        2 -> (0f + tiltX) to (-90f + tiltY)
        3 -> (-90f + tiltX) to (0f + tiltY)
        4 -> (90f + tiltX) to (0f + tiltY)
        5 -> (0f + tiltX) to (90f + tiltY)
        else -> (0f + tiltX) to (180f + tiltY)
    }
}

private fun rotateVec(v: Vec3, rxDeg: Float, ryDeg: Float, rzDeg: Float): Vec3 {
    val rx = rxDeg * PI.toFloat() / 180f
    val ry = ryDeg * PI.toFloat() / 180f
    val rz = rzDeg * PI.toFloat() / 180f

    // Rotação X
    val cx = cos(rx); val sx = sin(rx)
    val y1 = v.y * cx - v.z * sx
    val z1 = v.y * sx + v.z * cx
    val x1 = v.x

    // Rotação Y
    val cy = cos(ry); val sy = sin(ry)
    val x2 = x1 * cy + z1 * sy
    val z2 = -x1 * sy + z1 * cy
    val y2 = y1

    // Rotação Z
    val cz = cos(rz); val sz = sin(rz)
    val x3 = x2 * cz - y2 * sz
    val y3 = x2 * sz + y2 * cz
    return Vec3(x3, y3, z2)
}

private data class BurstParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val isHeart: Boolean,
    val isGold: Boolean,
    val spinFactor: Float
)

@Composable
fun MagicDice3D(
    targetSide: Int,
    litSides: Set<Int>,
    isIdleSpinning: Boolean,
    rollToken: Int,
    isExploding: Boolean,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null
) {
    val cdText = stringResource(R.string.cd_magic_die)
    val infinite = rememberInfiniteTransition(label = "die_idle")
    val idleAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "idle_spin"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val rotX = remember { Animatable(targetAnglesForSide(targetSide).first) }
    val rotY = remember { Animatable(targetAnglesForSide(targetSide).second) }
    val rotZ = remember { Animatable(0f) }
    val rollScale = remember { Animatable(1f) }
    val explosionProgress = remember { Animatable(0f) }

    LaunchedEffect(rollToken, targetSide) {
        if (rollToken > 0 && !isExploding) {
            explosionProgress.snapTo(0f)
            val (goalX, goalY) = targetAnglesForSide(targetSide)
            val startX = rotX.value
            val startY = rotY.value
            val deltaX = 360f * 2 + (goalX - (startX % 360f))
            val deltaY = 360f * 3 + (goalY - (startY % 360f))

            coroutineScope {
                launch {
                    rollScale.animateTo(1.18f, tween(380, easing = FastOutSlowInEasing))
                    rollScale.animateTo(1f, tween(860, easing = FastOutSlowInEasing))
                }
                launch {
                    rotX.animateTo(startX + deltaX, tween(1220, easing = FastOutSlowInEasing))
                    rotX.snapTo(goalX)
                }
                launch {
                    rotY.animateTo(startY + deltaY, tween(1220, easing = FastOutSlowInEasing))
                    rotY.snapTo(goalY)
                }
            }
            rotZ.snapTo(0f)
        } else if (!isExploding) {
            val (goalX, goalY) = targetAnglesForSide(targetSide)
            coroutineScope {
                launch { rotX.animateTo(goalX, tween(450, easing = FastOutSlowInEasing)) }
                launch { rotY.animateTo(goalY, tween(450, easing = FastOutSlowInEasing)) }
            }
        }
    }

    LaunchedEffect(isExploding) {
        if (isExploding) {
            explosionProgress.snapTo(0f)
            explosionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2650, easing = LinearEasing)
            )
        } else {
            explosionProgress.snapTo(0f)
        }
    }

    val burstParticles = remember {
        val r = Random(1337)
        List(56) { idx ->
            BurstParticle(
                angleRad = (idx / 56f) * (2f * PI.toFloat()) + (r.nextFloat() - 0.5f) * 0.25f,
                speedFactor = 0.55f + r.nextFloat() * 0.95f,
                sizeDp = if (idx % 3 == 0) 9f + r.nextFloat() * 9f else 2.6f + r.nextFloat() * 4.5f,
                isHeart = idx % 3 == 0,
                isGold = idx % 2 == 0,
                spinFactor = r.nextFloat() * 2f - 1f
            )
        }
    }

    val clickableModifier = if (onTap != null && !isExploding) {
        modifier
            .testTag("magic_dice_3d")
            .semantics {
                contentDescription = cdText
            }
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            )
    } else {
        modifier.semantics { contentDescription = cdText }
    }

    Box(
        modifier = clickableModifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val exp = explosionProgress.value
            val crackPhase = (exp / 0.44f).coerceIn(0f, 1f)
            val burstPhase = ((exp - 0.44f) / 0.56f).coerceIn(0f, 1f)

            // Halo dourado suave ao redor do dado
            val allLit = litSides.size >= 6
            val haloAlpha = when {
                isExploding && exp >= 0.44f -> (0.85f * (1f - burstPhase * 0.55f))
                isExploding -> 0.40f + crackPhase * 0.48f
                allLit -> 0.34f + pulse * 0.18f
                else -> 0.22f + pulse * 0.10f + litSides.size * 0.025f
            }
            val haloRadius = minDim * (0.48f + pulse * 0.05f + (if (isExploding) crackPhase * 0.15f + burstPhase * 0.42f else 0f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ChampagneGoldBright.copy(alpha = haloAlpha.coerceIn(0f, 0.9f)),
                        ChampagneGold.copy(alpha = (haloAlpha * 0.48f).coerceIn(0f, 0.55f)),
                        Color.Transparent
                    ),
                    center = center,
                    radius = haloRadius
                ),
                radius = haloRadius,
                center = center
            )

            // Tremor crescente durante a fase de rachadura (Lado 6)
            val shakeAmt = if (isExploding && exp < 0.45f) crackPhase * crackPhase * 12f * density else 0f
            val shakeX = if (shakeAmt > 0f) sin(exp * 165f) * shakeAmt else 0f
            val shakeY = if (shakeAmt > 0f) cos(exp * 140f) * shakeAmt * 0.7f else 0f
            val dieCenter = Offset(center.x + shakeX, center.y + shakeY)

            // Rotação final combinada
            val rx = if (isIdleSpinning && rollToken == 0 && !isExploding) {
                20f + sin(idleAngle * PI.toFloat() / 180f) * 14f
            } else {
                rotX.value
            }
            val ry = if (isIdleSpinning && rollToken == 0 && !isExploding) {
                idleAngle
            } else {
                rotY.value
            }
            val rz = if (isExploding && exp < 0.44f) {
                sin(exp * 120f) * crackPhase * 6f
            } else {
                rotZ.value
            }

            val cubeHalf = minDim * 0.255f * rollScale.value * (1f + crackPhase * 0.08f)
            val fov = minDim * 1.45f
            val lightDir = Vec3(-0.38f, -0.52f, 0.76f).normalized()

            // Projeta as 6 faces e ordena por profundidade (algoritmo do pintor)
            val projectedFaces = DIE_FACES.map { face ->
                val explosionOffset = if (burstPhase > 0f) {
                    face.normal * (burstPhase * burstPhase * 3.8f)
                } else {
                    Vec3(0f, 0f, 0f)
                }
                val spinExtra = if (burstPhase > 0f) burstPhase * 180f * (if (face.number % 2 == 0) 1f else -1f) else 0f

                val rotatedCenter = rotateVec(face.center + explosionOffset, rx + spinExtra * 0.4f, ry + spinExtra * 0.5f, rz)
                val rotatedNormal = rotateVec(face.normal, rx + spinExtra * 0.4f, ry + spinExtra * 0.5f, rz).normalized()
                val rotatedU = rotateVec(face.uAxis, rx + spinExtra * 0.4f, ry + spinExtra * 0.5f, rz)
                val rotatedV = rotateVec(face.vAxis, rx + spinExtra * 0.4f, ry + spinExtra * 0.5f, rz)

                Triple(face, rotatedCenter, Triple(rotatedNormal, rotatedU, rotatedV))
            }.sortedBy { it.second.z }

            val faceAlpha = (1f - burstPhase * 1.15f).coerceIn(0f, 1f)

            projectedFaces.forEach { (face, rCenter, axes) ->
                val (rNormal, rU, rV) = axes
                // Descarta faces completamente de costas quando não explodiu
                if (burstPhase == 0f && rNormal.z < -0.05f) return@forEach
                if (faceAlpha <= 0.02f) return@forEach

                val isLit = face.number in litSides || allLit
                val light = ((rNormal.dot(lightDir) + 1f) * 0.5f).coerceIn(0f, 1f)

                fun projectPoint(u: Float, v: Float): Offset {
                    val world = rCenter + rU * u + rV * v
                    val zDist = (fov - world.z * cubeHalf).coerceAtLeast(minDim * 0.35f)
                    val factor = fov / zDist
                    return Offset(
                        dieCenter.x + world.x * cubeHalf * factor,
                        dieCenter.y + world.y * cubeHalf * factor
                    )
                }

                // Desenha polígono da face com chanfro arredondado simulado (8 pontos suaves)
                val chamfer = 0.86f
                val cornerPoints = listOf(
                    projectPoint(-chamfer, -1f),
                    projectPoint(chamfer, -1f),
                    projectPoint(1f, -chamfer),
                    projectPoint(1f, chamfer),
                    projectPoint(chamfer, 1f),
                    projectPoint(-chamfer, 1f),
                    projectPoint(-1f, chamfer),
                    projectPoint(-1f, -chamfer)
                )

                val facePath = Path().apply {
                    moveTo(cornerPoints[0].x, cornerPoints[0].y)
                    for (i in 1 until cornerPoints.size) {
                        lineTo(cornerPoints[i].x, cornerPoints[i].y)
                    }
                    close()
                }

                val baseColor = if (isLit) {
                    lerp(ChampagneGoldDeep, ChampagneGoldBright, light * 0.88f)
                } else {
                    lerp(VelvetWine, VelvetCardElevated, light * 0.9f)
                }
                val edgeHighlight = if (isLit) {
                    ChampagneGoldBright
                } else {
                    lerp(AntiqueBronze, ChampagneGold, 0.35f + light * 0.6f)
                }

                val topLeft = projectPoint(-1f, -1f)
                val bottomRight = projectPoint(1f, 1f)

                drawPath(
                    path = facePath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            lerp(baseColor, ChampagneGoldBright, if (isLit) 0.35f else 0.14f).copy(alpha = faceAlpha),
                            baseColor.copy(alpha = faceAlpha),
                            lerp(baseColor, VelvetNight, if (isLit) 0.18f else 0.35f).copy(alpha = faceAlpha)
                        ),
                        start = topLeft,
                        end = bottomRight
                    )
                )

                // Borda dourada chanfrada
                drawPath(
                    path = facePath,
                    color = edgeHighlight.copy(alpha = (if (isLit) 0.95f else 0.72f) * faceAlpha),
                    style = Stroke(width = (if (isLit) 2.6f else 1.8f) * density)
                )

                // Moldura interna sutil de joia
                val innerPoints = listOf(
                    projectPoint(-0.78f, -0.78f),
                    projectPoint(0.78f, -0.78f),
                    projectPoint(0.78f, 0.78f),
                    projectPoint(-0.78f, 0.78f)
                )
                val innerPath = Path().apply {
                    moveTo(innerPoints[0].x, innerPoints[0].y)
                    lineTo(innerPoints[1].x, innerPoints[1].y)
                    lineTo(innerPoints[2].x, innerPoints[2].y)
                    lineTo(innerPoints[3].x, innerPoints[3].y)
                    close()
                }
                drawPath(
                    path = innerPath,
                    color = (if (isLit) WarmIvory else ChampagneGold).copy(alpha = 0.25f * faceAlpha),
                    style = Stroke(width = 1.0f * density)
                )

                // Pips (pontos do dado) — no lado 1 desenhamos um coração dourado especial!
                val pipScale = (0.145f * cubeHalf * (fov / (fov - rCenter.z * cubeHalf).coerceAtLeast(minDim * 0.35f)))
                face.pips.forEach { (pu, pv) ->
                    val pipCenter = projectPoint(pu, pv)
                    if (face.number == 1) {
                        val heartColor = if (isLit) VelvetWine.copy(alpha = faceAlpha) else ChampagneGoldBright.copy(alpha = faceAlpha)
                        drawMiniHeart(
                            center = pipCenter,
                            size = pipScale * 2.15f,
                            color = heartColor
                        )
                        drawMiniHeart(
                            center = Offset(pipCenter.x - pipScale * 0.12f, pipCenter.y - pipScale * 0.12f),
                            size = pipScale * 0.8f,
                            color = WarmIvory.copy(alpha = 0.25f * faceAlpha)
                        )
                    } else {
                        val pipFill = if (isLit) VelvetNight.copy(alpha = 0.88f * faceAlpha) else ChampagneGoldBright.copy(alpha = faceAlpha)
                        val pipRing = if (isLit) WarmIvory.copy(alpha = 0.35f * faceAlpha) else AntiqueBronze.copy(alpha = 0.4f * faceAlpha)
                        drawCircle(
                            color = pipRing,
                            radius = pipScale * 1.15f,
                            center = pipCenter
                        )
                        drawCircle(
                            color = pipFill,
                            radius = pipScale * 0.92f,
                            center = pipCenter
                        )
                    }
                }

                // Rachaduras douradas brilhantes no Lado 6 antes de explodir
                if (isExploding && crackPhase > 0.1f && burstPhase < 0.3f) {
                    val crackAlpha = (crackPhase * (1f - burstPhase * 3.2f)).coerceIn(0f, 1f)
                    val pCenter = projectPoint(0f, 0f)
                    val cracks = listOf(
                        listOf(pCenter, projectPoint(-0.35f, -0.45f), projectPoint(-0.88f, -0.82f)),
                        listOf(pCenter, projectPoint(0.28f, -0.35f), projectPoint(0.9f, -0.4f)),
                        listOf(pCenter, projectPoint(0.18f, 0.42f), projectPoint(0.55f, 0.92f)),
                        listOf(pCenter, projectPoint(-0.48f, 0.3f), projectPoint(-0.92f, 0.58f))
                    )
                    cracks.forEach { seg ->
                        val cPath = Path().apply {
                            moveTo(seg[0].x, seg[0].y)
                            for (i in 1 until seg.size) lineTo(seg[i].x, seg[i].y)
                        }
                        drawPath(
                            path = cPath,
                            color = WarmIvory.copy(alpha = crackAlpha),
                            style = Stroke(width = (1.5f + crackPhase * 2.5f) * density, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // Clarão e chuva mágica de corações/partículas na explosão final
            if (isExploding && burstPhase > 0f) {
                val flashAlpha = ((1f - burstPhase * 1.45f) * 0.95f).coerceIn(0f, 0.95f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WarmIvory.copy(alpha = flashAlpha),
                            ChampagneGoldBright.copy(alpha = flashAlpha * 0.6f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = minDim * (0.2f + burstPhase * 1.15f)
                    ),
                    radius = minDim * (0.2f + burstPhase * 1.15f),
                    center = center
                )

                burstParticles.forEach { bp ->
                    val dist = minDim * (0.06f + burstPhase * 0.85f * bp.speedFactor)
                    val angle = bp.angleRad + burstPhase * 0.35f * bp.spinFactor
                    val px = center.x + cos(angle) * dist
                    val py = center.y + sin(angle) * dist - (burstPhase * burstPhase * 22f * density)
                    val pAlpha = (1f - burstPhase * 0.9f).coerceIn(0f, 1f)
                    val pColor = if (bp.isGold) {
                        ChampagneGoldBright.copy(alpha = pAlpha)
                    } else {
                        RoseBlush.copy(alpha = pAlpha)
                    }
                    if (bp.isHeart) {
                        drawMiniHeart(
                            center = Offset(px, py),
                            size = bp.sizeDp * density * (0.7f + (1f - burstPhase) * 0.5f),
                            color = pColor
                        )
                    } else {
                        drawCircle(
                            color = pColor,
                            radius = bp.sizeDp * density,
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }
    }
}
