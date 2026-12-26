package com.polyfrost.onelauncher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class McLogsClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun uploadLog(content: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val form = FormBody.Builder()
                .add("content", content)
                .build()
            val req = Request.Builder()
                .url("https://api.mclo.gs/1/log")
                .header("User-Agent", "OneLauncher-Android/2.16.1")
                .post(form)
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("mclo.gs HTTP ${resp.code}")
                val obj = json.parseToJsonElement(resp.body?.string() ?: "{}").jsonObject
                obj["url"]?.jsonPrimitive?.contentOrNull ?: error("Missing log URL")
            }
        }
    }
}
