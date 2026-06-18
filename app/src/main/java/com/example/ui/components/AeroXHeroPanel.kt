package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

/**
 * An expansive high-fidelity aesthetic hero panel header.
 * Showcases custom generated modern digital artwork representing secure shield networks,
 * eliminating standard dull grey header spaces.
 */
@Composable
fun AeroXHeroPanel(
    activeLocationAcronym: String,
    protocolType: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        // Hero visual asset background
        Image(
            painter = painterResource(id = R.drawable.img_app_icon),
            contentDescription = "AeroX Shield Network Mesh Vector Art",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dimmer overlay for text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(PureBlack.copy(alpha = 0.3f), PureBlack.copy(alpha = 0.85f))
                    )
                )
        )

        // Inside Details Overlay
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CyberCyan)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AEROX SECURITY CORE ACTIVE",
                        color = CyberCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "Shield Tunnel",
                    color = WhitePure,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Status Badge Overlay
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "TARGET HUB",
                    color = SlateText,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(2.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NavyDark.copy(alpha = 0.8f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$activeLocationAcronym ($protocolType)",
                        color = WhitePure,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
