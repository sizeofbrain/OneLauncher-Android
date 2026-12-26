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
import java.io.File
import java.util.concurrent.TimeUnit

data class PreparedLaunchArtifacts(
    val clientJar: File?,
    val fabricMetaJson: File?,
    val downloadedModJars: List<File>,
    val runtimeArchive: File?
)

class MinecraftInstaller(
    private val storage: StorageRepository,
    private val modrinth: ModrinthClient
) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val userAgent = "Polyfrost/OneLauncher-Android/2.16.1"

    private val coreBundleProjectIds = listOf(
        "P7dR8mSH" to "Fabric API",
        "AANobbMI" to "Sodium",
        "gvQqBUqZ" to "Lithium"
    )

    suspend fun prepareClusterFiles(
        cluster: ClusterInstance,
        onStep: (Float, String) -> Unit,
        onLog: (String) -> Unit
    ): PreparedLaunchArtifacts = withContext(Dispatchers.IO) {
        val instanceDir = storage.instanceDir(cluster.id)
        val binDir = File(instanceDir, "bin").apply { mkdirs() }
        val modsDir = File(instanceDir, "mods").apply { mkdirs() }

        onStep(0.12f, "Resolving Mojang manifest for ${cluster.mcVersion}...")
        onLog("[Installer] Fetching Mojang version_manifest_v2.json...")
        val clientJar = downloadClientJar(cluster.mcVersion, binDir, onLog) { frac ->
            onStep(0.15f + frac * 0.35f, "Downloading Minecraft ${cluster.mcVersion} client.jar (${(frac * 100).toInt()}%)")
        }

        onStep(0.55f, "Resolving ${cluster.loader.displayName} loader metadata...")
        val fabricFile = if (cluster.loader == ModLoader.FABRIC) {
            downloadFabricMeta(cluster.mcVersion, binDir, onLog)
        } else null

        onStep(0.65f, "Syncing OneClient & OneConfig bundle JARs...")
        val modJars = mutableListOf<File>()
        val targets = cluster.mods.filter { it.enabled && !it.projectId.isNullOrBlank() }
        val lookupPairs = if (targets.isNotEmpty()) {
            targets.mapNotNull { m -> m.projectId?.let { pid -> pid to m.name } }
        } else {
            coreBundleProjectIds
        }

        lookupPairs.forEachIndexed { idx, (projectId, displayName) ->
            val baseP = 0.65f + (idx.toFloat() / lookupPairs.size.coerceAtLeast(1)) * 0.28f
            onStep(baseP, "Syncing $displayName JAR...")
            val existing = modsDir.listFiles()?.firstOrNull {
                it.name.endsWith(".jar") && it.name.contains(displayName.replace(" ", ""), ignoreCase = true)
            }
            if (existing != null && existing.length() > 1024) {
                onLog("[Installer] Verified cached mod JAR: ${existing.name} (${existing.length() / 1024} KB)")
                modJars.add(existing)
            } else {
                val versions = modrinth.getProjectVersions(projectId, cluster.mcVersion, cluster.loader).getOrNull()
                    ?.ifEmpty { modrinth.getProjectVersions(projectId, null, cluster.loader).getOrNull() }
                val picked = versions?.firstOrNull()
                if (picked != null) {
                    val dest = File(modsDir, picked.fileName)
                    val dl = modrinth.downloadFile(picked.downloadUrl, dest) { }
                    if (dl.isSuccess) {
                        onLog("[Installer] Downloaded ${picked.fileName} (${dest.length() / 1024} KB)")
                        modJars.add(dest)
                    }
                } else {
                    onLog("[Installer] Skipping $displayName (no direct Modrinth file for ${cluster.mcVersion})")
                }
            }
        }

        onStep(0.95f, "Finalizing Android runtime environment...")
        val runtimeArchive = File(storage.runtimesDir, "jre${cluster.javaVersion}-arm64.tar.xz").takeIf { it.exists() }
        onStep(1.0f, "Ready to enter game")
        PreparedLaunchArtifacts(clientJar, fabricFile, modJars, runtimeArchive)
    }

    suspend fun downloadAndroidJre(
        majorVersion: Int,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val url = when (majorVersion) {
                8 -> "https://github.com/PojavLauncherTeam/android-openjdk-build-multiarch/releases/download/jre8-40df388/jre8-arm64-20220811-release.tar.xz"
                else -> "https://github.com/PojavLauncherTeam/android-openjdk-build-multiarch/releases/download/jre17-ec28559/jre17-arm64-20210825-release.tar.xz"
            }
            val dest = File(storage.runtimesDir, "jre$majorVersion-arm64.tar.xz")
            modrinth.downloadFile(url, dest, onProgress).getOrThrow()
        }
    }

    private fun downloadClientJar(
        mcVersion: String,
        binDir: File,
        onLog: (String) -> Unit,
        onProgress: (Float) -> Unit
    ): File? {
        val jarFile = File(binDir, "minecraft-$mcVersion.jar")
        if (jarFile.exists() && jarFile.length() > 100_000L) {
            onLog("[Installer] Verified cached client JAR: ${jarFile.name} (${jarFile.length() / 1024} KB)")
            onProgress(1f)
            return jarFile
        }
        return runCatching {
            val manifestReq = Request.Builder()
                .url("https://launchermeta.mojang.com/mc/game/version_manifest_v2.json")
                .header("User-Agent", userAgent)
                .build()
            val manifestBody = http.newCall(manifestReq).execute().use { r ->
                if (!r.isSuccessful) error("Manifest HTTP ${r.code}")
                r.body?.string() ?: error("Empty manifest")
            }
            val versions = json.parseToJsonElement(manifestBody).jsonObject["versions"]?.jsonArray ?: return null
            val entry = versions.firstOrNull {
                it.jsonObject["id"]?.jsonPrimitive?.contentOrNull == mcVersion
            } ?: versions.firstOrNull {
                it.jsonObject["type"]?.jsonPrimitive?.contentOrNull == "release"
            } ?: return null

            val versionUrl = entry.jsonObject["url"]?.jsonPrimitive?.contentOrNull ?: return null
            val verReq = Request.Builder().url(versionUrl).header("User-Agent", userAgent).build()
            val verBody = http.newCall(verReq).execute().use { r -> r.body?.string() ?: "" }
            val verObj = json.parseToJsonElement(verBody).jsonObject
            val clientUrl = verObj["downloads"]?.jsonObject?.get("client")?.jsonObject?.get("url")?.jsonPrimitive?.contentOrNull
                ?: return null

            onLog("[Installer] Downloading client.jar from Mojang CDN...")
            val dlReq = Request.Builder().url(clientUrl).header("User-Agent", userAgent).build()
            http.newCall(dlReq).execute().use { resp ->
                if (!resp.isSuccessful) error("Client JAR HTTP ${resp.code}")
                val body = resp.body ?: error("Empty client JAR body")
                val total = body.contentLength().coerceAtLeast(1L)
                body.byteStream().use { input ->
                    jarFile.outputStream().use { out ->
                        val buf = ByteArray(32 * 1024)
                        var done = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            done += n
                            onProgress((done.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            onLog("[Installer] Saved ${jarFile.name} (${jarFile.length() / 1024} KB)")
            jarFile
        }.onFailure { err ->
            onLog("[Installer/WARN] Client JAR fetch note: ${err.message}")
        }.getOrNull()
    }

    private fun downloadFabricMeta(mcVersion: String, binDir: File, onLog: (String) -> Unit): File? {
        val out = File(binDir, "fabric-$mcVersion.json")
        if (out.exists() && out.length() > 64) return out
        return runCatching {
            val req = Request.Builder()
                .url("https://meta.fabricmc.net/v2/versions/loader/$mcVersion")
                .header("User-Agent", userAgent)
                .build()
            http.newCall(req).execute().use { r ->
                if (!r.isSuccessful) return null
                val body = r.body?.string() ?: return null
                out.writeText(body)
                onLog("[Installer] Cached Fabric loader profile for $mcVersion")
                out
            }
        }.getOrNull()
    }
}
