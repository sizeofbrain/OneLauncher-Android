package com.polyfrost.onelauncher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.TimeUnit

class AuthClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val clientId = "c36a9fb6-4f2a-41ff-90bd-ae7cc92031eb"

    suspend fun startMicrosoftDeviceCode(): Result<DeviceCodePrompt> = withContext(Dispatchers.IO) {
        runCatching {
            val body = FormBody.Builder()
                .add("client_id", clientId)
                .add("scope", "XboxLive.signin offline_access")
                .build()
            val req = Request.Builder()
                .url("https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode")
                .post(body)
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Microsoft Device Code HTTP ${resp.code}")
                val obj = json.parseToJsonElement(resp.body?.string() ?: "{}").jsonObject
                DeviceCodePrompt(
                    userCode = obj["user_code"]?.jsonPrimitive?.contentOrNull ?: error("Missing user_code"),
                    deviceCode = obj["device_code"]?.jsonPrimitive?.contentOrNull ?: error("Missing device_code"),
                    verificationUri = obj["verification_uri"]?.jsonPrimitive?.contentOrNull ?: "https://www.microsoft.com/link",
                    expiresIn = obj["expires_in"]?.jsonPrimitive?.intOrNull ?: 900,
                    interval = obj["interval"]?.jsonPrimitive?.intOrNull ?: 5
                )
            }
        }
    }

    suspend fun lookupMojangUsername(username: String): Result<String?> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://api.mojang.com/users/profiles/minecraft/$username")
                .build()
            http.newCall(req).execute().use { resp ->
                if (resp.code == 404 || resp.code == 204) return@runCatching null
                if (!resp.isSuccessful) error("Mojang lookup HTTP ${resp.code}")
                val obj = json.parseToJsonElement(resp.body?.string() ?: "{}").jsonObject
                obj["id"]?.jsonPrimitive?.contentOrNull
            }
        }
    }

    fun offlineUuidFor(username: String): String {
        return UUID.nameUUIDFromBytes("OfflinePlayer:$username".toByteArray()).toString()
    }
}
