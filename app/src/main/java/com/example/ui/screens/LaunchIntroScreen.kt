package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TasleemTheme
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LaunchIntroOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeline = remember { Animatable(0f) }
    val emblemPop = remember { Animatable(0.25f) }
    val titleReveal = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "intro_hud")
    val outerOrbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_orbit"
    )
    val innerOrbitAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_orbit"
    )
    val scanLineFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )

    LaunchedEffect(Unit) {
        launch {
            emblemPop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.56f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            titleReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, delayMillis = 220, easing = FastOutSlowInEasing)
            )
        }
        timeline.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
        onFinished()
    }

    val progress = timeline.value.coerceIn(0f, 1f)
    val shockwaveOne = (progress * 1.45f).coerceIn(0f, 1f)
    val shockwaveTwo = ((progress - 0.18f) * 1.45f).coerceIn(0f, 1f)

    val bootStatusText = when {
        progress < 0.28f -> "INITIALIZING CYBER CORE..."
        progress < 0.58f -> "LOADING STUDY & CALC MATRIX..."
        progress < 0.85f -> "ARMING BIOMETRIC GATE..."
        else -> "SYSTEM ARMED // READY"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("launch_intro_overlay")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0B1F33),
                        ObsidianSurface,
                        ObsidianBg
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Full-bleed Cyber Grid, Radial Shockwaves & Particle Bursts
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.43f)
            val maxRadius = size.minDimension * 0.72f

            // Subtle tactical cyber grid
            val gridStep = 44.dp.toPx()
            val gridAlpha = (0.045f + 0.035f * titleReveal.value)
            var x = 0f
            while (x <= size.width) {
                drawLine(
                    color = ElectricCyan.copy(alpha = gridAlpha),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += gridStep
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(
                    color = ElectricCyan.copy(alpha = gridAlpha),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += gridStep
            }

            // Ambient radial energy aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = 0.24f * titleReveal.value),
                        NeonViolet.copy(alpha = 0.12f * titleReveal.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius * 0.85f
                ),
                radius = maxRadius * 0.85f,
                center = center
            )

            // Shockwave pulse ring 1
            if (shockwaveOne > 0f && shockwaveOne < 1f) {
                drawCircle(
                    color = ElectricCyan.copy(alpha = (1f - shockwaveOne) * 0.65f),
                    radius = maxRadius * (0.18f + shockwaveOne * 0.95f),
                    center = center,
                    style = Stroke(width = (4.dp.toPx()) * (1f - shockwaveOne * 0.6f))
                )
            }

            // Shockwave pulse ring 2
            if (shockwaveTwo > 0f && shockwaveTwo < 1f) {
                drawCircle(
                    color = CyberGold.copy(alpha = (1f - shockwaveTwo) * 0.55f),
                    radius = maxRadius * (0.16f + shockwaveTwo * 0.9f),
                    center = center,
                    style = Stroke(width = (3.dp.toPx()) * (1f - shockwaveTwo * 0.5f))
                )
            }

            // Symmetrical energy sparks radiating outward
            val sparkCount = 12
            val sparkOrbit = maxRadius * (0.28f + progress * 0.55f)
            val sparkAlpha = (1f - progress * 0.55f) * titleReveal.value
            for (i in 0 until sparkCount) {
                val angleRad = ((i * (360f / sparkCount)) + outerOrbitAngle * 0.35f) * (PI / 180.0)
                val sx = center.x + (cos(angleRad) * sparkOrbit).toFloat()
                val sy = center.y + (sin(angleRad) * sparkOrbit).toFloat()
                val sparkColor = when (i % 3) {
                    0 -> ElectricCyan
                    1 -> CyberGold
                    else -> NeonViolet
                }
                drawCircle(
                    color = sparkColor.copy(alpha = sparkAlpha.coerceIn(0f, 0.85f)),
                    radius = if (i % 2 == 0) 3.5.dp.toPx() else 2.2.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.7f))

            // Animated Cyber Orbital Emblem + Laser Scan Sweep
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(188.dp)
                    .scale(emblemPop.value)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerPad = 8.dp.toPx()
                    val outerSize = Size(size.width - outerPad * 2, size.height - outerPad * 2)
                    val outerTopLeft = Offset(outerPad, outerPad)

                    // Outer Cyan + Violet tactical arcs
                    drawArc(
                        color = ElectricCyan.copy(alpha = 0.9f),
                        startAngle = outerOrbitAngle,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = outerTopLeft,
                        size = outerSize,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = NeonViolet.copy(alpha = 0.85f),
                        startAngle = outerOrbitAngle + 180f,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = outerTopLeft,
                        size = outerSize,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Inner counter-rotating Gold arcs
                    val innerPad = 20.dp.toPx()
                    val innerSize = Size(size.width - innerPad * 2, size.height - innerPad * 2)
                    val innerTopLeft = Offset(innerPad, innerPad)
                    drawArc(
                        color = CyberGold.copy(alpha = 0.9f),
                        startAngle = innerOrbitAngle,
                        sweepAngle = 80f,
                        useCenter = false,
                        topLeft = innerTopLeft,
                        size = innerSize,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = NeonEmerald.copy(alpha = 0.8f),
                        startAngle = innerOrbitAngle + 180f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = innerTopLeft,
                        size = innerSize,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(ElectricCyan, CyberGold)),
                            shape = CircleShape
                        )
                        .background(ObsidianBg)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.tasleem_lock_emblem_1795965313162),
                        contentDescription = "StudyXTasleem cyber crest",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Holographic cyan laser scanline sweeping across emblem
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val scanY = size.height * scanLineFraction
                        val bandTop = (scanY - 14.dp.toPx()).coerceAtLeast(0f)
                        val bandHeight = 28.dp.toPx().coerceAtLeast(1f)
                        val bandBottom = (bandTop + bandHeight).coerceAtMost(size.height.coerceAtLeast(bandTop + 1f))
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ElectricCyan.copy(alpha = 0.55f),
                                    Color.Transparent
                                ),
                                startY = bandTop,
                                endY = bandBottom
                            ),
                            topLeft = Offset(0f, bandTop),
                            size = Size(size.width, (bandBottom - bandTop).coerceAtLeast(1f))
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.85f),
                            start = Offset(0f, scanY),
                            end = Offset(size.width, scanY),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Kinetic Title & "Made in Tasleem" Reveal
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = titleReveal.value
                    translationY = (1f - titleReveal.value) * 28f
                }
            ) {
                StatusPill(
                    text = stringResource(R.string.intro_badge),
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.intro_brand_title),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (1.5f + titleReveal.value * 1.5f).sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.intro_made_in).uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    ),
                    color = CyberGold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Cyber Boot Telemetry Progress Bar
            Column(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .alpha(titleReveal.value),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bootStatusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = ElectricCyan
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = NeonEmerald
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progress.coerceAtLeast(0.04f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(ElectricCyan, NeonEmerald, CyberGold)
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.intro_tap_skip),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f * titleReveal.value),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF07090F)
@Composable
private fun LaunchIntroPreview() {
    TasleemTheme {
        LaunchIntroOverlay(onFinished = {})
    }
}
