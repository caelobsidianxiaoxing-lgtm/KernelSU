package me.weishu.kernelsu.ui.screen.modules

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.text.format.Formatter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.util.rememberMotionEnabled
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
    var selected by remember { mutableStateOf<Int?>(null) }
    val motion = rememberMotionEnabled()

    AnimatedContent(
        targetState = selected,
        transitionSpec = {
            if (!motion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                val forward = targetState != null
                val enter = slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { width ->
                    if (forward) width / 6 else -width / 6
                } + fadeIn(tween(220, delayMillis = 60))
                val exit = slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { width ->
                    if (forward) -width / 10 else width / 10
                } + fadeOut(tween(160))
                enter togetherWith exit
            }
        },
        label = "modulePage",
        modifier = Modifier.fillMaxSize(),
    ) { id ->
        if (id == null) {
            ModuleMenu(bottomPadding = bottomInnerPadding, onOpen = { selected = it })
        } else {
            val entry = moduleEntries.firstOrNull { it.id == id } ?: moduleEntries.first()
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
            Column(Modifier.padding(horizontal = 12.dp)) {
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
                colors = MiuixCardDefaults.defaultColors(MiuixTheme.colorScheme.secondaryContainer),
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
                    style = MaterialTheme.typography.headlineMedium,
                    color = scheme.onBackground,
                )
                Text(
                    text = "外观增强 · 仅 UI 预览，不执行功能",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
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
    ModuleDetailScaffold(
        title = entry.title,
        subtitle = entry.desc,
        bottomPadding = bottomPadding,
        onBack = onBack,
    ) {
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
        ModuleHint("仅 UI 预览：这里的开关、滑块和选图不会写入系统，也不会修改 OriginOS。")
    }
}

@Composable
private fun GameSidebarUi() {
    var leftAlpha by remember { mutableFloatStateOf(0.75f) }
    var rightAlpha by remember { mutableFloatStateOf(0.75f) }
    val style = moduleStyle()

    Column(verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing)) {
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
                    .background(style.preview.copy(alpha = 0.25f + 0.75f * leftAlpha))
                    .padding(14.dp),
            ) {
                ModuleText("左栏")
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(style.preview.copy(alpha = 0.25f + 0.75f * rightAlpha))
                    .padding(14.dp),
            ) {
                Column {
                    ModuleText("右栏 · 视频")
                    Spacer(Modifier.size(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = style.primary,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
        ModuleImagePicker("侧边栏背景图（一图分两栏）")
        ModuleSlider("左栏透明度", leftAlpha) { leftAlpha = it }
        ModuleSlider("右栏透明度", rightAlpha) { rightAlpha = it }
    }
}

@Composable
private fun BackgroundEffectUi() {
    var topGradient by remember { mutableStateOf(true) }
    var original by remember { mutableStateOf(false) }
    var alpha by remember { mutableFloatStateOf(0.85f) }
    val style = moduleStyle()

    Column(verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            style.primary.copy(alpha = if (topGradient) 0.55f else 0.95f),
                            style.preview.copy(alpha = alpha),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            ModuleText("背景图预览")
        }
        ModuleImagePicker("背景图")
        ModuleSwitch("顶部渐变", topGradient) { topGradient = it }
        ModuleSlider("整体透明度", alpha) { alpha = it }
        ModuleSwitch("原图直用", original) { original = it }
    }
}

@Composable
private fun AccountUi() {
    var line1 by remember { mutableStateOf("EmbellishVivo") }
    var line2 by remember { mutableStateOf("OriginOS 外观增强") }
    var autoCircle by remember { mutableStateOf(true) }
    val style = moduleStyle()

    Column(verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing)) {
        ModuleSurface(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(if (autoCircle) RoundedCornerShape(28.dp) else RoundedCornerShape(12.dp))
                        .background(style.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = style.onPrimary,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    ModuleText(line1, ModuleTextSize.Title)
                    ModuleText(line2, ModuleTextSize.Small, color = style.onSurfaceVariant)
                }
            }
        }
        ModuleTextField("顶部第一行", line1) { line1 = it }
        ModuleTextField("顶部第二行", line2) { line2 = it }
        ModuleSwitch("头像自动裁圆", autoCircle) { autoCircle = it }
    }
}

@Composable
private fun MenuTextUi() {
    var home by remember { mutableStateOf("首页") }
    var sub by remember { mutableStateOf("子页面说明") }
    var status by remember { mutableStateOf("已启用") }
    val style = moduleStyle()

    Column(verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing)) {
        ModuleSurface(modifier = Modifier.fillMaxWidth()) {
            ModuleText(home, ModuleTextSize.Title)
            ModuleText(sub, ModuleTextSize.Small, color = style.onSurfaceVariant)
            Spacer(Modifier.size(6.dp))
            ModuleText(status, ModuleTextSize.Small, color = style.primary)
        }
        ModuleTextField("首页条目", home) { home = it }
        ModuleTextField("子页面小字", sub) { sub = it }
        ModuleTextField("状态文字", status) { status = it }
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

    ModuleSurface(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ModuleInfoRow("型号", Build.MODEL)
            ModuleInfoRow("处理器", Build.SOC_MODEL.ifBlank { Build.HARDWARE })
            ModuleInfoRow("内存", Formatter.formatShortFileSize(context, memory.totalMem))
            ModuleInfoRow(
                "存储",
                "${Formatter.formatShortFileSize(context, used)} / ${Formatter.formatShortFileSize(context, total)}",
            )
            ModuleInfoRow("系统", "Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
            ModuleInfoRow("指纹", Build.FINGERPRINT, maxLines = 2)
        }
    }
}

@Composable
private fun SystemCardUi() {
    val style = moduleStyle()

    Column(verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing)) {
        ModuleImagePicker("关于本机顶部图")
        ModuleSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            accent = true,
        ) {
            ModuleText("系统升级", ModuleTextSize.Title, color = style.onAccentContainer)
            Spacer(Modifier.size(6.dp))
            ModuleText(
                "EmbellishVivo OS · 已是最新版本",
                ModuleTextSize.Body,
                color = style.onAccentContainer,
            )
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(style.onAccentContainer.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                ModuleText("系统升级页大卡片预览", color = style.onAccentContainer)
            }
        }
    }
}

@Composable
private fun ClickTransparencyUi() {
    var first by remember { mutableFloatStateOf(0.35f) }
    var second by remember { mutableFloatStateOf(0.18f) }
    val style = moduleStyle()

    Column(verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(style.primary.copy(alpha = first)),
                contentAlignment = Alignment.Center,
            ) {
                ModuleText("一级界面", color = style.onPrimary)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(style.accentContainer.copy(alpha = second)),
                contentAlignment = Alignment.Center,
            ) {
                ModuleText("二三级界面", color = style.onAccentContainer)
            }
        }
        ModuleSlider("一级界面透明度", first) { first = it }
        ModuleSlider("二三级界面透明度", second) { second = it }
    }
}

@Composable
private fun SuperCardUi() {
    var resource by remember { mutableStateOf("super_card_bg") }
    val style = moduleStyle()

    Column(verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing)) {
        ModuleImagePicker("超级卡包底图")
        ModuleTextField("资源名", resource) { resource = it }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(style.preview),
        ) {
            ModuleSurface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .width(220.dp)
                    .height(120.dp),
                shape = RoundedCornerShape(topStart = 26.dp),
            ) {
                ModuleText("超级卡包", ModuleTextSize.Title)
                ModuleText(
                    resource,
                    ModuleTextSize.Small,
                    color = style.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        ModuleText(
            "预览：卡片从右下角划出，底图按资源名替换。",
            ModuleTextSize.Small,
            color = style.onSurfaceVariant,
        )
    }
}

@Composable
private fun FingerprintPopupUi() {
    val style = moduleStyle()

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        ModuleSurface(
            modifier = Modifier
                .width(260.dp)
                .height(140.dp),
            shape = RoundedCornerShape(28.dp),
            contentPadding = PaddingValues(0.dp),
            accent = true,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Fingerprint,
                    contentDescription = null,
                    tint = style.onAccentContainer,
                    modifier = Modifier.size(42.dp),
                )
                ModuleText("指纹支付", ModuleTextSize.Title, color = style.onAccentContainer)
                ModuleText(
                    "液态弹窗背景预览",
                    ModuleTextSize.Small,
                    color = style.onAccentContainer,
                )
            }
        }
    }
}

@Composable
private fun DialerUi() {
    var transparency by remember { mutableFloatStateOf(0.35f) }
    var radius by remember { mutableFloatStateOf(18f) }

    Column(verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing)) {
        ModuleSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
        ) {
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
                                ModuleText(key, ModuleTextSize.Title)
                            }
                        }
                    }
                }
        }
        ModuleImagePicker("拨号底部背景图")
        ModuleSlider("整体透明度", transparency) { transparency = it }
        ModuleSlider("底部图圆角", (radius / 48f).coerceIn(0f, 1f)) { radius = it * 48f }
    }
}
