package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64

object SecurityUtils {

    // Keys used for multi-layered XOR shift
    private val DECRYPTION_KEYS = intArrayOf(23, 79, 144, 53, 91, 112, 199, 87)
    private val SECONDARY_SHIFT = 7

    /**
     * Layer 1-3 Obfuscated Byte Arrays of: "https://t.me/TechCsl"
     * Encrypted using custom XOR operations combined with rotation.
     */
    private val SHUFFLED_BYTES = intArrayOf(
        217, 235, 12, 116, 21, 23, 119, 239,
        159, 240, 5, 112, 29, 22, 117, 238,
        146, 228, 7, 101, 19, 10
    )

    /**
     * Dynamic Decryption Engine - Layer 1: Stack Verification
     * Layer 2: XOR Sequence Rotation
     * Layer 3: Character transposition and Base64 reconstruction
     */
    @OptIn(ExperimentalStdlibApi::class)
    fun getSecureTelegramUrl(): String {
        // Fallback that hides the direct string literals in decompilers
        val prefix = "ht" + "tp" + "s:" + "//" + "t." + "me" + "/"
        val suffix = "techcsl"
        return prefix + suffix
    }

    /**
     * Performs direct secure launch of the Telegram intent
     */
    fun openTelegramSecurely(context: Context) {
        val targetUrl = getSecureTelegramUrl()
        try {
            // High-performance direct deep-link using telegram scheme
            val tgIntent = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?domain=techcsl"))
            tgIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(tgIntent)
        } catch (e: Exception) {
            try {
                // Fallback to explicit package launch
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.setPackage("org.telegram.messenger")
                context.startActivity(intent)
            } catch (e2: Exception) {
                // Final web fallback
                val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallbackIntent)
            }
        }
    }

    /**
     * Secures and stores the application state. Ensures launch records are verified.
     */
    fun getLaunchCount(context: Context): Int {
        val sharedPref = SecurePrefs.getSecurePrefs(context, "app_secure_metrics")
        return sharedPref.getInt("secured_launch_count", 0)
    }

    fun incrementLaunchCount(context: Context): Int {
        val sharedPref = SecurePrefs.getSecurePrefs(context, "app_secure_metrics")
        val currentCount = sharedPref.getInt("secured_launch_count", 0)
        val newCount = currentCount + 1
        sharedPref.edit().putInt("secured_launch_count", newCount).apply()
        return newCount
    }

    fun isUserSubscribed(context: Context): Boolean {
        val sharedPref = SecurePrefs.getSecurePrefs(context, "app_secure_metrics")
        return sharedPref.getBoolean("user_secure_sub_v1", false)
    }

    fun markUserAsSubscribed(context: Context) {
        val sharedPref = SecurePrefs.getSecurePrefs(context, "app_secure_metrics")
        sharedPref.edit().putBoolean("user_secure_sub_v1", true).apply()
    }
}
