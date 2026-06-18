package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.XrayGoClient
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.VpnViewModel

/**
 * Modern Connection Dashboard screen for AeroX VPN.
 * Focuses on high fidelity visual components, real-time feedback loops, AMOLED pitch black background
 * and precise control menus.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: VpnViewModel,
    modifier: Modifier = Modifier
) {
    val profiles by viewModel.profiles.collectAsState()
    val selectedNode by viewModel.selectedProfile.collectAsState()
    val vpnState by viewModel.vpnState.collectAsState()

    val dlSpeed by viewModel.downloadSpeed.collectAsState()
    val ulSpeed by viewModel.uploadSpeed.collectAsState()

    val importStatus by viewModel.importStatus.collectAsState()

    var showSpoofDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "AEROX SECURITY CORE",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.4.sp,
                            color = CyberCyan
                        )
                        Text(
                            text = XrayGoClient.getVersion(),
                            fontSize = 9.sp,
                            color = SlateText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                actions = {
                    // Update Pings
                    IconButton(onClick = { viewModel.pingAllProfiles() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Trigger TCP handshake diagnostic",
                            tint = CyberCyan
                        )
                    }

                    // DPI spoof parameters modifier toggle
                    IconButton(onClick = { showSpoofDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Modify spoof rules",
                            tint = CyberPurple
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = NavyDark
                )
            )
        },
        containerColor = NavyDark,
        modifier = modifier.fillMaxSize().testTag("dashboard_root")
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Feature illustration banner
                item {
                    AeroXHeroPanel(
                        activeLocationAcronym = selectedNode?.countryCode ?: "N/A",
                        protocolType = selectedNode?.protocol ?: "N/A"
                    )
                }

                // Core Huge connection state button
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlowConnectionButton(
                            state = vpnState,
                            onClick = { viewModel.toggleVpn() }
                        )
                    }
                }

                // Real-time speed metrics curved vector graphs
                item {
                    SpeedGraphMetric(
                        downloadMs = dlSpeed,
                        uploadMs = ulSpeed
                    )
                }

                // Subscription importer
                item {
                    UriImportSection(
                        importStatus = importStatus,
                        onImport = { viewModel.importConfigFromText(it) },
                        onClearStatus = { viewModel.clearImportStatus() }
                    )
                }

                // Node configuration profile lists
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AEROX SHIELD CHANNELS (${profiles.size})",
                            color = CyberCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.3.sp
                        )

                        Text(
                            text = "Color-coded Latency",
                            color = SlateText,
                            fontSize = 10.sp
                        )
                    }
                }

                items(profiles, key = { it.id }) { node ->
                    ProfileCardItem(
                        profile = node,
                        isSelected = selectedNode?.id == node.id,
                        onSelect = { viewModel.selectProfile(node) },
                        onDelete = { viewModel.deleteProfile(node) }
                    )
                }

                // Bottom safety buffer
                item {
                    Spacer(modifier = Modifier.height(26.dp))
                }
            }

            // Overlay modal Dialog for DPI rstaspoof controls
            if (showSpoofDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PureBlack.copy(alpha = 0.75f))
                        .clickable { showSpoofDialog = false }
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RstaSpoofConfigDialog(
                        prefs = viewModel.spoofPrefs,
                        onDismiss = { showSpoofDialog = false },
                        modifier = Modifier.clickable(enabled = false) {}
                    )
                }
            }
        }
    }
}
