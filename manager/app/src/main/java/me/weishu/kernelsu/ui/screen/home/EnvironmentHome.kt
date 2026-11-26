package me.weishu.kernelsu.ui.screen.home

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import java.io.File
import java.util.concurrent.TimeUnit

enum class RootStatus { CHECKING, GRANTED, DENIED, TIMEOUT }

data class EnvUiState(
    val checking: Boolean = true,
    val root: RootStatus = RootStatus.CHECKING,
    val rootDetail: String = "正在检测 su / uid=0",
    val lsposed: Boolean = false,
    val lsposedDetail: String = "正在扫描 /proc/self/maps",
    val manufacturer: String = "",
    val model: String = "",
    val kernel: String = "",
    val fingerprint: String = "",
)

/**
 * 只做一次性检测：su、/proc/self/maps、LSPosed 管理器包名。
 * 不创建任何 ServiceConnection，不依赖 KernelSU 服务。
 */
class EnvironmentViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(EnvUiState())
    val state = _state.asStateFlow()

    private var job: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            _state.update {
                it.copy(
                    checking = true,
                    root = RootStatus.CHECKING,
                    rootDetail = "正在检测 su / uid=0",
                    lsposedDetail = "正在扫描 /proc/self/maps",
                )
            }

            val context = getApplication<Application>()
            val next = withContext(Dispatchers.IO) {
                val (root, rootDetail) = probeRoot()
                val (lsposed, lsposedDetail) = probeLsposed(context)
                EnvUiState(
                    checking = false,
                    root = root,
                    rootDetail = rootDetail,
                    lsposed = lsposed,
                    lsposedDetail = lsposedDetail,
                    manufacturer = Build.MANUFACTURER.orEmpty(),
                    model = Build.MODEL.orEmpty(),
                    kernel = System.getProperty("os.version").orEmpty(),
                    fingerprint = Build.FINGERPRINT.orEmpty(),
                )
            }
            _state.value = next
        }
    }

    private fun probeRoot(): Pair<RootStatus, String> {
        val process = runCatching {
            ProcessBuilder("su", "-c", "id -u")
                .redirectErrorStream(true)
                .start()
        }.getOrNull() ?: return RootStatus.DENIED to "无法启动 su，设备可能未 Root"

        val finished = runCatching {
            process.waitFor(3, TimeUnit.SECONDS)
        }.getOrDefault(false)

        if (!finished) {
            process.destroyForcibly()
            return RootStatus.TIMEOUT to "su 在 3 秒内没有返回"
        }

        val output = runCatching {
            process.inputStream.bufferedReader().use { it.readText() }.trim()
        }.getOrDefault("")

        val uid = output.lineSequence().mapNotNull { line ->
            val text = line.trim()
            when {
                text.toIntOrNull() != null -> text.toIntOrNull()
                text.startsWith("uid=") -> text.removePrefix("uid=")
                    .takeWhile { it.isDigit() }
                    .toIntOrNull()

                else -> null
            }
        }.firstOrNull()

        return if (uid == 0) {
            RootStatus.GRANTED to "uid=0 · su 正常"
        } else {
            RootStatus.DENIED to output.take(80).ifBlank { "su 被拒绝授权" }
        }
    }

    private fun probeLsposed(context: Context): Pair<Boolean, String> {
        val markers = listOf("lspd", "XposedBridge", "LSPosed")
        val mapsHit = runCatching {
            File("/proc/self/maps").useLines { lines ->
                lines.firstOrNull { line ->
                    markers.any { marker -> line.contains(marker, ignoreCase = true) }
                }
            }
        }.getOrNull()

        @Suppress("DEPRECATION")
        val managerInstalled = runCatching {
            context.packageManager.getPackageInfo("org.lsposed.manager", 0)
        }.isSuccess

        return when {
            mapsHit != null -> true to mapsHit.trim().take(100)
            managerInstalled -> true to "已安装 org.lsposed.manager"
            else -> false to "未发现 lspd / XposedBridge"
        }
    }
}

@Composable
fun EnvironmentHomeScreen(bottomPadding: Dp) {
    val viewModel: EnvironmentViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val dark = isSystemInDarkTheme()

    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        val miuix = LocalUiMode.current == UiMode.Miuix
        val scheme = MaterialTheme.colorScheme
        val bothReady = state.root == RootStatus.GRANTED && state.lsposed
        val rootOnly = state.root == RootStatus.GRANTED && !state.lsposed
        val successGreen = if (miuix) {
            if (dark) Color(0xFF2E7D5B) else Color(0xFF1B5E20)
        } else {
            if (dark) Color(0xFF3DDC84) else Color(0xFF1B7F4C)
        }
        val warningAmber = if (dark) Color(0xFFFFC857) else Color(0xFFB26A00)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(scheme.background)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = bottomPadding + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "EmbellishVivo",
                        style = MaterialTheme.typography.displaySmall,
                        color = scheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "本机状态 · Root / LSPosed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            item {
                val headline = when {
                    bothReady -> "系统环境就绪"
                    rootOnly -> "已 Root · 未检测到 LSPosed"
                    state.root == RootStatus.TIMEOUT -> "Root 检测超时"
                    state.root == RootStatus.DENIED -> "未获得 Root"
                    else -> "正在检测…"
                }
                val toneColor = when {
                    bothReady -> successGreen
                    rootOnly -> warningAmber
                    state.root == RootStatus.CHECKING -> scheme.onSurfaceVariant
                    else -> scheme.error
                }
                Card(
                    shape = RoundedCornerShape(if (miuix) 28.dp else 20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            bothReady -> successGreen.copy(alpha = if (dark) 0.20f else 0.14f)
                            rootOnly -> warningAmber.copy(alpha = if (dark) 0.18f else 0.12f)
                            else -> scheme.surfaceContainerHigh
                        },
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (miuix) 0.dp else 3.dp),
                ) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "系统环境检测",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = scheme.onSurface,
                                )
                                Text(
                                    text = if (bothReady) "Root 与 LSPosed 注入均已通过" else "一次性检测，不建立后台服务",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                            if (state.checking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = scheme.primary,
                                )
                            } else {
                                IconButton(onClick = viewModel::refresh) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "重新检测",
                                        tint = scheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        DividerLine()

                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when {
                                    bothReady -> Icons.Rounded.CheckCircle
                                    rootOnly -> Icons.Rounded.HourglassEmpty
                                    state.root == RootStatus.CHECKING -> Icons.Rounded.Security
                                    else -> Icons.Rounded.ErrorOutline
                                },
                                contentDescription = null,
                                tint = toneColor,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = headline,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (bothReady) successGreen else scheme.onSurface,
                                    fontWeight = if (bothReady) FontWeight.Bold else FontWeight.Medium,
                                )
                                Text(
                                    text = "Root: ${state.rootDetail}    LSPosed: ${if (state.lsposed) "已检测" else "未检测"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant,
                                )
                                if (!bothReady && state.lsposedDetail.isNotBlank()) {
                                    Text(
                                        text = state.lsposedDetail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (bothReady) {
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "✓",
                                    fontSize = 64.sp,
                                    lineHeight = 64.sp,
                                    fontWeight = FontWeight.Black,
                                    color = successGreen,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(if (miuix) 28.dp else 20.dp),
                    colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerHigh),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (miuix) 0.dp else 3.dp),
                ) {
                    InfoRow(Icons.Rounded.Memory, "内核版本", state.kernel.ifBlank { "未知" })
                    DividerLine()
                    InfoRow(
                        Icons.Rounded.Smartphone,
                        "设备型号",
                        "${state.manufacturer} ${state.model}".trim().ifBlank { "未知" },
                    )
                    DividerLine()
                    InfoRow(Icons.Rounded.Android, "系统版本", "Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
                    DividerLine()
                    InfoRow(
                        Icons.Rounded.Fingerprint,
                        "系统指纹",
                        state.fingerprint.ifBlank { "未知" },
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Composable
private fun DividerLine() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 46.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    value: String,
    maxLines: Int = 1,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.width(190.dp),
        )
    }
}
