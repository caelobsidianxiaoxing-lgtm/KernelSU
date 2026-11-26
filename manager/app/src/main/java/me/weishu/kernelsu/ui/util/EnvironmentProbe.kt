package me.weishu.kernelsu.ui.util

import android.content.Context
import java.io.File
import java.util.concurrent.TimeUnit

data class EnvironmentResult(
    val rootGranted: Boolean,
    val rootDetail: String,
    val lsposed: Boolean,
    val lsposedDetail: String,
)

/**
 * 不依赖 KSU 内核的一次性环境检测：
 * - su -c id -u 拿 uid=0；
 * - /proc/self/maps + LSPosed 管理器包名；
 * - root 可用时再查 /data/adb/lspd、模块目录和 lspd 进程。
 */
object EnvironmentProbe {

    private const val MANAGER = "org.lsposed.manager"
    private val MARKERS = listOf("lspd", "XposedBridge", "LSPosed")

    fun detect(context: Context): EnvironmentResult {
        val mapsHit = runCatching {
            File("/proc/self/maps").useLines { lines ->
                lines.firstOrNull { line ->
                    MARKERS.any { marker -> line.contains(marker, ignoreCase = true) }
                }
            }
        }.getOrNull()

        @Suppress("DEPRECATION")
        val managerInstalled = runCatching {
            context.packageManager.getPackageInfo(MANAGER, 0)
        }.isSuccess

        val shell = runSuShell()
        val rootGranted = shell.lines().any { it.trim() == "0" }
        val rootSeen = shell.contains("uid=0")
        val root = rootGranted || rootSeen

        val lspByRoot = shell.contains("LSPD_DIR") ||
            shell.contains("LSPD_MOD") ||
            shell.contains("LSPD_PROC")
        val lsposed = mapsHit != null || managerInstalled || lspByRoot

        val rootDetail = when {
            root -> "uid=0 · su 已授权"
            shell.isBlank() -> "su 无返回：未授权或检测超时"
            else -> shell.trim().lineSequence().firstOrNull().orEmpty().take(80)
                .ifBlank { "su 未授权" }
        }

        val lspDetail = when {
            mapsHit != null -> mapsHit.trim().take(120)
            lspByRoot && shell.contains("LSPD_PROC") -> "lspd 进程运行中"
            lspByRoot -> "LSPosed 模块目录存在"
            managerInstalled -> "已安装 $MANAGER"
            else -> "未发现 lspd / XposedBridge / LSPosed 管理器"
        }

        return EnvironmentResult(
            rootGranted = root,
            rootDetail = rootDetail,
            lsposed = lsposed,
            lsposedDetail = lspDetail,
        )
    }

    private fun runSuShell(): String {
        val process = runCatching {
            ProcessBuilder(
                "su",
                "-c",
                "id -u; " +
                    "[ -d /data/adb/lspd ] && echo LSPD_DIR; " +
                    "[ -d /data/adb/modules/lsposed ] && echo LSPD_MOD; " +
                    "[ -d /data/adb/modules/zygisk_lsposed ] && echo LSPD_MOD; " +
                    "pidof lspd >/dev/null 2>&1 && echo LSPD_PROC",
            ).redirectErrorStream(true).start()
        }.getOrNull() ?: return ""

        val finished = runCatching {
            process.waitFor(8, TimeUnit.SECONDS)
        }.getOrDefault(false)

        if (!finished) {
            process.destroyForcibly()
            return ""
        }

        return runCatching {
            process.inputStream.bufferedReader().use { it.readText() }.trim()
        }.getOrDefault("")
    }
}
