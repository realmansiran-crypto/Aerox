package com.example.core

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * AeroX VPN system-wide traffic intercept service (TUN mode router).
 * Configures split tunneling or global redirect routes in Android.
 */
class AeroXVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    companion object {
        private const val TAG = "AeroXVpnService"

        private val _connectionState = MutableStateFlow(VpnState.DISCONNECTED)
        val connectionState = _connectionState.asStateFlow()

        private val _currentProfileName = MutableStateFlow<String?>(null)
        val currentProfileName = _currentProfileName.asStateFlow()

        // Shared controls
        var activeServerAddress: String = ""
        var activeServerPort: Int = 1080
        var activeServerProtocol: String = "VLESS"
    }

    enum class VpnState {
        DISCONNECTED,
        CONNECTING,
        CONNECTED
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == "STOP") {
            stopVpn()
            return START_NOT_STICKY
        }

        val profileName = intent?.getStringExtra("PROFILE_NAME") ?: "Active Tunnel"
        val serverAddr = intent?.getStringExtra("SERVER_ADDR") ?: ""
        val serverPort = intent?.getIntExtra("SERVER_PORT", 1080) ?: 1080
        val serverProtocol = intent?.getStringExtra("SERVER_PROTOCOL") ?: "VLESS"
        val configJson = intent?.getStringExtra("CONFIG_JSON") ?: ""

        startVpn(profileName, serverAddr, serverPort, serverProtocol, configJson)

        return START_STICKY
    }

    private fun startVpn(
        profileName: String,
        address: String,
        port: Int,
        protocol: String,
        configJson: String
    ) {
        _connectionState.value = VpnState.CONNECTING
        _currentProfileName.value = profileName
        activeServerAddress = address
        activeServerPort = port
        activeServerProtocol = protocol

        serviceScope.launch {
            try {
                // Configure TUN interface device
                val builder = Builder()
                    .setSession("AeroX VPN Tunnel")
                    .addAddress("10.0.0.2", 24)
                    .addRoute("0.0.0.0", 0) // System-wide global redirection (TUN Mode)
                    .addDnsServer("1.1.1.1")
                    .addDnsServer("8.8.8.8")
                    .setMtu(1500)

                // Split tunneling capability support if targeted
                // e.g. builder.addAllowedApplication("com.example")

                // Precompiled static Go back-end execution
                XrayGoClient.startXray(configJson)

                vpnInterface = builder.establish()

                Log.i(TAG, "TUN interface established successfully. System routing now focused to Xray socket outbound.")
                _connectionState.value = VpnState.CONNECTED
            } catch (e: Exception) {
                Log.e(TAG, "Failed establishing system VPN Tunnel device: ${e.message}")
                stopVpn()
            }
        }
    }

    private fun stopVpn() {
        Log.i(TAG, "Tearing down system VPN interface and Xray processes")
        _connectionState.value = VpnState.DISCONNECTED
        _currentProfileName.value = null

        serviceScope.launch {
            XrayGoClient.stopXray()
            try {
                vpnInterface?.close()
                vpnInterface = null
            } catch (e: Exception) {
                Log.w(TAG, "Exception closing descriptor: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }
}
