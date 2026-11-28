package com.v2ray.ang.handler

import com.v2ray.ang.AppConfig
import com.v2ray.ang.BuildConfig
import com.v2ray.ang.dto.CheckUpdateResult
import com.v2ray.ang.dto.UrlContentRequest
import com.v2ray.ang.util.HttpUtil
import com.v2ray.ang.util.JsonUtil
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object UpdateCheckerManager {

    // Dark VPN: address of your own version.json (example: https://your-domain.com/version.json).
    // While this is empty, the app never reports an update.
    private const val UPDATE_URL = ""

    private data class DarkVpnVersionInfo(
        val versionName: String? = null,
        val notes: String? = null,
        val url: String? = null
    )

    suspend fun checkForUpdate(includePreRelease: Boolean = false): CheckUpdateResult = withContext(Dispatchers.IO) {
        if (UPDATE_URL.isBlank()) {
            return@withContext CheckUpdateResult(hasUpdate = false)
        }

        var response = HttpUtil.getUrlContent(
            UrlContentRequest(
                url = UPDATE_URL,
                timeout = 5000
            )
        )
        if (response.isNullOrEmpty()) {
            response = HttpUtil.getUrlContent(
                UrlContentRequest(
                    url = UPDATE_URL,
                    timeout = 5000,
                    httpPort = SettingsManager.getHttpPort(),
                    proxyUsername = SettingsManager.getSocksUsername(),
                    proxyPassword = SettingsManager.getSocksPassword()
                )
            )
                ?: throw IllegalStateException("Failed to get response")
        }

        val info = JsonUtil.fromJsonSafe(response, DarkVpnVersionInfo::class.java)
        val latestVersion = info?.versionName?.removePrefix("v")
        if (info == null || latestVersion.isNullOrBlank()) {
            return@withContext CheckUpdateResult(hasUpdate = false)
        }

        LogUtil.i(
            AppConfig.TAG,
            "Update info: $latestVersion (current: ${BuildConfig.VERSION_NAME})"
        )

        return@withContext if (compareVersions(latestVersion, BuildConfig.VERSION_NAME) > 0) {
            CheckUpdateResult(
                hasUpdate = true,
                latestVersion = latestVersion,
                releaseNotes = info.notes,
                downloadUrl = info.url,
                isPreRelease = false
            )
        } else {
            CheckUpdateResult(hasUpdate = false)
        }
    }

    private fun compareVersions(version1: String, version2: String): Int {
        val v1 = version1.split(".")
        val v2 = version2.split(".")

        for (i in 0 until maxOf(v1.size, v2.size)) {
            val num1 = if (i < v1.size) v1[i].toIntOrNull() ?: 0 else 0
            val num2 = if (i < v2.size) v2[i].toIntOrNull() ?: 0 else 0
            if (num1 != num2) return num1 - num2
        }
        return 0
    }
}
