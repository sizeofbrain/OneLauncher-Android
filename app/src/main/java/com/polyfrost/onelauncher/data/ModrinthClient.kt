package com.polyfrost.onelauncher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

class ModrinthClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val userAgent = "Polyfrost/OneLauncher-Android/2.16.1"

    suspend fun search(
        query: String,
        packageType: PackageType,
        mcVersion: String? = null,
        loader: ModLoader? = null,
        sortIndex: String = "relevance",
        limit: Int = 20,
        offset: Int = 0
    ): Result<List<ModrinthHit>> = withContext(Dispatchers.IO) {
        runCatching {
            val facets = mutableListOf<String>()
            facets.add("[\"project_type:${packageType.modrinthType}\"]")
            if (!mcVersion.isNullOrBlank()) {
                facets.add("[\"versions:$mcVersion\"]")
            }
            if (packageType == PackageType.MOD && loader != null && loader != ModLoader.VANILLA) {
                facets.add("[\"categories:${loader.slug}\"]")
            }
            val urlBuilder = "https://api.modrinth.com/v2/search".toHttpUrl().newBuilder()
                .addQueryParameter("query", query)
                .addQueryParameter("index", sortIndex)
                .addQueryParameter("limit", limit.toString())
                .addQueryParameter("offset", offset.toString())
                .addQueryParameter("facets", "[${facets.joinToString(",")}]")

            val req = Request.Builder()
                .url(urlBuilder.build())
                .header("User-Agent", userAgent)
                .build()

            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Modrinth HTTP ${resp.code}")
                val body = resp.body?.string() ?: error("Empty response")
                val root = json.parseToJsonElement(body).jsonObject
                val hits = root["hits"]?.jsonArray ?: JsonArray(emptyList())
                hits.mapNotNull { elem ->
                    val obj = elem.jsonObject
                    ModrinthHit(
                        projectId = obj["project_id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null,
                        slug = obj["slug"]?.jsonPrimitive?.contentOrNull ?: "",
                        title = obj["title"]?.jsonPrimitive?.contentOrNull ?: "Untitled",
                        description = obj["description"]?.jsonPrimitive?.contentOrNull ?: "",
                        author = obj["author"]?.jsonPrimitive?.contentOrNull ?: "Unknown",
                        downloads = obj["downloads"]?.jsonPrimitive?.longOrNull ?: 0L,
                        follows = obj["follows"]?.jsonPrimitive?.longOrNull ?: 0L,
                        iconUrl = obj["icon_url"]?.jsonPrimitive?.contentOrNull,
                        categories = obj["categories"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList(),
                        latestVersion = obj["latest_version"]?.jsonPrimitive?.contentOrNull ?: "",
                        projectType = obj["project_type"]?.jsonPrimitive?.contentOrNull ?: packageType.modrinthType
                    )
                }
            }
        }
    }

    suspend fun getProjectVersions(
        projectId: String,
        mcVersion: String? = null,
        loader: ModLoader? = null
    ): Result<List<ModrinthVersionItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val urlBuilder = "https://api.modrinth.com/v2/project/$projectId/version".toHttpUrl().newBuilder()
            if (!mcVersion.isNullOrBlank()) {
                urlBuilder.addQueryParameter("game_versions", "[\"$mcVersion\"]")
            }
            if (loader != null && loader != ModLoader.VANILLA) {
                urlBuilder.addQueryParameter("loaders", "[\"${loader.slug}\"]")
            }
            val req = Request.Builder()
                .url(urlBuilder.build())
                .header("User-Agent", userAgent)
                .build()

            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Versions HTTP ${resp.code}")
                val body = resp.body?.string() ?: "[]"
                val arr = json.parseToJsonElement(body).jsonArray
                arr.mapNotNull { parseVersion(it.jsonObject) }
            }
        }
    }

    private fun parseVersion(obj: JsonObject): ModrinthVersionItem? {
        val files = obj["files"]?.jsonArray ?: return null
        val primary = files.firstOrNull { it.jsonObject["primary"]?.jsonPrimitive?.contentOrNull == "true" }?.jsonObject
            ?: files.firstOrNull()?.jsonObject
            ?: return null
        val url = primary["url"]?.jsonPrimitive?.contentOrNull ?: return null
        val fileName = primary["filename"]?.jsonPrimitive?.contentOrNull ?: return null
        val size = primary["size"]?.jsonPrimitive?.longOrNull ?: 0L
        return ModrinthVersionItem(
            id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "",
            name = obj["name"]?.jsonPrimitive?.contentOrNull ?: fileName,
            versionNumber = obj["version_number"]?.jsonPrimitive?.contentOrNull ?: "",
            gameVersions = obj["game_versions"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList(),
            loaders = obj["loaders"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList(),
            downloadUrl = url,
            fileName = fileName,
            sizeBytes = size
        )
    }

    suspend fun downloadFile(
        url: String,
        destination: File,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            destination.parentFile?.mkdirs()
            val req = Request.Builder().url(url).header("User-Agent", userAgent).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Download HTTP ${resp.code}")
                val body = resp.body ?: error("Empty body")
                val total = body.contentLength().coerceAtLeast(1L)
                body.byteStream().use { input ->
                    destination.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var copied = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            copied += read
                            onProgress((copied.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            destination
        }
    }
}
