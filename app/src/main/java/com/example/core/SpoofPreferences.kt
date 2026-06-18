package com.example.core

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists user configuration properties specifically for advanced DPI circumvention modes/rstaSpoof settings
 */
class SpoofPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("spoof_prefs", Context.MODE_PRIVATE)

    var isSpoofEnabled: Boolean
        get() = prefs.getBoolean("is_spoof_enabled", false)
        set(value) = prefs.edit().putBoolean("is_spoof_enabled", value).apply()

    var sniSpoofMode: String
        get() = prefs.getString("sni_spoof_mode", "RANDOM") ?: "RANDOM"
        set(value) = prefs.edit().putString("sni_spoof_mode", value).apply()

    var customFakeSni: String
        get() = prefs.getString("custom_fake_sni", "google.com") ?: "google.com"
        set(value) = prefs.edit().putString("custom_fake_sni", value).apply()

    var fragmentationSize: Int
        get() = prefs.getInt("frag_size", 5)
        set(value) = prefs.edit().putInt("frag_size", value).apply()

    var fragmentDelayMs: Int
        get() = prefs.getInt("frag_delay", 10)
        set(value) = prefs.edit().putInt("frag_delay", value).apply()

    var sendZeroNoisePackets: Boolean
        get() = prefs.getBoolean("send_zero_noise", true)
        set(value) = prefs.edit().putBoolean("send_zero_noise", value).apply()
}
