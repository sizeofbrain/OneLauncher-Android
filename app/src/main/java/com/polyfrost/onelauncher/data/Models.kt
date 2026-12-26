package com.polyfrost.onelauncher.data

import com.polyfrost.onelauncher.ui.theme.OneThemeDefinition
import kotlinx.serialization.Serializable

@Serializable
enum class ModLoader(val displayName: String, val slug: String) {
    FABRIC("Fabric", "fabric"),
    FORGE("Forge", "forge"),
    NEOFORGE("NeoForge", "neoforge"),
    QUILT("Quilt", "quilt"),
    ORNITHE("Ornithe", "ornithe"),
    VANILLA("Vanilla", "minecraft")
}

@Serializable
enum class PackageType(val label: String, val modrinthType: String, val folderName: String) {
    MOD("Mods", "mod", "mods"),
    MODPACK("Modpacks", "modpack", "modpacks"),
    RESOURCE_PACK("Resource Packs", "resourcepack", "resourcepacks"),
    SHADER("Shaders", "shader", "shaderpacks"),
    DATA_PACK("Data Packs", "datapack", "datapacks")
}

@Serializable
enum class AndroidRenderer(val displayName: String, val description: String) {
    GL4ES("GL4ES (OpenGL 2.1/3.2)", "Fastest compatibility renderer for 1.8.9 and modern Minecraft"),
    MOBILE_GLUES("MobileGlues (OpenGL 4.0+)", "High-FPS renderer supporting Iris/Sodium shaders on Android 13-16"),
    ZINK("Zink (Vulkan Bridge)", "Mesa OpenGL-over-Vulkan for Adreno and Mali GPUs"),
    ANGLE("ANGLE (Vulkan/GLES)", "Google ANGLE translation layer for strict OpenGL compliance")
}

@Serializable
data class InstalledPackage(
    val id: String,
    val name: String,
    val fileName: String,
    val version: String,
    val provider: String = "Modrinth",
    val projectId: String? = null,
    val enabled: Boolean = true,
    val bundled: Boolean = false,
    val iconUrl: String? = null
)

@Serializable
data class ClusterInstance(
    val id: Long,
    val name: String,
    val mcVersion: String,
    val loader: ModLoader,
    val loaderVersion: String = "0.16.10",
    val bundleId: String? = null,
    val groupName: String = "OneClient",
    val memoryMb: Int = 2048,
    val jvmArgs: String = "-XX:+UseG1GC -XX:+UnlockExperimentalVMOptions",
    val renderer: AndroidRenderer = AndroidRenderer.MOBILE_GLUES,
    val javaVersion: Int = 21,
    val width: Int = 1280,
    val height: Int = 720,
    val playtimeMinutes: Long = 0L,
    val lastPlayedEpochMs: Long = 0L,
    val mods: List<InstalledPackage> = emptyList(),
    val shaders: List<InstalledPackage> = emptyList(),
    val resourcePacks: List<InstalledPackage> = emptyList(),
    val dataPacks: List<InstalledPackage> = emptyList(),
    val worlds: List<String> = emptyList(),
    val schematics: List<String> = emptyList()
)

@Serializable
data class MinecraftAccount(
    val id: String,
    val username: String,
    val uuid: String,
    val isMicrosoft: Boolean,
    val accessToken: String = "",
    val skinModel: String = "classic",
    val capeName: String = "OneClient Cape",
    val active: Boolean = false
)

@Serializable
data class JavaRuntimeEntry(
    val id: String,
    val name: String,
    val majorVersion: Int,
    val path: String,
    val arch: String = "aarch64",
    val installed: Boolean = false
)

@Serializable
data class PlaySessionRecord(
    val clusterId: Long,
    val clusterName: String,
    val serverAddress: String? = null,
    val durationMinutes: Int,
    val timestampEpochMs: Long
)

@Serializable
data class LauncherSettings(
    val onboardingCompleted: Boolean = false,
    val themeId: String = "dark",
    val accentHex: String? = null,
    val animationsEnabled: Boolean = true,
    val uiScale: Float = 1.0f,
    val defaultMemoryMb: Int = 2048,
    val defaultRenderer: AndroidRenderer = AndroidRenderer.MOBILE_GLUES,
    val fullscreenMode: Boolean = true,
    val touchControlsPreset: String = "Modern PvP",
    val autoCheckUpdates: Boolean = true,
    val crashReporting: Boolean = false,
    val confirmExternalLinks: Boolean = true,
    val curseForgeApiKey: String = "",
    val modrinthApiUrl: String = "https://api.modrinth.com/v2",
    val languageTag: String = "en",
    val developerMode: Boolean = false,
    val preferredLaunchBridge: String = "Auto (Embedded JRE / External Bridge)",
    val storagePathLabel: String = "Android/data/com.polyfrost.onelauncher/files"
)

@Serializable
data class PersistedState(
    val settings: LauncherSettings = LauncherSettings(),
    val clusters: List<ClusterInstance> = emptyList(),
    val activeClusterId: Long = 1L,
    val accounts: List<MinecraftAccount> = emptyList(),
    val customThemes: List<OneThemeDefinition> = emptyList(),
    val javaRuntimes: List<JavaRuntimeEntry> = emptyList(),
    val sessions: List<PlaySessionRecord> = emptyList()
)

data class ModrinthHit(
    val projectId: String,
    val slug: String,
    val title: String,
    val description: String,
    val author: String,
    val downloads: Long,
    val follows: Long,
    val iconUrl: String?,
    val categories: List<String>,
    val latestVersion: String,
    val projectType: String
)

data class ModrinthVersionItem(
    val id: String,
    val name: String,
    val versionNumber: String,
    val gameVersions: List<String>,
    val loaders: List<String>,
    val downloadUrl: String,
    val fileName: String,
    val sizeBytes: Long
)

data class DeviceCodePrompt(
    val userCode: String,
    val deviceCode: String,
    val verificationUri: String,
    val expiresIn: Int,
    val interval: Int
)

data class GitHubReleaseEntry(
    val tagName: String,
    val name: String,
    val publishedAt: String,
    val body: String,
    val htmlUrl: String
)

data class DownloadTaskItem(
    val id: String,
    val title: String,
    val progress: Float,
    val status: String,
    val active: Boolean = true
)

data class ToastMessage(
    val id: Long,
    val title: String,
    val isError: Boolean = false
)

data class BisectState(
    val active: Boolean = false,
    val clusterId: Long = -1L,
    val remainingModIds: List<String> = emptyList(),
    val activeBatchIds: List<String> = emptyList(),
    val step: Int = 0,
    val culpritModName: String? = null
)
