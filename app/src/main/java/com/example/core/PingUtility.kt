package com.example.core

import android.content.Context
import android.os.SystemClock
import android.util.Log
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket

object PingUtility {
    private const val TAG = "PingUtility"

    /**
     * Conducts a TCP handshake ping to test server connection latency.
     */
    suspend fun tcpPing(host: String, port: Int, timeoutMs: Int = 2000): Int {
        var socket: Socket? = null
        val startTime = SystemClock.elapsedRealtime()
        return try {
            socket = Socket()
            socket.connect(InetSocketAddress(host, port), timeoutMs)
            val elapsed = (SystemClock.elapsedRealtime() - startTime).toInt()
            elapsed
        } catch (e: Exception) {
            Log.w(TAG, "Ping failed for $host:$port - ${e.message}")
            -1
        } finally {
            try {
                socket?.close()
            } catch (e: IOException) {
                // Ignore close error
            }
        }
    }
}
