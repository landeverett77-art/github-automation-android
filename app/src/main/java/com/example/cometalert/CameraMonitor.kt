package com.example.cometalert

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class CameraMonitor(
    private val onCameraDown: (targetName: String, reason: String) -> Unit
) {
    private val targets = mapOf(
        "fset_page" to "https://fset.inc"
    )

    private var monitorJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)
    private val lastStates = mutableMapOf<String, String>()

    fun start(intervalMs: Long = 60_000L) {
        stop()
        monitorJob = scope.launch {
            while (isActive) {
                targets.forEach { (name, urlString) ->
                    checkTarget(name, urlString)
                }
                delay(intervalMs)
            }
        }
    }

    fun stop() {
        monitorJob?.cancel()
        monitorJob = null
    }

    private suspend fun checkTarget(name: String, urlString: String) {
        val reason = try {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "comet-alert-uptime/1.0")
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = true
            }

            val code = try {
                connection.responseCode
            } finally {
                connection.disconnect()
            }

            if (code in 200..299) null else "HTTP_ERROR ($code)"
        } catch (e: Exception) {
            "DOWN (${e.javaClass.simpleName})"
        }

        if (reason == null) {
            val previous = lastStates.remove(name)
            if (previous != null) {
                notify(name, "RESTORED")
            }
        } else if (lastStates[name] != reason) {
            lastStates[name] = reason
            notify(name, reason)
        }
    }

    private suspend fun notify(name: String, reason: String) {
        withContext(Dispatchers.Main) {
            onCameraDown(name, reason)
        }
    }
}
