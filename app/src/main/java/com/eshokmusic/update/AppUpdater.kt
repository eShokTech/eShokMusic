package com.eshokmusic.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class UpdateCheckResult(
    val latestVersion: String,
    val apkFile: File?
)

object AppUpdater {
    private const val RELEASE_API = "https://api.github.com/repos/eShokTech/eShokMusic/releases/latest"

    suspend fun downloadLatest(context: Context, currentVersion: String): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 20000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "eShokMusic-Android")
            }
            try {
                if (connection.responseCode !in 200..299) {
                    error("GitHub respondió ${connection.responseCode}. Intenta más tarde.")
                }
                val release = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                val latest = release.optString("tag_name").removePrefix("v")
                if (latest.isBlank()) error("GitHub no publicó una versión válida.")
                if (compareVersions(latest, currentVersion) <= 0) {
                    return@withContext UpdateCheckResult(latest, null)
                }
                val assets = release.optJSONArray("assets") ?: error("La publicación no contiene APK.")
                var downloadUrl: String? = null
                // Prefer the permanently signed release APK over any legacy debug APK.
                for (index in 0 until assets.length()) {
                    val asset = assets.getJSONObject(index)
                    if (asset.optString("name") == "app-release.apk") {
                        downloadUrl = asset.optString("browser_download_url")
                        break
                    }
                }
                if (downloadUrl == null) {
                    for (index in 0 until assets.length()) {
                        val asset = assets.getJSONObject(index)
                        val name = asset.optString("name")
                        if (name.endsWith(".apk", ignoreCase = true) &&
                            !name.contains("debug", ignoreCase = true)
                        ) {
                            downloadUrl = asset.optString("browser_download_url")
                            break
                        }
                    }
                }
                val assetUrl = downloadUrl ?: error("La publicación todavía no tiene APK.")
                val apkConnection = (URL(assetUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20000
                    readTimeout = 60000
                    setRequestProperty("User-Agent", "eShokMusic-Android")
                }
                try {
                    if (apkConnection.responseCode !in 200..299) error("No se pudo descargar el APK.")
                    val apk = File(context.cacheDir, "eShokMusic-update.apk")
                    apkConnection.inputStream.use { input ->
                        apk.outputStream().use { output -> input.copyTo(output) }
                    }
                    UpdateCheckResult(latest, apk)
                } finally {
                    apkConnection.disconnect()
                }
            } finally {
                connection.disconnect()
            }
        }

    fun install(context: Context, apk: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apk
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }

    fun canInstallPackages(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()

    fun requestInstallPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    private fun compareVersions(left: String, right: String): Int {
        val a = left.split(".").map { it.toIntOrNull() ?: 0 }
        val b = right.split(".").map { it.toIntOrNull() ?: 0 }
        for (index in 0 until maxOf(a.size, b.size)) {
            val comparison = (a.getOrElse(index) { 0 }).compareTo(b.getOrElse(index) { 0 })
            if (comparison != 0) return comparison
        }
        return 0
    }
}
