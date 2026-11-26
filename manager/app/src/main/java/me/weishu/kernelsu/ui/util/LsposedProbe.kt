package me.weishu.kernelsu.ui.util

import android.content.Context
import java.io.File

/** 只读 /proc/self/maps 与包名，不依赖内核。 */
object LsposedProbe {

    private const val MANAGER = "org.lsposed.manager"
    private val MARKERS = listOf("lspd", "XposedBridge", "LSPosed")

    fun detect(context: Context): Pair<Boolean, String> {
        val hit = runCatching {
            File("/proc/self/maps").useLines { lines ->
                lines.firstOrNull { line ->
                    MARKERS.any { marker -> line.contains(marker, ignoreCase = true) }
                }
            }
        }.getOrNull()

        @Suppress("DEPRECATION")
        val manager = runCatching {
            context.packageManager.getPackageInfo(MANAGER, 0)
        }.isSuccess

        return when {
            hit != null -> true to hit.trim().take(120)
            manager -> true to "已安装 $MANAGER"
            else -> false to "未发现 lspd / XposedBridge"
        }
    }
}
