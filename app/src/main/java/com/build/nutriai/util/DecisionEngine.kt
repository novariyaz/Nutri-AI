package com.build.nutriai.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.build.nutriai.BuildConfig

/**
 * Brain of the Hybrid Intelligence System.
 * Decides when to use AI and when to fallback to local logic.
 */
object DecisionEngine {

    private var last429Time: Long = 0
    private const val LIMIT_COOLDOWN_MS = 60000 * 5 // 5 minutes

    fun shouldUseAI(context: Context): Boolean {
        // 1. Check Internet
        if (!isNetworkAvailable(context)) return false

        // 2. Check API Key
        if (BuildConfig.API_KEY.isBlank() || BuildConfig.API_KEY == "default_key") return false

        // 3. Check Rate Limit Cooldown (if we hit 429 recently)
        val currentTime = System.currentTimeMillis()
        if (currentTime - last429Time < LIMIT_COOLDOWN_MS) return false

        return true
    }

    fun reportRateLimitHit() {
        last429Time = System.currentTimeMillis()
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val actNw = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
}
