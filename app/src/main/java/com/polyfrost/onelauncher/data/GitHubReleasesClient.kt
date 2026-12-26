package com.polyfrost.onelauncher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class GitHubReleasesClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchReleases(): Result<List<GitHubReleaseEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://api.github.com/repos/Polyfrost/OneLauncher/releases?per_page=10")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "OneLauncher-Android/2.16.1")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("GitHub HTTP ${resp.code}")
                val arr = json.parseToJsonElement(resp.body?.string() ?: "[]").jsonArray
                arr.map { elem ->
                    val obj = elem.jsonObject
                    GitHubReleaseEntry(
                        tagName = obj["tag_name"]?.jsonPrimitive?.contentOrNull ?: "v2.16.1",
                        name = obj["name"]?.jsonPrimitive?.contentOrNull ?: "OneClient Release",
                        publishedAt = obj["published_at"]?.jsonPrimitive?.contentOrNull?.take(10) ?: "",
                        body = obj["body"]?.jsonPrimitive?.contentOrNull ?: "",
                        htmlUrl = obj["html_url"]?.jsonPrimitive?.contentOrNull ?: "https://github.com/Polyfrost/OneLauncher/releases"
                    )
                }
            }
        }
    }
}
