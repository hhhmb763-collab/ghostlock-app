package org.lsposed.lsprivilege.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/** GitHub Releases update check + error-log issue upload for this fork. */
object GithubSupport {
    const val Repo = "hhhmb763-collab/ghostlock-app"
    private const val Prefs = "github_support"
    private const val KeyToken = "token"
    private const val KeyAutoUpload = "auto_upload"

    data class ReleaseInfo(val tag: String, val name: String, val body: String, val apkUrl: String)

    fun token(context: Context): String =
        context.getSharedPreferences(Prefs, Context.MODE_PRIVATE).getString(KeyToken, "") ?: ""

    fun setToken(context: Context, value: String) {
        context.getSharedPreferences(Prefs, Context.MODE_PRIVATE).edit()
            .putString(KeyToken, value.trim()).apply()
    }

    fun autoUpload(context: Context): Boolean =
        context.getSharedPreferences(Prefs, Context.MODE_PRIVATE).getBoolean(KeyAutoUpload, true)

    fun setAutoUpload(context: Context, value: Boolean) {
        context.getSharedPreferences(Prefs, Context.MODE_PRIVATE).edit()
            .putBoolean(KeyAutoUpload, value).apply()
    }

    private fun open(url: String, token: String = ""): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 30000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "LSPrivilege")
            if (token.isNotEmpty()) setRequestProperty("Authorization", "Bearer $token")
        }

    /** Latest published release, or null on any failure. Blocking: call on IO. */
    fun latestRelease(): ReleaseInfo? = runCatching {
        val conn = open("https://api.github.com/repos/$Repo/releases/latest")
        if (conn.responseCode != 200) return null
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val assets = json.optJSONArray("assets")
        var apk = ""
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                if (a.optString("name").endsWith(".apk")) {
                    apk = a.optString("browser_download_url")
                    break
                }
            }
        }
        ReleaseInfo(
            tag = json.optString("tag_name"),
            name = json.optString("name"),
            body = json.optString("body"),
            apkUrl = apk,
        )
    }.getOrNull()

    /** Compare "1.2-honor-alin.3" style versions; true when [latest] is newer. */
    fun isNewer(latestTag: String, currentVersion: String): Boolean {
        fun parts(v: String) = v.trim().removePrefix("v")
            .split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toLongOrNull() ?: 0L }
        val a = parts(latestTag)
        val b = parts(currentVersion)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0L }
            val y = b.getOrElse(i) { 0L }
            if (x != y) return x > y
        }
        return false
    }

    /** Download APK to cache; returns file or null. Blocking: call on IO. */
    fun downloadApk(context: Context, url: String, tag: String): File? = runCatching {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val file = File(dir, "LSPrivilege-$tag.apk")
        val conn = open(url)
        conn.instanceFollowRedirects = true
        if (conn.responseCode !in 200..299) return null
        conn.inputStream.use { input -> file.outputStream().use { input.copyTo(it) } }
        if (file.length() > 0) file else null
    }.getOrNull()

    fun installApk(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /**
     * Create a GitHub issue carrying the error log. Needs the user's own
     * fine-grained token (Issues: write on this repo) saved in About.
     * Returns the issue URL or null. Blocking: call on IO.
     */
    fun uploadLogIssue(context: Context, title: String, log: String): String? {
        val token = token(context)
        if (token.isEmpty()) return null
        return runCatching {
            val conn = open("https://api.github.com/repos/$Repo/issues", token)
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            val body = JSONObject()
                .put("title", title)
                .put("body", "自动上传的报错日志：\n\n```\n${log.takeLast(60000)}\n```")
                .toString()
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) return null
            JSONObject(conn.inputStream.bufferedReader().readText()).optString("html_url")
                .ifEmpty { null }
        }.getOrNull()
    }
}
