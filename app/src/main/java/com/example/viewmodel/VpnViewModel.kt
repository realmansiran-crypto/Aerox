package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AeroXVpnService
import com.example.core.PingUtility
import com.example.core.SpoofPreferences
import com.example.core.XrayGoClient
import com.example.data.AppDatabase
import com.example.data.ProxyProfile
import com.example.data.ProxyProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VpnViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProxyProfileRepository
    val spoofPrefs = SpoofPreferences(application)

    // Flow from Room for available nodes
    val profiles: StateFlow<List<ProxyProfile>>

    private val _selectedProfile = MutableStateFlow<ProxyProfile?>(null)
    val selectedProfile = _selectedProfile.asStateFlow()

    // Observe active tunnel state directly from VpnService Flows
    val vpnState: StateFlow<AeroXVpnService.VpnState> = AeroXVpnService.connectionState
    val currentProfileName: StateFlow<String?> = AeroXVpnService.currentProfileName

    // Live traffic speeds (mocking a dynamic hardware listener output or xray API dump)
    private val _downloadSpeed = MutableStateFlow(0f)
    val downloadSpeed = _downloadSpeed.asStateFlow()

    private val _uploadSpeed = MutableStateFlow(0f)
    val uploadSpeed = _uploadSpeed.asStateFlow()

    // Subscriptions logic
    private val _importStatus = MutableStateFlow("")
    val importStatus = _importStatus.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.proxyProfileDao()
        repository = ProxyProfileRepository(dao)

        profiles = repository.allProfiles
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Seed some default stunning world nodes if database content is empty
        viewModelScope.launch {
            profiles.collectLatest { list ->
                if (list.isEmpty()) {
                    seedDefaultProfiles()
                } else if (_selectedProfile.value == null) {
                    _selectedProfile.value = list.first()
                }
            }
        }

        // Mock Real-time traffic speed variations
        viewModelScope.launch {
            while (true) {
                if (vpnState.value == AeroXVpnService.VpnState.CONNECTED) {
                    // Simulating actual data variations
                    _downloadSpeed.value = (15..95).random() + (0..9).random() / 10f
                    _uploadSpeed.value = (3..25).random() + (0..9).random() / 10f
                } else {
                    _downloadSpeed.value = 0f
                    _uploadSpeed.value = 0f
                }
                kotlinx.coroutines.delay(1500)
            }
        }
    }

    private suspend fun seedDefaultProfiles() {
        val defaultNodes = listOf(
            ProxyProfile(
                name = "Tokyo Ultra Flight",
                protocol = "VLESS",
                address = "jp-tokyo.aeroxvpn.link",
                port = 443,
                secret = "3e2849fb-e018-472d-94cb-fa7c6e08c69f",
                sni = "cloud-jp.sony.com",
                countryCode = "JP",
                isReality = true,
                publicKey = "pY3uU8Xn9Z4bMcTjVfKqWrLsNvPyBxZtW8mPz9pX2yQ="
            ),
            ProxyProfile(
                name = "Silicon Valley Prime",
                protocol = "VMess",
                address = "us-sfo.aeroxvpn.link",
                port = 8080,
                secret = "90a3c20c-c6f3-4df4-a400-d29b1b6819ff",
                sni = "images.google.com",
                countryCode = "US"
            ),
            ProxyProfile(
                name = "Frankfurt Reality Core",
                protocol = "Trojan",
                address = "de-fra.aeroxvpn.link",
                port = 443,
                secret = "germanySecretPass123",
                sni = "de.wikipedia.org",
                countryCode = "DE"
            ),
            ProxyProfile(
                name = "Singapore Light Tunnel",
                protocol = "Shadowsocks",
                address = "sg-node.aeroxvpn.link",
                port = 10022,
                secret = "ae256-gcm:passWordSample",
                countryCode = "SG"
            )
        )
        for (node in defaultNodes) {
            repository.insertProfile(node)
        }
    }

    fun selectProfile(profile: ProxyProfile) {
        _selectedProfile.value = profile
    }

    fun toggleVpn() {
        val context = getApplication<Application>()
        if (vpnState.value == AeroXVpnService.VpnState.CONNECTED) {
            // STOP active system service
            val stopIntent = Intent(context, AeroXVpnService::class.java).apply {
                action = "STOP"
            }
            context.startService(stopIntent)
        } else if (vpnState.value == AeroXVpnService.VpnState.DISCONNECTED) {
            val active = selectedProfile.value ?: return

            // Formulate configuration JSON strings dynamically
            val configJson = XrayGoClient.buildConfigurationJson(
                serverAddress = active.address,
                serverPort = active.port,
                userIdOrPassword = active.secret,
                protocol = active.protocol,
                sni = active.sni,
                path = active.path,
                host = active.host,
                tls = active.tls,
                fragmentEnabled = active.isFragmentEnabled || spoofPrefs.isSpoofEnabled,
                muxEnabled = active.isMuxEnabled,
                isReality = active.isReality,
                publicKey = active.publicKey
            )

            // START vpn service with setup configurations
            val startIntent = Intent(context, AeroXVpnService::class.java).apply {
                putExtra("PROFILE_NAME", active.name)
                putExtra("SERVER_ADDR", active.address)
                putExtra("SERVER_PORT", active.port)
                putExtra("SERVER_PROTOCOL", active.protocol)
                putExtra("CONFIG_JSON", configJson)
            }
            context.startService(startIntent)
        }
    }

    /**
     * Conducts color-coded latencies ping triggers asynchronously on profiles lists.
     */
    fun pingAllProfiles() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = profiles.value
            for (node in list) {
                val pingVal = PingUtility.tcpPing(node.address, node.port)
                repository.updatePing(node.id, pingVal)
            }
        }
    }

    fun importConfigFromText(configText: String) {
        viewModelScope.launch {
            try {
                if (configText.isBlank()) {
                    _importStatus.value = "Input string is empty"
                    return@launch
                }

                // Simple URI Parser to demonstrate parsing links (e.g. vless://uuid@host:port?sni=x#name)
                if (configText.startsWith("vless://") || configText.startsWith("vmess://") || configText.startsWith("ss://") || configText.startsWith("trojan://")) {
                    val parsed = parseUriLink(configText)
                    if (parsed != null) {
                        repository.insertProfile(parsed)
                        _importStatus.value = "Successfully imported configuration link!"
                    } else {
                        _importStatus.value = "Failed parsing protocol URI format"
                    }
                } else {
                    _importStatus.value = "Invalid configuration format (link not recognized)"
                }
            } catch (e: Exception) {
                _importStatus.value = "Error: ${e.message}"
            }
        }
    }

    private fun parseUriLink(uri: String): ProxyProfile? {
        return try {
            val schemeSplit = uri.split("://")
            val protocol = schemeSplit[0].uppercase()
            val remaining = schemeSplit[1]

            // vless://secret@address:port?sni=x&reality=1#name
            val nameSplit = remaining.split("#")
            val pName = if (nameSplit.size > 1) nameSplit[1].replace("%20", " ") else "$protocol Imported Node"
            val coreConfig = nameSplit[0]

            val paramSplit = coreConfig.split("?")
            val authHost = paramSplit[0]
            val params = if (paramSplit.size > 1) paramSplit[1] else ""

            val atSplit = authHost.split("@")
            val secret = atSplit[0]
            val hostPort = atSplit[1]

            val colonSplit = hostPort.split(":")
            val address = colonSplit[0]
            val port = colonSplit[1].toInt()

            var sni = ""
            var isReality = false

            if (params.isNotEmpty()) {
                val kvPairs = params.split("&")
                for (kv in kvPairs) {
                    val pair = kv.split("=")
                    if (pair.size == 2) {
                        when (pair[0].lowercase()) {
                            "sni" -> sni = pair[1]
                            "reality" -> isReality = pair[1] == "1" || pair[1] == "true"
                        }
                    }
                }
            }

            ProxyProfile(
                name = pName,
                protocol = protocol,
                address = address,
                port = port,
                secret = secret,
                sni = sni,
                isReality = isReality,
                countryCode = if (address.contains(".jp")) "JP" else if (address.contains(".us")) "US" else "DE"
            )
        } catch (e: Exception) {
            null
        }
    }

    fun deleteProfile(profile: ProxyProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            if (selectedProfile.value?.id == profile.id) {
                _selectedProfile.value = profiles.value.firstOrNull { it.id != profile.id }
            }
        }
    }

    fun clearImportStatus() {
        _importStatus.value = ""
    }
}
