package com.sondaproc.app

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

data class SubprocessUi(
    val tid: Int,
    val parentPid: Int,
    val parentName: String,
    val parentPackage: String,
    val name: String,
    val state: String,
    val cpuTicks: Long,
    val category: String,
    val isAudioRelated: Boolean,
    val killable: Boolean,
    val source: String
)

data class ProcessUi(
    val pid: Int,
    val ppid: Int,
    val uid: Int,
    val name: String,
    val packageName: String,
    val category: String,
    val memoryKb: Long,
    val cpuTicks: Long,
    val threadCount: Int,
    val state: String,
    val isAudioActive: Boolean,
    val audioReason: String?,
    val killable: Boolean,
    val subprocesses: List<SubprocessUi>,
    val source: String,
    val rawJson: JSONObject
)

data class ScanSummaryUi(
    val totalProcesses: Int,
    val totalSubprocesses: Int,
    val audioSuspects: Int,
    val totalMemoryKb: Long,
    val procReadableCount: Int,
    val isMusicPlayingGlobally: Boolean,
    val hasUsageStatsPermission: Boolean,
    val processes: List<ProcessUi>
)

data class KillFeedback(
    val success: Boolean,
    val message: String,
    val fallbackPackage: String? = null
)

class AndroidSystemBridge(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val closedPackageTimestamps = ConcurrentHashMap<String, Long>()

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        if (mode == AppOpsManager.MODE_ALLOWED) return true
        if (mode == AppOpsManager.MODE_DEFAULT) {
            val perm = context.checkCallingOrSelfPermission(
                android.Manifest.permission.PACKAGE_USAGE_STATS
            )
            if (perm == PackageManager.PERMISSION_GRANTED) return true
        }
        // Fallback probe: on some OEM ROMs AppOps returns MODE_DEFAULT even when granted
        return runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val now = System.currentTimeMillis()
            val stats = usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                now - 24 * 60 * 60 * 1000L,
                now
            )
            !stats.isNullOrEmpty()
        }.getOrDefault(false)
    }

    fun openUsageStatsSettings() {
        val directIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching {
            context.startActivity(directIntent)
            true
        }.getOrDefault(false)
        if (!opened) {
            val fallbackIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallbackIntent)
        }
    }

    fun openAppDetailsSettings(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun scanAll(): ScanSummaryUi {
        val hintsArray = JSONArray()
        val seenPackages = HashSet<String>()
        val activeAudioUids = HashSet<Int>()

        // 1. Detect active audio playback sessions (API 26+)
        val isMusicPlaying = runCatching { audioManager.isMusicActive }.getOrDefault(false)
        runCatching {
            audioManager.activePlaybackConfigurations.forEach { cfg ->
                // AudioPlaybackConfiguration has clientUid on newer/hidden APIs via reflection or media usage
                val uid = runCatching {
                    val m = cfg.javaClass.getMethod("getClientUid")
                    m.invoke(cfg) as? Int
                }.getOrNull()
                if (uid != null && uid > 0) {
                    activeAudioUids.add(uid)
                }
            }
        }

        // Map active audio UIDs to packages
        activeAudioUids.forEach { uid ->
            val pkgs = packageManager.getPackagesForUid(uid) ?: emptyArray()
            pkgs.forEach { pkg ->
                if (seenPackages.add(pkg)) {
                    hintsArray.put(
                        buildHint(
                            pid = -1,
                            pkg = pkg,
                            importance = "service",
                            isAudioActive = true,
                            audioDetail = "Sesión de reproducción de audio activa (AudioManager)",
                            memoryKb = 0L,
                            source = "AudioManager"
                        )
                    )
                }
            }
        }

        // 2. Running app processes
        val runningProcs = runCatching { activityManager.runningAppProcesses }.getOrNull().orEmpty()
        for (proc in runningProcs) {
            val pkg = proc.pkgList?.firstOrNull() ?: proc.processName ?: continue
            if (pkg == context.packageName) continue
            val isAudioUid = activeAudioUids.contains(proc.uid)
            val memKb = runCatching {
                val memInfos = activityManager.getProcessMemoryInfo(intArrayOf(proc.pid))
                memInfos.firstOrNull()?.totalPss?.toLong() ?: 0L
            }.getOrDefault(0L)

            val importanceStr = when (proc.importance) {
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND -> "foreground"
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND_SERVICE,
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE -> "service"
                else -> "background"
            }

            seenPackages.add(pkg)
            hintsArray.put(
                buildHint(
                    pid = proc.pid,
                    pkg = pkg,
                    importance = importanceStr,
                    isAudioActive = isAudioUid,
                    audioDetail = if (isAudioUid) "Audio activo detectado en proceso" else null,
                    memoryKb = memKb,
                    source = "ActivityManager"
                )
            )
        }

        // 3. Recently active background apps via UsageStatsManager (when permitted)
        val hasUsage = hasUsageStatsPermission()
        if (hasUsage) {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val end = System.currentTimeMillis()
            val start = end - 45 * 60 * 1000L
            val stats = runCatching {
                usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            }.getOrNull().orEmpty()

            stats.filter { it.lastTimeUsed >= start }
                .sortedByDescending { it.lastTimeUsed }
                .forEach { st ->
                    val pkg = st.packageName ?: return@forEach
                    val closedAt = closedPackageTimestamps[pkg] ?: 0L
                    if (st.lastTimeUsed <= closedAt) return@forEach
                    if (pkg == context.packageName || !seenPackages.add(pkg)) return@forEach
                    hintsArray.put(
                        buildHint(
                            pid = -1,
                            pkg = pkg,
                            importance = "background",
                            isAudioActive = false,
                            audioDetail = null,
                            memoryKb = 0L,
                            source = "UsageStats"
                        )
                    )
                }
        }

        val resultJsonStr = RustCore.scanProcesses(hintsArray.toString(), Process.myPid())
        val root = JSONObject(resultJsonStr)
        val procJsonArr = root.optJSONArray("processes") ?: JSONArray()
        val parsedProcs = ArrayList<ProcessUi>(procJsonArr.length())

        for (i in 0 until procJsonArr.length()) {
            val obj = procJsonArr.getJSONObject(i)
            val subArr = obj.optJSONArray("subprocesses") ?: JSONArray()
            val subs = ArrayList<SubprocessUi>(subArr.length())
            for (j in 0 until subArr.length()) {
                val s = subArr.getJSONObject(j)
                subs.add(
                    SubprocessUi(
                        tid = s.optInt("tid"),
                        parentPid = s.optInt("parent_pid"),
                        parentName = s.optString("parent_name"),
                        parentPackage = s.optString("parent_package"),
                        name = s.optString("name"),
                        state = s.optString("state"),
                        cpuTicks = s.optLong("cpu_ticks"),
                        category = s.optString("category"),
                        isAudioRelated = s.optBoolean("is_audio_related"),
                        killable = s.optBoolean("killable"),
                        source = s.optString("source")
                    )
                )
            }
            parsedProcs.add(
                ProcessUi(
                    pid = obj.optInt("pid"),
                    ppid = obj.optInt("ppid"),
                    uid = obj.optInt("uid"),
                    name = obj.optString("name"),
                    packageName = obj.optString("package_name"),
                    category = obj.optString("category"),
                    memoryKb = obj.optLong("memory_kb"),
                    cpuTicks = obj.optLong("cpu_ticks"),
                    threadCount = obj.optInt("thread_count"),
                    state = obj.optString("state"),
                    isAudioActive = obj.optBoolean("is_audio_active"),
                    audioReason = if (obj.isNull("audio_reason")) null else obj.optString("audio_reason"),
                    killable = obj.optBoolean("killable"),
                    subprocesses = subs,
                    source = obj.optString("source"),
                    rawJson = obj
                )
            )
        }

        return ScanSummaryUi(
            totalProcesses = root.optInt("total_processes"),
            totalSubprocesses = root.optInt("total_subprocesses"),
            audioSuspects = root.optInt("audio_suspects"),
            totalMemoryKb = root.optLong("total_memory_kb"),
            procReadableCount = root.optInt("proc_readable_count"),
            isMusicPlayingGlobally = isMusicPlaying,
            hasUsageStatsPermission = hasUsage,
            processes = parsedProcs
        )
    }

    private fun buildHint(
        pid: Int,
        pkg: String,
        importance: String,
        isAudioActive: Boolean,
        audioDetail: String?,
        memoryKb: Long,
        source: String
    ): JSONObject {
        val appInfo = runCatching { packageManager.getApplicationInfo(pkg, 0) }.getOrNull()
        val label = appInfo?.let { packageManager.getApplicationLabel(it).toString() } ?: pkg
        val isSys = appInfo != null &&
            ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) &&
            ((appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0)

        return JSONObject().apply {
            put("pid", pid)
            put("package_name", pkg)
            put("app_label", label)
            put("importance", importance)
            put("is_audio_active", isAudioActive)
            put("audio_detail", audioDetail ?: JSONObject.NULL)
            put("is_system_app", isSys)
            put("memory_kb", memoryKb)
            put("source", source)
        }
    }

    fun killSingleProcess(proc: ProcessUi): KillFeedback {
        if (proc.category == "audio_media" || proc.isAudioActive) {
            stopBackgroundAudio()
        }
        val raw = RustCore.killProcess(proc.pid, proc.packageName, Process.myPid())
        return handleRustKillResponse(raw, listOf(proc.packageName))
    }

    fun killSingleSubprocess(sub: SubprocessUi): KillFeedback {
        if (sub.isAudioRelated || sub.category == "audio_media") {
            stopBackgroundAudio()
        }
        val raw = RustCore.killSubprocess(
            sub.parentPid,
            sub.tid,
            sub.parentPackage,
            Process.myPid()
        )
        return handleRustKillResponse(raw, listOf(sub.parentPackage))
    }

    fun killCategory(
        processes: List<ProcessUi>,
        categoryKey: String,
        targetKind: String
    ): KillFeedback {
        if (categoryKey == "audio_media") {
            stopBackgroundAudio()
        }
        val arr = JSONArray()
        processes.forEach { arr.put(it.rawJson) }
        val raw = RustCore.killCategory(arr.toString(), categoryKey, targetKind, Process.myPid())
        return handleRustKillResponse(raw, emptyList())
    }

    private fun stopBackgroundAudio() {
        runCatching {
            val focusReq = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .build()
            audioManager.requestAudioFocus(focusReq)
        }
        runCatching {
            val now = SystemClock.uptimeMillis()
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_STOP, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_STOP, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0))
        }
    }

    private fun handleRustKillResponse(
        rawJson: String,
        candidateFallback: List<String>
    ): KillFeedback {
        val obj = JSONObject(rawJson)
        val rustKilled = obj.optInt("killed_count")
        val delegateArr = obj.optJSONArray("needs_android_kill_packages") ?: JSONArray()
        var androidKilled = 0
        var lastPkg: String? = candidateFallback.firstOrNull()
        val now = System.currentTimeMillis()
        val attemptedPkgs = mutableListOf<String>()

        for (i in 0 until delegateArr.length()) {
            val pkg = delegateArr.optString(i)
            if (pkg.isBlank()) continue
            lastPkg = pkg
            attemptedPkgs.add(pkg)
            closedPackageTimestamps[pkg] = now
            runCatching {
                activityManager.killBackgroundProcesses(pkg)
                androidKilled++
            }
            // Attempt root force-stop if device is rooted
            runCatching {
                val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "am force-stop $pkg"))
                p.waitFor()
            }
        }

        if (attemptedPkgs.isNotEmpty()) {
            runCatching { Thread.sleep(120) }
        }

        val runningAfter = runCatching {
            activityManager.runningAppProcesses.orEmpty()
                .flatMap { it.pkgList?.toList().orEmpty() }
                .toSet()
        }.getOrDefault(emptySet())

        val protectedPkg = attemptedPkgs.firstOrNull { runningAfter.contains(it) }
        val totalClosed = rustKilled + androidKilled
        val baseMsg = obj.optString("message")
        val finalMsg = when {
            protectedPkg != null ->
                "Audio/proceso detenido donde fue posible; $protectedPkg sigue protegido por Android como servicio activo. Usa 'Forzar cierre en Ajustes'."
            totalClosed > 0 ->
                "Cierre aplicado a $totalClosed elemento(s) (Rust + Android)."
            else -> baseMsg
        }

        return KillFeedback(
            success = totalClosed > 0,
            message = finalMsg,
            fallbackPackage = protectedPkg ?: if (rustKilled == 0 && totalClosed == 0) lastPkg else null
        )
    }
}
