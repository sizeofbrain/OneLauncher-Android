package com.polyfrost.onelauncher.data

import android.content.Context
import android.content.Intent
import android.os.Build
import com.polyfrost.onelauncher.GameActivity

class AndroidGameLauncher(
    private val context: Context,
    private val storage: StorageRepository
) {
    private val knownBridgePackages = listOf(
        "net.kdt.pojavlaunch",
        "git.artdeell.mojo",
        "com.tungsten.fcl",
        "com.movtery.zalithlauncher"
    )

    fun detectExternalBridge(): String? {
        val pm = context.packageManager
        return knownBridgePackages.firstOrNull { pkg ->
            runCatching { pm.getPackageInfo(pkg, 0) }.isSuccess
        }
    }

    fun openGameActivity(clusterId: Long) {
        val intent = Intent(context, GameActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("cluster_id", clusterId)
        }
        context.startActivity(intent)
    }

    fun launchExternalBridge(cluster: ClusterInstance): Boolean {
        val pkg = detectExternalBridge() ?: return false
        val dir = storage.instanceDir(cluster.id)
        val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("oneclient_instance_path", dir.absolutePath)
            putExtra("oneclient_mc_version", cluster.mcVersion)
            putExtra("oneclient_renderer", cluster.renderer.name)
            putExtra("oneclient_api", Build.VERSION.SDK_INT)
        } ?: return false
        context.startActivity(launchIntent)
        return true
    }
}
