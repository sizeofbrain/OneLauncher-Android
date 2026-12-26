package com.polyfrost.onelauncher.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.polyfrost.onelauncher.data.AndroidGameLauncher
import com.polyfrost.onelauncher.data.AndroidRenderer
import com.polyfrost.onelauncher.data.AuthClient
import com.polyfrost.onelauncher.data.BisectState
import com.polyfrost.onelauncher.data.ClusterInstance
import com.polyfrost.onelauncher.data.DeviceCodePrompt
import com.polyfrost.onelauncher.data.DownloadTaskItem
import com.polyfrost.onelauncher.data.GitHubReleaseEntry
import com.polyfrost.onelauncher.data.GitHubReleasesClient
import com.polyfrost.onelauncher.data.InstalledPackage
import com.polyfrost.onelauncher.data.LauncherSettings
import com.polyfrost.onelauncher.data.McLogsClient
import com.polyfrost.onelauncher.data.MinecraftAccount
import com.polyfrost.onelauncher.data.ModLoader
import com.polyfrost.onelauncher.data.ModrinthClient
import com.polyfrost.onelauncher.data.ModrinthHit
import com.polyfrost.onelauncher.data.ModrinthVersionItem
import com.polyfrost.onelauncher.data.MojangClient
import com.polyfrost.onelauncher.data.PackageType
import com.polyfrost.onelauncher.data.PersistedState
import com.polyfrost.onelauncher.data.PlaySessionRecord
import com.polyfrost.onelauncher.data.StorageRepository
import com.polyfrost.onelauncher.ui.theme.OneThemeDefinition
import com.polyfrost.onelauncher.ui.theme.OneThemes
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    val storage = StorageRepository(application)
    val modrinth = ModrinthClient()
    val mojang = MojangClient()
    val auth = AuthClient()
    val mcLogs = McLogsClient()
    val github = GitHubReleasesClient()
    val gameLauncher = AndroidGameLauncher(application, storage)
    val installer = com.polyfrost.onelauncher.data.MinecraftInstaller(storage, modrinth)

    private val _builtinThemes = OneThemes.loadFromAssets(application)
    private val _state = MutableStateFlow(storage.load())
    val state: StateFlow<PersistedState> = _state.asStateFlow()

    private val _runningClusterIds = MutableStateFlow<Set<Long>>(emptySet())
    val runningClusterIds: StateFlow<Set<Long>> = _runningClusterIds.asStateFlow()

    private val _processLogs = MutableStateFlow<Map<Long, List<String>>>(emptyMap())
    val processLogs: StateFlow<Map<Long, List<String>>> = _processLogs.asStateFlow()

    private val _downloads = MutableStateFlow<List<DownloadTaskItem>>(emptyList())
    val downloads: StateFlow<List<DownloadTaskItem>> = _downloads.asStateFlow()

    private val _toasts = MutableStateFlow<List<com.polyfrost.onelauncher.data.ToastMessage>>(emptyList())
    val toasts: StateFlow<List<com.polyfrost.onelauncher.data.ToastMessage>> = _toasts.asStateFlow()

    private val _mcVersions = MutableStateFlow(mojang.defaultVersions())
    val mcVersions: StateFlow<List<String>> = _mcVersions.asStateFlow()

    private val _browserHits = MutableStateFlow<List<ModrinthHit>>(emptyList())
    val browserHits: StateFlow<List<ModrinthHit>> = _browserHits.asStateFlow()

    private val _browserLoading = MutableStateFlow(false)
    val browserLoading: StateFlow<Boolean> = _browserLoading.asStateFlow()

    private val _selectedPackageVersions = MutableStateFlow<List<ModrinthVersionItem>>(emptyList())
    val selectedPackageVersions: StateFlow<List<ModrinthVersionItem>> = _selectedPackageVersions.asStateFlow()

    private val _releases = MutableStateFlow<List<GitHubReleaseEntry>>(emptyList())
    val releases: StateFlow<List<GitHubReleaseEntry>> = _releases.asStateFlow()

    private val _deviceCode = MutableStateFlow<DeviceCodePrompt?>(null)
    val deviceCode: StateFlow<DeviceCodePrompt?> = _deviceCode.asStateFlow()

    private val _bisect = MutableStateFlow(BisectState())
    val bisect: StateFlow<BisectState> = _bisect.asStateFlow()

    init {
        viewModelScope.launch {
            mojang.fetchReleaseVersions().onSuccess { list ->
                if (list.isNotEmpty()) _mcVersions.value = list
            }
        }
        viewModelScope.launch {
            github.fetchReleases().onSuccess { _releases.value = it }
        }
        searchBrowser("", PackageType.MOD)
    }

    fun allThemes(): List<OneThemeDefinition> = _builtinThemes + _state.value.customThemes

    fun activeCluster(): ClusterInstance {
        val current = _state.value
        return current.clusters.find { it.id == current.activeClusterId }
            ?: current.clusters.first()
    }

    fun activeAccount(): MinecraftAccount? {
        val current = _state.value
        return current.accounts.find { it.active } ?: current.accounts.firstOrNull()
    }

    private fun commit(transform: (PersistedState) -> PersistedState) {
        val next = transform(_state.value)
        _state.value = next
        storage.save(next)
    }

    fun showToast(title: String, isError: Boolean = false) {
        val id = System.nanoTime()
        _toasts.update { it + com.polyfrost.onelauncher.data.ToastMessage(id, title, isError) }
        viewModelScope.launch {
            delay(3200)
            _toasts.update { list -> list.filterNot { it.id == id } }
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        commit { it.copy(settings = transform(it.settings)) }
    }

    fun completeOnboarding() {
        updateSettings { it.copy(onboardingCompleted = true) }
        showToast("Welcome to OneClient Android")
    }

    fun selectActiveCluster(clusterId: Long) {
        commit { it.copy(activeClusterId = clusterId) }
    }

    fun createCluster(
        name: String,
        mcVersion: String,
        loader: ModLoader,
        memoryMb: Int,
        renderer: AndroidRenderer
    ) {
        val newId = (_state.value.clusters.maxOfOrNull { it.id } ?: 0L) + 1L
        val javaVer = when {
            mcVersion.startsWith("1.8") || mcVersion.startsWith("1.12") -> 8
            mcVersion.startsWith("1.16") || mcVersion.startsWith("1.18") || mcVersion.startsWith("1.19") || mcVersion.startsWith("1.20.1") -> 17
            mcVersion.startsWith("26.") -> 25
            else -> 21
        }
        val cluster = ClusterInstance(
            id = newId,
            name = name.ifBlank { "OneClient $mcVersion" },
            mcVersion = mcVersion,
            loader = loader,
            memoryMb = memoryMb,
            renderer = renderer,
            javaVersion = javaVer,
            lastPlayedEpochMs = System.currentTimeMillis()
        )
        storage.instanceDir(newId)
        commit { it.copy(clusters = listOf(cluster) + it.clusters, activeClusterId = newId) }
        showToast("Created ${cluster.name}")
    }

    fun duplicateCluster(clusterId: Long) {
        val src = _state.value.clusters.find { it.id == clusterId } ?: return
        val newId = (_state.value.clusters.maxOfOrNull { it.id } ?: 0L) + 1L
        val copy = src.copy(id = newId, name = "${src.name} (Copy)", playtimeMinutes = 0L)
        storage.instanceDir(newId)
        commit { it.copy(clusters = listOf(copy) + it.clusters) }
        showToast("Duplicated ${src.name}")
    }

    fun deleteCluster(clusterId: Long) {
        if (_state.value.clusters.size <= 1) {
            showToast("Cannot delete the last instance", isError = true)
            return
        }
        storage.instanceDir(clusterId).deleteRecursively()
        commit { st ->
            val remaining = st.clusters.filterNot { it.id == clusterId }
            val nextActive = if (st.activeClusterId == clusterId) remaining.first().id else st.activeClusterId
            st.copy(clusters = remaining, activeClusterId = nextActive)
        }
        showToast("Instance deleted")
    }

    fun updateCluster(clusterId: Long, transform: (ClusterInstance) -> ClusterInstance) {
        commit { st ->
            st.copy(clusters = st.clusters.map { if (it.id == clusterId) transform(it) else it })
        }
    }

    fun togglePackageEnabled(clusterId: Long, type: PackageType, pkgId: String) {
        updateCluster(clusterId) { c ->
            fun flip(list: List<InstalledPackage>) = list.map { if (it.id == pkgId) it.copy(enabled = !it.enabled) else it }
            when (type) {
                PackageType.MOD -> c.copy(mods = flip(c.mods))
                PackageType.SHADER -> c.copy(shaders = flip(c.shaders))
                PackageType.RESOURCE_PACK -> c.copy(resourcePacks = flip(c.resourcePacks))
                PackageType.DATA_PACK -> c.copy(dataPacks = flip(c.dataPacks))
                PackageType.MODPACK -> c
            }
        }
    }

    fun removePackage(clusterId: Long, type: PackageType, pkgId: String) {
        updateCluster(clusterId) { c ->
            when (type) {
                PackageType.MOD -> c.copy(mods = c.mods.filterNot { it.id == pkgId })
                PackageType.SHADER -> c.copy(shaders = c.shaders.filterNot { it.id == pkgId })
                PackageType.RESOURCE_PACK -> c.copy(resourcePacks = c.resourcePacks.filterNot { it.id == pkgId })
                PackageType.DATA_PACK -> c.copy(dataPacks = c.dataPacks.filterNot { it.id == pkgId })
                PackageType.MODPACK -> c
            }
        }
        showToast("Package removed")
    }

    fun launchCluster(clusterId: Long) {
        val cluster = _state.value.clusters.find { it.id == clusterId } ?: return
        val now = System.currentTimeMillis()
        commit { st ->
            st.copy(
                activeClusterId = clusterId,
                clusters = st.clusters.map {
                    if (it.id == clusterId) it.copy(lastPlayedEpochMs = now, playtimeMinutes = it.playtimeMinutes + 1) else it
                },
                sessions = listOf(PlaySessionRecord(clusterId, cluster.name, "Android Runtime", 1, now)) + st.sessions
            )
        }
        showToast("Launching ${cluster.name}...")
        gameLauncher.openGameActivity(clusterId)
    }

    private fun appendProcessLog(clusterId: Long, line: String) {
        _processLogs.update { current ->
            val lines = (current[clusterId] ?: emptyList()) + line
            current + (clusterId to lines)
        }
    }

    fun searchBrowser(
        query: String,
        packageType: PackageType,
        cluster: ClusterInstance? = null,
        sortIndex: String = "relevance"
    ) {
        viewModelScope.launch {
            _browserLoading.value = true
            val res = modrinth.search(
                query = query,
                packageType = packageType,
                mcVersion = cluster?.mcVersion,
                loader = cluster?.loader,
                sortIndex = sortIndex
            )
            res.onSuccess { _browserHits.value = it }
                .onFailure { showToast("Modrinth error: ${it.message}", isError = true) }
            _browserLoading.value = false
        }
    }

    fun loadPackageVersions(projectId: String, cluster: ClusterInstance?) {
        viewModelScope.launch {
            _selectedPackageVersions.value = emptyList()
            modrinth.getProjectVersions(projectId, cluster?.mcVersion, cluster?.loader)
                .onSuccess { list ->
                    if (list.isNotEmpty()) {
                        _selectedPackageVersions.value = list
                    } else {
                        modrinth.getProjectVersions(projectId, null, null).onSuccess { _selectedPackageVersions.value = it }
                    }
                }
        }
    }

    fun installModrinthPackage(
        clusterId: Long,
        hit: ModrinthHit,
        version: ModrinthVersionItem,
        type: PackageType
    ) {
        val taskId = UUID.randomUUID().toString()
        _downloads.update { listOf(DownloadTaskItem(taskId, hit.title, 0f, "Downloading...")) + it }
        viewModelScope.launch {
            val folder = File(storage.instanceDir(clusterId), type.folderName)
            val dest = File(folder, version.fileName)
            val res = modrinth.downloadFile(version.downloadUrl, dest) { progress ->
                _downloads.update { list ->
                    list.map { if (it.id == taskId) it.copy(progress = progress, status = "${(progress * 100).toInt()}%") else it }
                }
            }
            res.onSuccess {
                val pkg = InstalledPackage(
                    id = "${hit.projectId}-${version.id}",
                    name = hit.title,
                    fileName = version.fileName,
                    version = version.versionNumber,
                    provider = "Modrinth",
                    projectId = hit.projectId,
                    enabled = true,
                    bundled = false,
                    iconUrl = hit.iconUrl
                )
                updateCluster(clusterId) { c ->
                    when (type) {
                        PackageType.MOD -> c.copy(mods = (c.mods.filterNot { it.projectId == hit.projectId }) + pkg)
                        PackageType.SHADER -> c.copy(shaders = (c.shaders.filterNot { it.projectId == hit.projectId }) + pkg)
                        PackageType.RESOURCE_PACK -> c.copy(resourcePacks = (c.resourcePacks.filterNot { it.projectId == hit.projectId }) + pkg)
                        PackageType.DATA_PACK -> c.copy(dataPacks = (c.dataPacks.filterNot { it.projectId == hit.projectId }) + pkg)
                        PackageType.MODPACK -> c
                    }
                }
                _downloads.update { list ->
                    list.map { if (it.id == taskId) it.copy(progress = 1f, status = "Installed", active = false) else it }
                }
                showToast("Installed ${hit.title}")
            }.onFailure { err ->
                _downloads.update { list ->
                    list.map { if (it.id == taskId) it.copy(status = "Failed", active = false) else it }
                }
                showToast("Download failed: ${err.message}", isError = true)
            }
        }
    }

    fun uploadLatestLog(clusterId: Long, onUrl: (String) -> Unit) {
        viewModelScope.launch {
            val content = storage.readLatestLog(clusterId)
            mcLogs.uploadLog(content)
                .onSuccess { url ->
                    showToast("Uploaded to mclo.gs")
                    onUrl(url)
                }
                .onFailure { err ->
                    showToast("Upload failed: ${err.message}", isError = true)
                }
        }
    }

    fun addOfflineAccount(username: String, checkMojang: Boolean) {
        val clean = username.trim()
        if (clean.length !in 3..16) {
            showToast("Username must be 3-16 characters", isError = true)
            return
        }
        viewModelScope.launch {
            val onlineId = if (checkMojang) auth.lookupMojangUsername(clean).getOrNull() else null
            val account = MinecraftAccount(
                id = UUID.randomUUID().toString(),
                username = clean,
                uuid = onlineId ?: auth.offlineUuidFor(clean),
                isMicrosoft = false,
                active = true
            )
            commit { st ->
                st.copy(accounts = st.accounts.map { it.copy(active = false) } + account)
            }
            showToast(if (onlineId != null) "Added $clean (Mojang UUID matched)" else "Added offline account $clean")
        }
    }

    fun startMicrosoftLogin() {
        viewModelScope.launch {
            auth.startMicrosoftDeviceCode()
                .onSuccess { _deviceCode.value = it }
                .onFailure { showToast("Microsoft login error: ${it.message}", isError = true) }
        }
    }

    fun dismissDeviceCode() {
        _deviceCode.value = null
    }

    fun switchAccount(accountId: String) {
        commit { st ->
            st.copy(accounts = st.accounts.map { it.copy(active = it.id == accountId) })
        }
    }

    fun removeAccount(accountId: String) {
        commit { st ->
            val rem = st.accounts.filterNot { it.id == accountId }
            val fixed = if (rem.none { it.active } && rem.isNotEmpty()) {
                rem.mapIndexed { idx, a -> a.copy(active = idx == 0) }
            } else rem
            st.copy(accounts = fixed)
        }
    }

    fun updateActiveAccountSkin(model: String, cape: String) {
        val activeId = activeAccount()?.id ?: return
        commit { st ->
            st.copy(accounts = st.accounts.map {
                if (it.id == activeId) it.copy(skinModel = model, capeName = cape) else it
            })
        }
        showToast("Updated wardrobe profile")
    }

    fun saveCustomTheme(theme: OneThemeDefinition) {
        val cleanId = theme.id.ifBlank { "custom-${System.currentTimeMillis()}" }
        val finalTheme = theme.copy(id = cleanId, builtin = false)
        commit { st ->
            val updated = st.customThemes.filterNot { it.id == cleanId } + finalTheme
            st.copy(customThemes = updated, settings = st.settings.copy(themeId = cleanId))
        }
        showToast("Saved theme ${finalTheme.name}")
    }

    fun toggleRuntimeInstalled(runtimeId: String) {
        val rt = _state.value.javaRuntimes.find { it.id == runtimeId } ?: return
        val taskId = UUID.randomUUID().toString()
        _downloads.update { listOf(DownloadTaskItem(taskId, rt.name, 0f, "Downloading ARM64 JRE...")) + it }
        showToast("Downloading ${rt.name}...")
        viewModelScope.launch {
            val res = installer.downloadAndroidJre(rt.majorVersion) { p ->
                _downloads.update { list ->
                    list.map { if (it.id == taskId) it.copy(progress = p, status = "${(p * 100).toInt()}%") else it }
                }
            }
            res.onSuccess {
                commit { st ->
                    st.copy(javaRuntimes = st.javaRuntimes.map {
                        if (it.id == runtimeId) it.copy(installed = true) else it
                    })
                }
                _downloads.update { list ->
                    list.map { if (it.id == taskId) it.copy(progress = 1f, status = "Installed", active = false) else it }
                }
                showToast("Installed ${rt.name}")
            }.onFailure { err ->
                _downloads.update { list ->
                    list.map { if (it.id == taskId) it.copy(status = "Failed", active = false) else it }
                }
                showToast("JRE download failed: ${err.message}", isError = true)
            }
        }
    }

    fun startBisect(clusterId: Long) {
        val cluster = _state.value.clusters.find { it.id == clusterId } ?: return
        val enabledIds = cluster.mods.filter { it.enabled }.map { it.id }
        if (enabledIds.size < 2) {
            showToast("Need at least 2 enabled mods to bisect", isError = true)
            return
        }
        val half = enabledIds.take(enabledIds.size / 2)
        applyBisectMask(clusterId, half)
        _bisect.value = BisectState(
            active = true,
            clusterId = clusterId,
            remainingModIds = enabledIds,
            activeBatchIds = half,
            step = 1
        )
    }

    fun answerBisect(issueStillHappens: Boolean) {
        val cur = _bisect.value
        if (!cur.active) return
        val nextPool = if (issueStillHappens) cur.activeBatchIds else cur.remainingModIds - cur.activeBatchIds.toSet()
        if (nextPool.size <= 1) {
            val culpritId = nextPool.firstOrNull()
            val culpritName = _state.value.clusters.find { it.id == cur.clusterId }?.mods?.find { it.id == culpritId }?.name
            _bisect.value = cur.copy(active = false, culpritModName = culpritName ?: "Unknown Mod")
            showToast("Problem mod isolated: ${culpritName ?: "Unknown"}")
            return
        }
        val nextHalf = nextPool.take(nextPool.size / 2)
        applyBisectMask(cur.clusterId, nextHalf)
        _bisect.value = cur.copy(
            remainingModIds = nextPool,
            activeBatchIds = nextHalf,
            step = cur.step + 1
        )
    }

    fun cancelBisect() {
        val cur = _bisect.value
        if (cur.clusterId > 0) {
            updateCluster(cur.clusterId) { c ->
                c.copy(mods = c.mods.map { it.copy(enabled = true) })
            }
        }
        _bisect.value = BisectState()
    }

    private fun applyBisectMask(clusterId: Long, enabledBatch: List<String>) {
        val set = enabledBatch.toSet()
        updateCluster(clusterId) { c ->
            c.copy(mods = c.mods.map { it.copy(enabled = it.id in set) })
        }
    }

    fun clearLauncherCache() {
        val freed = storage.clearCache()
        showToast("Cleared ${freed / 1024} KB cache")
    }
}
