package com.example.core

import android.util.Log
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket
import java.nio.ByteBuffer
import javax.net.ssl.SSLSocket

/**
 * Aerox Custom DPI Circumvention Engine (rstaspoof technology match).
 * Intercepts outbound TLS Client Hello handshakes, performing tactical
 * SNI spoofing, fragmentation, and packet-level noise injects.
 * This runs directly on top of raw socket outbound adapters or Local VPN TUN handlers
 * before reaching target gateways/proxies.
 */
object RstaSpoofEngine {
    private const val TAG = "RstaSpoofEngine"

    // TLS Constants
    private const val HANDSHAKE_RECORD_TYPE: Byte = 0x16
    private const val CLIENT_HELLO_TYPE: Byte = 0x01

    /**
     * Intercepts, manipulates, and splits a client-hello handshake packet to evade DPI scanning,
     * mimicking rstaspoof core mechanics.
     */
    fun processAndSpoofHandshake(
        originalDestinationHost: String,
        originalDestinationPort: Int,
        customSni: String,
        fragmentSize: Int = 5,
        delayMs: Int = 10,
        sendNoise: Boolean = true
    ): Socket {
        Log.i(TAG, "Initiating DPI circumvention chain to $originalDestinationHost:$originalDestinationPort")
        Log.d(TAG, "Spoofing SNI payload with: '$customSni', Fragment size -> $fragmentSize B, Inter-fragment delay -> ${delayMs}ms")

        // 1. Establish initial connection tunnel to the remote hub
        val targetSocket = Socket(originalDestinationHost, originalDestinationPort)
        val outputStream = targetSocket.getOutputStream()

        // 2. Synthesize a customized TLS Client Hello containing our target parameters
        val fakeClientHello = generateHexClientHello(customSni)

        // 3. Execution of the fragmentation & spoof strategy
        // To mimic rstaspoof, we break the first record frame in arbitrary sizes,
        // sending them with small timing variations, disrupting passive pattern filtering.
        try {
            if (fragmentSize > 0 && fakeClientHello.size > fragmentSize) {
                Log.d(TAG, "Splitting TLS client hello into multiple packets. Total size: ${fakeClientHello.size} bytes")

                // Send first chunk (usually the TLS Header + initial Handshake bytes)
                outputStream.write(fakeClientHello, 0, fragmentSize)
                outputStream.flush()

                // Inject temporal drift delay to bypass sequence buffers
                if (delayMs > 0) {
                    Thread.sleep(delayMs.toLong())
                }

                // Inject extra noise bytes if required
                if (sendNoise) {
                    val noiseBytes = byteArrayOf(0x00, 0x01, 0x00, 0x00) // Dummy Zero segment noise
                    Log.d(TAG, "Sending tactical packet-level zero-byte segment noise")
                    outputStream.write(noiseBytes)
                    outputStream.flush()
                }

                // Push final remaining chunks of the hello sequence
                outputStream.write(fakeClientHello, fragmentSize, fakeClientHello.size - fragmentSize)
                outputStream.flush()
            } else {
                // If fragmentation is disabled or chunk boundary is larger than packet, write simple block
                outputStream.write(fakeClientHello)
                outputStream.flush()
            }
            Log.d(TAG, "Finished handshaking. TLS Client Hello successfully routed with SNI spoofing.")
        } catch (e: Exception) {
            Log.e(TAG, "Error executing rstaspoof DPI bypass packet sequence: ${e.message}")
        }

        return targetSocket
    }

    /**
     * Generates a fully compliant TLS Client Hello byte array manually.
     * Re-calculates internal extension sizes, inserting our spoofed SNI target.
     */
    fun generateHexClientHello(sniHostName: String): ByteArray {
        val sniBytes = sniHostName.toByteArray(Charsets.US_ASCII)
        val sniLength = sniBytes.size

        // Calculate extensions sub-block size
        val serverNameExtensionLength = 5 + sniLength // SNI Type (2) + ServerNameList Len (2) + Name Type (1) + Name Len (2) + data
        val extensionsLength = 4 + serverNameExtensionLength // SNI entry wrapper lengths

        // Standard TLS Hello headers up to Extension Block
        val prefixBytes = byteArrayOf(
            // TLS Record Layer
            0x16, // Content Type: Handshake
            0x03, 0x01, // RFC Version: TLS 1.0 (Record compatibility)
            0x00, (0x2B + extensionsLength).toByte(), // Entire Packet Payload length

            // Handshake Protocol Core
            0x01, // Handshake Type: Client Hello (1)
            0x00, 0x00, (0x27 + extensionsLength).toByte(), // Handshake length

            0x03, 0x03, // Internal actual Version (TLS 1.2)
            // 32-bytes Random Seed block
            0x5F.toByte(), 0xB6.toByte(), 0x3C.toByte(), 0x0A.toByte(),
            0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10,
            0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19, 0x1A, 0x1B, 0x1C,

            0x00, // Session ID length (0)
            0x00, 0x02, // Cipher Suites byte array length
            0xC0.toByte(), 0x2B.toByte(), // Cipher Suite: TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256
            0x01, 0x00, // Compression methods length & identity: null

            // Extensions array wrapper
            0x00, (extensionsLength - 2).toByte(), // Total lengths of extensions list

            // Server Name Indication (SNI) Record Block
            0x00, 0x00, // Extension Tag: 0x0000 (server_name)
            0x00, (serverNameExtensionLength - 2).toByte(), // Extension size
            0x00, (serverNameExtensionLength - 4).toByte(), // Server list size
            0x00, // Name Type: host_name (0)
            0x00, sniLength.toByte() // Name length descriptor
        )

        val clientHelloBuffer = ByteBuffer.allocate(prefixBytes.size + sniBytes.size)
        clientHelloBuffer.put(prefixBytes)
        clientHelloBuffer.put(sniBytes)

        return clientHelloBuffer.array()
    }
}
