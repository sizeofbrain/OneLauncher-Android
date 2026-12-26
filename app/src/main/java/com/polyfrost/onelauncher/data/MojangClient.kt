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

class MojangClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchReleaseVersions(): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://launchermeta.mojang.com/mc/game/version_manifest_v2.json")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Mojang manifest HTTP ${resp.code}")
                val root = json.parseToJsonElement(resp.body?.string() ?: "{}").jsonObject
                val versions = root["versions"]?.jsonArray ?: return@runCatching defaultVersions()
                versions.mapNotNull { elem ->
                    val obj = elem.jsonObject
                    val type = obj["type"]?.jsonPrimitive?.contentOrNull
                    val id = obj["id"]?.jsonPrimitive?.contentOrNull
                    if (type == "release" && id != null) id else null
                }.take(40)
            }
        }
    }

    suspend fun fetchLatestFabricLoader(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://meta.fabricmc.net/v2/versions/loader")
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Fabric meta HTTP ${resp.code}")
                val arr = json.parseToJsonElement(resp.body?.string() ?: "[]").jsonArray
                arr.firstOrNull()?.jsonObject?.get("version")?.jsonPrimitive?.contentOrNull ?: "0.16.10"
            }
        }
    }

    fun defaultVersions(): List<String> = listOf(
        "26.1", "1.21.11", "1.21.4", "1.21.1", "1.20.4", "1.20.1", "1.19.4", "1.18.2", "1.16.5", "1.12.2", "1.8.9"
    )
}
