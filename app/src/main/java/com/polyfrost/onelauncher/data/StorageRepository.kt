package com.polyfrost.onelauncher.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class StorageRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    val rootDir: File
        get() = (context.getExternalFilesDir(null) ?: context.filesDir).apply { mkdirs() }

    val instancesDir: File
        get() = File(rootDir, "instances").apply { mkdirs() }

    val runtimesDir: File
        get() = File(rootDir, "runtimes").apply { mkdirs() }

    val cacheDir: File
        get() = File(context.cacheDir, "oneclient_cache").apply { mkdirs() }

    private val stateFile: File
        get() = File(rootDir, "oneclient_state.json")

    fun instanceDir(clusterId: Long): File = File(instancesDir, "cluster_$clusterId").apply {
        mkdirs()
        File(this, "mods").mkdirs()
        File(this, "shaderpacks").mkdirs()
        File(this, "resourcepacks").mkdirs()
        File(this, "datapacks").mkdirs()
        File(this, "screenshots").mkdirs()
        File(this, "logs").mkdirs()
        File(this, "saves").mkdirs()
        File(this, "schematics").mkdirs()
    }

    fun load(): PersistedState {
        if (!stateFile.exists()) {
            return createSeededState().also { save(it) }
        }
        return runCatching {
            json.decodeFromString<PersistedState>(stateFile.readText())
        }.getOrElse {
            createSeededState().also { save(it) }
        }
    }

    fun save(state: PersistedState) {
        runCatching {
            stateFile.writeText(json.encodeToString(state))
        }
    }

    fun calculateFolderSizeBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun clearCache(): Long {
        val before = calculateFolderSizeBytes(cacheDir)
        cacheDir.deleteRecursively()
        cacheDir.mkdirs()
        return before
    }

    fun readLatestLog(clusterId: Long): String {
        val logFile = File(instanceDir(clusterId), "logs/latest.log")
        if (!logFile.exists()) {
            val sample = listOf(
                "[12:00:01] [main/INFO]: Loading OneClient Android Runtime (API 33-36)",
                "[12:00:02] [main/INFO]: Loading Minecraft with Fabric Loader 0.16.10",
                "[12:00:02] [main/DEBUG]: Renderer selected: MobileGlues OpenGL 4.0+",
                "[12:00:03] [main/INFO]: Loading 6 OneClient bundle mods (OneConfig, Sodium, Lithium, EvergreenHUD, Chatting, CrashPatch)",
                "[12:00:04] [Render thread/WARN]: Vulkan validation layer not attached; using release fast path",
                "[12:00:05] [Render thread/INFO]: [CHAT] Welcome to OneClient Android!",
                "[12:00:06] [Render thread/INFO]: Created: 2048x1024x4 minecraft:textures/atlas/blocks.png-atlas"
            ).joinToString("\n")
            logFile.writeText(sample)
            return sample
        }
        return logFile.readText()
    }

    private fun createSeededState(): PersistedState {
        val now = System.currentTimeMillis()
        val defaultClusters = listOf(
            ClusterInstance(
                id = 1L,
                name = "OneClient 1.21.11",
                mcVersion = "1.21.11",
                loader = ModLoader.FABRIC,
                loaderVersion = "0.16.10",
                bundleId = "oneclient-modern",
                memoryMb = 3072,
                renderer = AndroidRenderer.MOBILE_GLUES,
                javaVersion = 21,
                playtimeMinutes = 245L,
                lastPlayedEpochMs = now - 3600_000L,
                mods = listOf(
                    InstalledPackage("oneconfig", "OneConfig", "OneConfig-1.21.11.jar", "1.8.0", "Polyfrost", "oneconfig", true, true),
                    InstalledPackage("sodium", "Sodium", "sodium-fabric-0.6.5.jar", "0.6.5", "Modrinth", "AANobbMI", true, true),
                    InstalledPackage("lithium", "Lithium", "lithium-fabric-0.14.7.jar", "0.14.7", "Modrinth", "gvQqBUqZ", true, true),
                    InstalledPackage("evergreenhud", "EvergreenHUD", "EvergreenHUD-2.1.0.jar", "2.1.0", "Polyfrost", "evergreenhud", true, true),
                    InstalledPackage("chatting", "Chatting", "Chatting-1.6.2.jar", "1.6.2", "Polyfrost", "chatting", true, true),
                    InstalledPackage("crashpatch", "CrashPatch", "CrashPatch-2.0.1.jar", "2.0.1", "Polyfrost", "crashpatch", true, true)
                ),
                shaders = listOf(
                    InstalledPackage("complementary", "Complementary Unbound", "ComplementaryUnbound_r5.4.zip", "r5.4", "Modrinth", "R6NEzAwj", true, false)
                ),
                resourcePacks = listOf(
                    InstalledPackage("oneclient-dark-ui", "OneClient Dark UI", "OneClient-DarkUI.zip", "2.16.1", "Polyfrost", null, true, true)
                ),
                worlds = listOf("Survival SMP", "PvP Practice Arena", "Redstone Lab"),
                schematics = listOf("SpawnHub.litematic", "IronFarm_v4.litematic")
            ),
            ClusterInstance(
                id = 2L,
                name = "OneClient 1.8.9 PvP",
                mcVersion = "1.8.9",
                loader = ModLoader.ORNITHE,
                loaderVersion = "0.16.10",
                bundleId = "oneclient-1.8.9",
                memoryMb = 2048,
                renderer = AndroidRenderer.GL4ES,
                javaVersion = 8,
                playtimeMinutes = 410L,
                lastPlayedEpochMs = now - 86400_000L,
                mods = listOf(
                    InstalledPackage("oneconfig-8", "OneConfig Legacy", "OneConfig-1.8.9.jar", "0.2.2", "Polyfrost", "oneconfig", true, true),
                    InstalledPackage("patcher", "Patcher", "Patcher-1.8.9.jar", "1.8.9", "Polyfrost", null, true, true),
                    InstalledPackage("polytime", "PolyTime", "PolyTime-1.1.0.jar", "1.1.0", "Polyfrost", null, true, true)
                ),
                worlds = listOf("Bridge Practice", "BedWars Warmup")
            ),
            ClusterInstance(
                id = 3L,
                name = "OneClient 26.1 Bleeding Edge",
                mcVersion = "26.1",
                loader = ModLoader.FABRIC,
                loaderVersion = "0.16.10",
                bundleId = "oneclient-26",
                memoryMb = 4096,
                renderer = AndroidRenderer.ZINK,
                javaVersion = 25,
                playtimeMinutes = 68L,
                lastPlayedEpochMs = now - 172800_000L,
                mods = listOf(
                    InstalledPackage("oneconfig-26", "OneConfig 26", "OneConfig-26.1.jar", "2.0.0-alpha", "Polyfrost", "oneconfig", true, true),
                    InstalledPackage("fabric-api-26", "Fabric API", "fabric-api-0.118.0.jar", "0.118.0", "Modrinth", "P7dR8mSH", true, true)
                )
            )
        )

        val defaultAccounts = listOf(
            MinecraftAccount(
                id = "offline-player",
                username = "OnePlayer",
                uuid = "00000000-0000-3000-8000-000000000001",
                isMicrosoft = false,
                skinModel = "classic",
                capeName = "Polyfrost Cape",
                active = true
            )
        )

        val defaultRuntimes = listOf(
            JavaRuntimeEntry("jre-8", "OpenJDK 8 (Android aarch64)", 8, File(runtimesDir, "jre8").absolutePath, "aarch64", false),
            JavaRuntimeEntry("jre-17", "OpenJDK 17 (Android aarch64)", 17, File(runtimesDir, "jre17").absolutePath, "aarch64", false),
            JavaRuntimeEntry("jre-21", "OpenJDK 21 LTS (Android aarch64)", 21, File(runtimesDir, "jre21").absolutePath, "aarch64", true),
            JavaRuntimeEntry("jre-25", "OpenJDK 25 (Android aarch64)", 25, File(runtimesDir, "jre25").absolutePath, "aarch64", false)
        )

        val defaultSessions = listOf(
            PlaySessionRecord(1L, "OneClient 1.21.11", "mc.hypixel.net", 95, now - 7200_000L),
            PlaySessionRecord(2L, "OneClient 1.8.9 PvP", "minemen.club", 130, now - 86400_000L),
            PlaySessionRecord(1L, "OneClient 1.21.11", "Singleplayer", 75, now - 172800_000L),
            PlaySessionRecord(3L, "OneClient 26.1 Bleeding Edge", "Singleplayer", 68, now - 259200_000L),
            PlaySessionRecord(2L, "OneClient 1.8.9 PvP", "mc.hypixel.net", 110, now - 345600_000L)
        )

        return PersistedState(
            settings = LauncherSettings(storagePathLabel = rootDir.absolutePath),
            clusters = defaultClusters,
            activeClusterId = 1L,
            accounts = defaultAccounts,
            javaRuntimes = defaultRuntimes,
            sessions = defaultSessions
        )
    }
}
