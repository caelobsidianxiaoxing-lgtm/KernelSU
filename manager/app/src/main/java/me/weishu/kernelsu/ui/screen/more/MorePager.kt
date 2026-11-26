package me.weishu.kernelsu.ui.screen.more

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Suppress("UNUSED_PARAMETER")
@Composable
fun MorePager(
    bottomInnerPadding: Dp,
    isCurrentPage: Boolean = true,
) {
    when (LocalUiMode.current) {
        UiMode.Miuix -> MoreMiuix(bottomInnerPadding)
        UiMode.Material -> MoreMaterial(bottomInnerPadding)
    }
}

private const val KSU_URL = "https://github.com/tiann/KernelSU"
private const val LSPOSED_URL = "https://github.com/LSPosed/LSPosed"

@Composable
private fun MoreMiuix(bottomPadding: Dp) {
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 16.dp,
            bottom = bottomPadding + 24.dp,
        ),
    ) {
        item {
            Column(Modifier.padding(horizontal = 12.dp)) {
                MiuixText(
                    text = "更多",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onBackground,
                )
                MiuixText(
                    text = "关于与设备信息",
                    fontSize = 14.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                BasicComponent(
                    title = "版本",
                    summary = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                )
                BasicComponent(title = "包名", summary = BuildConfig.APPLICATION_ID)
                BasicComponent(
                    title = "设备",
                    summary = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
                )
                BasicComponent(
                    title = "系统",
                    summary = "Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}",
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { uriHandler.openUri(KSU_URL) },
            ) {
                BasicComponent(
                    title = "KernelSU 项目",
                    summary = "github.com/tiann/KernelSU",
                    endActions = {
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    },
                )
            }
            Spacer(Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { uriHandler.openUri(LSPOSED_URL) },
            ) {
                BasicComponent(
                    title = "LSPosed 项目",
                    summary = "github.com/LSPosed/LSPosed",
                    endActions = {
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun MoreMaterial(bottomPadding: Dp) {
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = bottomPadding + 24.dp,
        ),
    ) {
        item {
            Text(
                text = "更多",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "关于与设备信息",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }

        item {
            SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    SegmentedListItem(
                        headlineContent = { Text("版本") },
                        supportingContent = {
                            Text("${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                        },
                    )
                }
                item {
                    SegmentedListItem(
                        headlineContent = { Text("包名") },
                        supportingContent = { Text(BuildConfig.APPLICATION_ID) },
                    )
                }
                item {
                    SegmentedListItem(
                        headlineContent = { Text("设备") },
                        supportingContent = {
                            Text("${Build.MANUFACTURER} ${Build.MODEL}".trim())
                        },
                    )
                }
                item {
                    SegmentedListItem(
                        headlineContent = { Text("系统") },
                        supportingContent = {
                            Text("Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
                        },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        item {
            SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    SegmentedListItem(
                        onClick = { uriHandler.openUri(KSU_URL) },
                        headlineContent = { Text("KernelSU 项目") },
                        supportingContent = { Text("github.com/tiann/KernelSU") },
                        trailingContent = { Icon(Icons.Filled.OpenInNew, null) },
                    )
                }
                item {
                    SegmentedListItem(
                        onClick = { uriHandler.openUri(LSPOSED_URL) },
                        headlineContent = { Text("LSPosed 项目") },
                        supportingContent = { Text("github.com/LSPosed/LSPosed") },
                        trailingContent = { Icon(Icons.Filled.OpenInNew, null) },
                    )
                }
            }
        }
    }
}
