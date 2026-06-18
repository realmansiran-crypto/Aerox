package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "proxy_profiles")
data class ProxyProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val protocol: String, // VLESS, VMess, Shadowsocks, Trojan, TUIC, Hysteria2
    val address: String,
    val port: Int,
    val secret: String, // UUID, password, or key
    val sni: String = "",
    val path: String = "",
    val host: String = "",
    val tls: Boolean = true,
    val allowInsecure: Boolean = false,
    val ping: Int = -1, // in milliseconds
    val countryCode: String = "US", // US, DE, JP, SG, GB, FR, etc.
    val isReality: Boolean = false,
    val publicKey: String = "",
    val shortId: String = "",
    val isFragmentEnabled: Boolean = false,
    val isMuxEnabled: Boolean = false
) : Serializable
