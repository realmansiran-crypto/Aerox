package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.SpoofPreferences
import com.example.ui.theme.*

/**
 * Aesthetic popup container representing the settings section for "DPI Circumvention / rstaspoof Mode" Settings
 */
@Composable
fun RstaSpoofConfigDialog(
    prefs: SpoofPreferences,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEnabled by remember { mutableStateOf(prefs.isSpoofEnabled) }
    var spoofMode by remember { mutableStateOf(prefs.sniSpoofMode) }
    var fakeSni by remember { mutableStateOf(prefs.customFakeSni) }
    var fragSize by remember { mutableStateOf(prefs.fragmentationSize.toString()) }
    var fragDelay by remember { mutableStateOf(prefs.fragmentDelayMs.toString()) }
    var parentNoise by remember { mutableStateOf(prefs.sendZeroNoisePackets) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = NavyCard,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .border(1.dp, TranslucentWhite, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "DPI BYPASS / rstaspoof",
                    color = CyberCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp
                )
                
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Dismiss options",
                        tint = SlateText
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Manipulates outgoing TLS Client Hello sequences to evade DPI scanning blocks before Xray outbox triggers.",
                color = SlateText,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Global Bypass Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyLight)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable rstaspoof core", color = WhitePure, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Perform tactical TLS fragments & SNI wraps", color = SlateText, fontSize = 10.sp)
                }
                Switch(
                    checked = isEnabled,
                    onCheckedChange = {
                        isEnabled = it
                        prefs.isSpoofEnabled = it
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberCyan,
                        checkedTrackColor = CyberCyan.copy(alpha = 0.3f),
                        uncheckedThumbColor = SlateText,
                        uncheckedTrackColor = NavyDark
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(visible = isEnabled) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Spoof target selector (RANDOM vs CUSTOM)
                    Text("SNI Target selection", color = WhitePure, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("RANDOM", "CUSTOM").forEach { mode ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (spoofMode == mode) CyberPurple else NavyLight)
                                    .clickable {
                                        spoofMode = mode
                                        prefs.sniSpoofMode = mode
                                    }
                            ) {
                                Text(mode, color = WhitePure, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (spoofMode == "CUSTOM") {
                        OutlinedTextField(
                            value = fakeSni,
                            onValueChange = {
                                fakeSni = it
                                prefs.customFakeSni = it
                            },
                            label = { Text("Fake SNI domain target") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = WhitePure,
                                unfocusedTextColor = SlateText,
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = TranslucentWhite
                            ),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = fragSize,
                            onValueChange = {
                                fragSize = it
                                it.toIntOrNull()?.let { size -> prefs.fragmentationSize = size }
                            },
                            label = { Text("Frag Chunk Size (B)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = WhitePure,
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = TranslucentWhite
                            )
                        )

                        OutlinedTextField(
                            value = fragDelay,
                            onValueChange = {
                                fragDelay = it
                                it.toIntOrNull()?.let { delay -> prefs.fragmentDelayMs = delay }
                            },
                            label = { Text("Frag delay (ms)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = WhitePure,
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = TranslucentWhite
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NavyLight)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Inject dummy zero-noise", color = WhitePure, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Pushes tactical noise segments in between chunks", color = SlateText, fontSize = 10.sp)
                        }
                        Checkbox(
                            checked = parentNoise,
                            onCheckedChange = {
                                parentNoise = it
                                prefs.sendZeroNoisePackets = it
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = CyberPurple,
                                uncheckedColor = SlateText
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("APPLY DPI BYPASS SHIELD", color = PureBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}
