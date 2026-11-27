package me.weishu.kernelsu.ui.screen.modules
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.theme.AppSettings
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.PaletteStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.BasicComponent
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.theme.isInDarkTheme

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private data class ModuleEntry(
    val id: Int,
    val title: String,
    val desc: String,
    val icon: ImageVector,
)

private val moduleEntries = listOf(
    ModuleEntry(1, "游戏侧边栏背景", "左右透明度 · 一图分两栏 · 右栏视频", Icons.Rounded.Gamepad),
    ModuleEntry(2, "背景图与效果", "选图 · 顶部渐变 · 整体透明度 · 原图直用", Icons.Rounded.Wallpaper),
    ModuleEntry(3, "账号区文字/头像", "顶部两行文字 · 左侧头像自动裁圆", Icons.Rounded.AccountCircle),
    ModuleEntry(4, "整个菜单文字更改", "首页条目 · 子页面小字 · 状态文字", Icons.Rounded.TextFields),
    ModuleEntry(5, "关于本机信息", "型号 · 处理器 · 内存 · 存储", Icons.Rounded.Info),
    ModuleEntry(6, "系统卡片修改", "关于本机顶部图 · 系统升级大卡片", Icons.Rounded.SystemUpdate),
    ModuleEntry(7, "点击框透明度", "一级与二三级界面分开调", Icons.Rounded.TouchApp),
    ModuleEntry(8, "超级卡包底图", "右下角划出卡片 · 按资源名换底图", Icons.Rounded.Wallet),
    ModuleEntry(9, "指纹弹窗背景", "支付时液态小弹窗背景图", Icons.Rounded.Fingerprint),
    ModuleEntry(10, "电话拨号界面更改", "键区 · 底部图 · 透明度 · 圆角", Icons.Rounded.Phone),
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun ModuleHubPager(
    bottomInnerPadding: Dp,
    isCurrentPage: Boolean = true,
) {
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val dark = isInDarkTheme()

    // 跟主页/更多/设置使用同一套 KSU 主题，不再单独强制白底。
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        val entry = moduleEntries.firstOrNull { it.id == selected }
        if (entry == null) {
            ModuleMenu(bottomPadding = bottomInnerPadding, onOpen = { selected = it })
        } else {
            ModuleDetail(
                entry = entry,
                bottomPadding = bottomInnerPadding,
                onBack = { selected = null },
            )
        }
    }
}

@Composable
private fun ModuleMenu(bottomPadding: Dp, onOpen: (Int) -> Unit) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> ModuleMenuMiuix(bottomPadding, onOpen)
        UiMode.Material -> ModuleMenuMaterial(bottomPadding, onOpen)
    }
}

@Composable
private fun ModuleMenuMiuix(bottomPadding: Dp, onOpen: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 16.dp,
            bottom = bottomPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 8.dp)) {
                MiuixText(
                    text = "模块",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onBackground,
                )
                MiuixText(
                    text = "外观增强 · 仅 UI 预览，不执行功能",
                    fontSize = 14.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
        item {
            MiuixCard(
                modifier = Modifier.fillMaxWidth(),
                colors = MiuixCardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.secondaryContainer,
                ),
            ) {
                moduleEntries.forEach { item ->
                    BasicComponent(
                        title = item.title,
                        summary = item.desc,
                        onClick = { onOpen(item.id) },
                        startAction = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(end = 6.dp),
                            )
                        },
                        endActions = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleMenuMaterial(bottomPadding: Dp, onOpen: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme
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
    ) {
        item {
            Column {
                Text(
                    text = "模块",
                    style = MaterialTheme.typography.displaySmall,
                    color = scheme.onBackground,
                )
                Text(
                    text = "外观增强 · 仅 UI 预览，不执行功能",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
            }
        }
        item {
            SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
                moduleEntries.forEach { m ->
                    val current = m
                    item {
                        SegmentedListItem(
                            onClick = { onOpen(current.id) },
                            headlineContent = { Text(current.title) },
                            supportingContent = { Text(current.desc) },
                            leadingContent = { Icon(current.icon, null) },
                            trailingContent = { Icon(Icons.Rounded.ChevronRight, null) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleDetail(entry: ModuleEntry, bottomPadding: Dp, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val scheme = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = scheme.onBackground,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = scheme.onBackground,
                    )
                    Text(
                        text = entry.desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            when (entry.id) {
                1 -> GameSidebarUi()
                2 -> BackgroundEffectUi()
                3 -> AccountUi()
                4 -> MenuTextUi()
                5 -> DeviceInfoUi()
                6 -> SystemCardUi()
                7 -> ClickTransparencyUi()
                8 -> SuperCardUi()
                9 -> FingerprintPopupUi()
                else -> DialerUi()
            }
        }

        item {
            Text(
                text = "仅 UI 预览：这里的开关、滑块和选图不会写入系统，也不会修改 OriginOS。",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GameSidebarUi() {
    var leftAlpha by remember { mutableFloatStateOf(0.75f) }
    var rightAlpha by remember { mutableFloatStateOf(0.75f) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f + 0.75f * leftAlpha))
                    .padding(14.dp),
            ) {
                Text("左栏", color = MaterialTheme.colorScheme.onSurface)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f + 0.75f * rightAlpha))
                    .padding(14.dp),
            ) {
                Column {
                    Text("右栏 · 视频", color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.size(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
        ImagePicker("侧边栏背景图（一图分两栏）")
        SliderRow("左栏透明度", leftAlpha) { leftAlpha = it }
        SliderRow("右栏透明度", rightAlpha) { rightAlpha = it }
    }
}

@Composable
private fun BackgroundEffectUi() {
    var topGradient by remember { mutableStateOf(true) }
    var original by remember { mutableStateOf(false) }
    var alpha by remember { mutableFloatStateOf(0.85f) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = if (topGradient) 0.55f else 0.95f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text("背景图预览", color = MaterialTheme.colorScheme.onSurface)
        }
        ImagePicker("背景图")
        SwitchRow("顶部渐变", topGradient) { topGradient = it }
        SliderRow("整体透明度", alpha) { alpha = it }
        SwitchRow("原图直用", original) { original = it }
    }
}

@Composable
private fun AccountUi() {
    var line1 by remember { mutableStateOf("EmbellishVivo") }
    var line2 by remember { mutableStateOf("OriginOS 外观增强") }
    var autoCircle by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(if (autoCircle) CircleShape else RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(line1, style = MaterialTheme.typography.titleMedium)
                    Text(
                        line2,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        TextRow("顶部第一行", line1) { line1 = it }
        TextRow("顶部第二行", line2) { line2 = it }
        SwitchRow("头像自动裁圆", autoCircle) { autoCircle = it }
    }
}

@Composable
private fun MenuTextUi() {
    var home by remember { mutableStateOf("首页") }
    var sub by remember { mutableStateOf("子页面说明") }
    var status by remember { mutableStateOf("已启用") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(home, style = MaterialTheme.typography.titleMedium)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.size(6.dp))
                Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
        TextRow("首页条目", home) { home = it }
        TextRow("子页面小字", sub) { sub = it }
        TextRow("状态文字", status) { status = it }
    }
}

@Composable
private fun DeviceInfoUi() {
    val context = LocalContext.current
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    val stat = StatFs(Environment.getDataDirectory().path)
    val total = stat.totalBytes
    val used = total - stat.availableBytes

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoLine("型号", Build.MODEL)
            InfoLine("处理器", Build.SOC_MODEL.ifBlank { Build.HARDWARE })
            InfoLine("内存", Formatter.formatShortFileSize(context, memory.totalMem))
            InfoLine(
                "存储",
                "${Formatter.formatShortFileSize(context, used)} / ${Formatter.formatShortFileSize(context, total)}",
            )
            InfoLine("系统", "Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
            InfoLine("指纹", Build.FINGERPRINT, maxLines = 2)
        }
    }
}

@Composable
private fun SystemCardUi() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ImagePicker("关于本机顶部图")
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = "系统升级",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "EmbellishVivo OS · 已是最新版本",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("系统升级页大卡片预览", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
private fun ClickTransparencyUi() {
    var first by remember { mutableFloatStateOf(0.35f) }
    var second by remember { mutableFloatStateOf(0.18f) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = first)),
                contentAlignment = Alignment.Center,
            ) { Text("一级界面", color = MaterialTheme.colorScheme.onPrimary) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = second)),
                contentAlignment = Alignment.Center,
            ) { Text("二三级界面", color = MaterialTheme.colorScheme.onSecondary) }
        }
        SliderRow("一级界面透明度", first) { first = it }
        SliderRow("二三级界面透明度", second) { second = it }
    }
}

@Composable
private fun SuperCardUi() {
    var resource by remember { mutableStateOf("super_card_bg") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ImagePicker("超级卡包底图")
        TextRow("资源名", resource) { resource = it }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        ) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .width(220.dp)
                    .height(120.dp),
                shape = RoundedCornerShape(topStart = 26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("超级卡包", style = MaterialTheme.typography.titleMedium)
                    Text(
                        resource,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Text(
            "预览：卡片从右下角划出，底图按资源名替换。",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FingerprintPopupUi() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ImagePicker("指纹弹窗背景图")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier = Modifier
                    .width(260.dp)
                    .height(140.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(42.dp),
                    )
                    Text("指纹支付", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "液态弹窗背景预览",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun DialerUi() {
    var transparency by remember { mutableFloatStateOf(0.35f) }
    var radius by remember { mutableFloatStateOf(18f) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Column(Modifier.padding(12.dp)) {
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")
                    .chunked(3)
                    .forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEach { key ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(key, style = MaterialTheme.typography.titleLarge)
                                }
                            }
                        }
                    }
            }
        }
        ImagePicker("拨号底部背景图")
        SliderRow("整体透明度", transparency) { transparency = it }
        SliderRow("底部图圆角", (radius / 48f).coerceIn(0f, 1f)) { radius = it * 48f }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Column(Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
private fun SliderRow(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.weight(1f))
            Text(
                "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(value = value, onValueChange = onChange)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun TextRow(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ImagePicker(label: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.AddPhotoAlternate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.size(6.dp))
            Text("点击选择图片", style = MaterialTheme.typography.bodyMedium)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, maxLines: Int = 1) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(72.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}
