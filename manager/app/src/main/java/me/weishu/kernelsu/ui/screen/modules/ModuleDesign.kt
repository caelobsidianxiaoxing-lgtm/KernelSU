package me.weishu.kernelsu.ui.screen.modules

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

/**
 * 模块页设计令牌与基础件：Material 与 Miuix 两套风格共用同一套语义。
 *
 * 只使用两种风格各自的公开色彩角色（均已在本工程其它页面使用过），
 * 避免把 Material 的配色带到 Miuix 模式下（旧版详情页的问题）。
 */

/** 与「更多」页一致的页面横向内边距。 */
internal val moduleHorizontalPadding: Dp
    @Composable get() = if (LocalUiMode.current == UiMode.Miuix) 12.dp else 16.dp

internal val moduleSectionSpacing = 12.dp

@Immutable
internal data class ModuleStyle(
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val container: Color,
    val preview: Color,
)

@Composable
internal fun moduleStyle(): ModuleStyle = when (LocalUiMode.current) {
    UiMode.Material -> MaterialTheme.colorScheme.let { c ->
        ModuleStyle(
            onSurface = c.onSurface,
            onSurfaceVariant = c.onSurfaceVariant,
            primary = c.primary,
            onPrimary = c.onPrimary,
            accentContainer = c.secondaryContainer,
            onAccentContainer = c.onSecondaryContainer,
            container = c.surfaceBright,
            preview = c.surfaceVariant.copy(alpha = 0.45f),
        )
    }

    UiMode.Miuix -> MiuixTheme.colorScheme.let { c ->
        ModuleStyle(
            onSurface = c.onSurface,
            onSurfaceVariant = c.onSurfaceVariantSummary,
            primary = c.primary,
            onPrimary = c.onPrimary,
            accentContainer = c.secondaryContainer,
            onAccentContainer = c.onSurface,
            container = c.surfaceContainer,
            preview = c.secondaryContainer.copy(alpha = 0.6f),
        )
    }
}

/** 二级页容器：标题 + 一张整块卡片，两种风格同一结构。 */
@Composable
internal fun ModuleSection(
    title: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val miuix = LocalUiMode.current == UiMode.Miuix
    val style = moduleStyle()

    Column(modifier = modifier.fillMaxWidth()) {
        if (miuix) {
            MiuixText(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = style.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, bottom = 6.dp),
            )
            MiuixCard(
                modifier = Modifier.fillMaxWidth(),
                colors = MiuixCardDefaults.defaultColors(style.container),
            ) {
                Column(Modifier.padding(contentPadding), content = content)
            }
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = style.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = style.container,
                shape = MaterialTheme.shapes.large,
            ) {
                Column(Modifier.padding(contentPadding), content = content)
            }
        }
    }
}

/** 无标题容器：用于大块预览（背景图、拨号盘、液态弹窗等）。 */
@Composable
internal fun ModuleSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    accent: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val style = moduleStyle()
    val miuix = LocalUiMode.current == UiMode.Miuix
    val clickable = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    val container = if (accent) style.accentContainer else style.container
    val rounded = shape ?: RoundedCornerShape(if (miuix) 16.dp else 20.dp)

    if (miuix) {
        MiuixCard(
            modifier = modifier.then(clickable),
            colors = MiuixCardDefaults.defaultColors(container),
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier.then(clickable),
            color = container,
            shape = if (shape == null) MaterialTheme.shapes.large else rounded,
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    }
}

internal enum class ModuleTextSize { Title, Body, Small }

/** 与宿主风格一致的文字：Miuix 走字号体系，Material 走 typography。 */
@Composable
internal fun ModuleText(
    text: String,
    size: ModuleTextSize = ModuleTextSize.Body,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    modifier: Modifier = Modifier,
) {
    val style = moduleStyle()
    val resolved = if (color == Color.Unspecified) style.onSurface else color

    if (LocalUiMode.current == UiMode.Miuix) {
        val fontSize = when (size) {
            ModuleTextSize.Title -> 17.sp
            ModuleTextSize.Body -> 15.sp
            ModuleTextSize.Small -> 12.sp
        }
        MiuixText(
            text = text,
            fontSize = fontSize,
            fontWeight = if (size == ModuleTextSize.Title) FontWeight.Medium else FontWeight.Normal,
            color = resolved,
            modifier = modifier,
        )
    } else {
        val textStyle = when (size) {
            ModuleTextSize.Title -> MaterialTheme.typography.titleMedium
            ModuleTextSize.Body -> MaterialTheme.typography.bodyMedium
            ModuleTextSize.Small -> MaterialTheme.typography.labelSmall
        }
        Text(
            text = text,
            style = textStyle,
            color = resolved,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier,
        )
    }
}

@Composable
internal fun ModuleSlider(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
) {
    val style = moduleStyle()
    val miuix = LocalUiMode.current == UiMode.Miuix
    val percentage = "${(value * 100).roundToInt()}%"

    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (miuix) {
                MiuixText(text = label, fontSize = 15.sp, color = style.onSurface, modifier = Modifier.weight(1f))
                MiuixText(text = percentage, fontSize = 15.sp, color = style.primary)
            } else {
                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(percentage, style = MaterialTheme.typography.labelMedium, color = style.primary)
            }
        }
        Spacer(Modifier.height(if (miuix) 4.dp else 0.dp))
        if (miuix) {
            MiuixSlider(value = value, onValueChange = onChange, valueRange = 0f..1f)
        } else {
            Slider(value = value, onValueChange = onChange)
        }
    }
}

@Composable
internal fun ModuleSwitch(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val style = moduleStyle()
    val miuix = LocalUiMode.current == UiMode.Miuix

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (miuix) {
            MiuixText(text = label, fontSize = 15.sp, color = style.onSurface, modifier = Modifier.weight(1f))
            MiuixSwitch(enabled = true, checked = checked, onCheckedChange = onChange)
        } else {
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

@Composable
internal fun ModuleTextField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
) {
    val style = moduleStyle()
    val miuix = LocalUiMode.current == UiMode.Miuix

    Column(Modifier.fillMaxWidth()) {
        if (miuix) {
            MiuixText(
                text = label,
                fontSize = 13.sp,
                color = style.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, bottom = 4.dp),
            )
            MiuixTextField(
                modifier = Modifier.fillMaxWidth(),
                value = value,
                maxLines = 1,
                onValueChange = onChange,
            )
        } else {
            OutlinedTextField(
                value = value,
                onValueChange = onChange,
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun ModuleImagePicker(
    label: String,
    modifier: Modifier = Modifier,
) {
    val style = moduleStyle()
    val miuix = LocalUiMode.current == UiMode.Miuix

    if (miuix) {
        MiuixCard(
            modifier = modifier.fillMaxWidth().height(140.dp).clickable { },
            colors = MiuixCardDefaults.defaultColors(style.preview),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = style.primary,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(Modifier.size(6.dp))
                MiuixText(text = "点击选择图片", fontSize = 15.sp, color = style.onSurface)
                MiuixText(text = label, fontSize = 12.sp, color = style.onSurfaceVariant)
            }
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth().height(140.dp).clickable { },
            color = style.preview,
            shape = MaterialTheme.shapes.large,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = style.primary,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(Modifier.size(6.dp))
                Text("点击选择图片", style = MaterialTheme.typography.bodyMedium)
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = style.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun ModuleInfoRow(
    label: String,
    value: String,
    maxLines: Int = 1,
) {
    val style = moduleStyle()
    val miuix = LocalUiMode.current == UiMode.Miuix

    Row(modifier = Modifier.fillMaxWidth()) {
        if (miuix) {
            MiuixText(
                text = label,
                fontSize = 14.sp,
                color = style.onSurfaceVariant,
                modifier = Modifier.width(76.dp),
            )
            MiuixText(
                text = value,
                fontSize = 14.sp,
                color = style.onSurface,
                modifier = Modifier.weight(1f),
            )
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = style.onSurfaceVariant,
                modifier = Modifier.width(72.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = style.onSurface,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** 页脚提示：仅 UI 预览。 */
@Composable
internal fun ModuleHint(text: String) {
    val style = moduleStyle()
    if (LocalUiMode.current == UiMode.Miuix) {
        MiuixText(
            text = text,
            fontSize = 12.sp,
            color = style.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp),
        )
    } else {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = style.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp),
        )
    }
}

/**
 * 二级页脚手架：返回 + 标题 + 副标题 + 可滚动内容。
 * 两种风格使用同一套结构与字号，只在配色/字重上跟随各自设计系统。
 */
@Composable
internal fun ModuleDetailScaffold(
    title: String,
    subtitle: String,
    bottomPadding: Dp,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(onBack = onBack)
    val miuix = LocalUiMode.current == UiMode.Miuix
    val style = moduleStyle()
    val background = if (miuix) MiuixTheme.colorScheme.background else MaterialTheme.colorScheme.background
    val horizontal = moduleHorizontalPadding

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回",
                    tint = style.onSurface,
                )
            }
            Column(Modifier.weight(1f)) {
                if (miuix) {
                    MiuixText(text = title, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = style.onSurface)
                    MiuixText(text = subtitle, fontSize = 13.sp, color = style.onSurfaceVariant)
                } else {
                    Text(text = title, style = MaterialTheme.typography.titleLarge, color = style.onSurface)
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = style.onSurfaceVariant)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontal)
                .padding(top = 4.dp, bottom = bottomPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(moduleSectionSpacing),
            content = content,
        )
    }
}
