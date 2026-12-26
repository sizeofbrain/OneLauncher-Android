package com.polyfrost.onelauncher.ui.navigation

object OneRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "app/home"
    const val CLUSTERS = "app/clusters"
    const val CLUSTER_DETAIL = "app/clusters/{clusterId}"
    const val BROWSER = "app/browser"
    const val WARDROBE = "app/wardrobe"
    const val STATS = "app/stats"
    const val SETTINGS = "app/settings"

    fun clusterDetail(clusterId: Long): String = "app/clusters/$clusterId"
}
