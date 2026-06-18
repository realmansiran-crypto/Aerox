package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AeroXVpnService.VpnState
import com.example.ui.theme.*

/**
 * A beautiful, massive futuristic connection button with multiple radial gradient rings,
 * dynamic keyframe expanding ripples, custom symbols, and glowing connection overlays.
 * Aligns perfectly with the "Sleek Interface" top design guidelines.
 */
@Composable
fun GlowConnectionButton(
    state: VpnState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarRipple")

    // Ripple expansion pulse logic
    val rippleRadius1 by infiniteTransition.animateFloat(
        initialValue = 100f,
        targetValue = 260f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Radius1"
    )

    val rippleAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Alpha1"
    )

    // Inner breathing scale for interactive states
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreathingScale"
    )

    // Sleek Interface Color mapping: Gradient from royal purple to pastel lavender
    val activeGradient = Brush.linearGradient(
        colors = listOf(CyberPurple, CyberCyan)
    )
    val inactiveGradient = Brush.linearGradient(
        colors = listOf(NavyDark, NavyLight)
    )

    val currentGradient = if (state != VpnState.DISCONNECTED) activeGradient else inactiveGradient
    val coreGlowColor = if (state != VpnState.DISCONNECTED) CyberCyan else SlateText

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(280.dp)
            .testTag("connection_button_layout")
    ) {
        // Ambient Glow / Pulse
        if (state != VpnState.DISCONNECTED) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = CyberCyan.copy(alpha = rippleAlpha1 * 0.35f),
                    radius = rippleRadius1,
                    style = Stroke(width = 4.dp.toPx())
                )
            }
        }

        // Heavy dark outer ring: representing bg-[#1C1B1F] border-4 border-[#313033]
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(210.dp)
                .scale(if (state != VpnState.DISCONNECTED) breathScale else 1f)
                .clip(CircleShape)
                .background(NavyCard)
                .border(4.dp, TranslucentWhite, CircleShape)
                .clickable { onClick() }
                .testTag("submit_button")
        ) {
            // Gradient Core: w-40 h-40 bg-gradient-to-tr from-[#381E72] to-[#D0BCFF]
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(175.dp)
                    .clip(CircleShape)
                    .background(currentGradient)
            ) {
                // Overlay for dark aesthetic contrast inside gradient core
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(135.dp)
                        .clip(CircleShape)
                        .background(NavyCard.copy(alpha = 0.88f))
                ) {
                    // Central state indicators symbols / labels
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Glow Dot
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state == VpnState.CONNECTED) CyberCyan else if (state == VpnState.CONNECTING) SignalOrange else SlateText
                                )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = when (state) {
                                VpnState.CONNECTED -> "CONNECTED"
                                VpnState.CONNECTING -> "TUNNELING"
                                VpnState.DISCONNECTED -> "ENGAGE"
                            },
                            color = WhitePure,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.8.sp
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = when (state) {
                                VpnState.CONNECTED -> "Secure tunnel active"
                                VpnState.CONNECTING -> "Handshaking..."
                                VpnState.DISCONNECTED -> "Tap to initiate shield"
                            },
                            color = SlateText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
