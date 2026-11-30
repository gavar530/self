package com.jayra.app.service

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import com.jayra.app.data.db.AppUsageHistoryEntity
import java.time.LocalDate
import java.time.ZoneId

data class AppUsageSummary(
    val totalScreenMinutes: Int,
    val instagramMinutes: Int,
    val youtubeMinutes: Int,
    val whatsappMinutes: Int,
    val browserMinutes: Int,
    val topApps: List<AppUsageHistoryEntity>
)

object UsageStatsHelper {

    private val browserPackages = setOf(
        "com.android.chrome", "org.mozilla.firefox", "com.brave.browser",
        "com.opera.browser", "com.microsoft.emmx", "com.sec.android.app.sbrowser"
    )

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun queryTodayUsage(context: Context): AppUsageSummary {
        if (!hasUsageStatsPermission(context)) {
            return AppUsageSummary(0, 0, 0, 0, 0, emptyList())
        }
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val pm = context.packageManager
        val today = LocalDate.now()
        val startMs = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMs = System.currentTimeMillis()
        val dateIso = today.toString()

        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, endMs)
            .orEmpty()
            .groupBy { it.packageName }
            .mapValues { (_, list) -> list.sumOf { it.totalTimeInForeground } }
            .filter { it.value >= 60_000L }

        var totalMin = 0
        var instaMin = 0
        var ytMin = 0
        var waMin = 0
        var browserMin = 0

        val entries = stats.map { (pkg, ms) ->
            val min = (ms / 60_000L).toInt()
            totalMin += min
            when {
                pkg.contains("instagram", ignoreCase = true) -> instaMin += min
                pkg.contains("youtube", ignoreCase = true) -> ytMin += min
                pkg.contains("whatsapp", ignoreCase = true) -> waMin += min
                pkg in browserPackages -> browserMin += min
            }
            val label = runCatching {
                val ai = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(ai).toString()
            }.getOrDefault(pkg.substringAfterLast('.'))

            AppUsageHistoryEntity(
                dateIso = dateIso,
                packageName = pkg,
                appLabel = label,
                usageMinutes = min
            )
        }.sortedByDescending { it.usageMinutes }

        return AppUsageSummary(
            totalScreenMinutes = totalMin,
            instagramMinutes = instaMin,
            youtubeMinutes = ytMin,
            whatsappMinutes = waMin,
            browserMinutes = browserMin,
            topApps = entries.take(15)
        )
    }
}
