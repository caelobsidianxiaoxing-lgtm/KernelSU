package me.weishu.kernelsu.ui.screen.home

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 主页大卡片：LSP 注入 + Root 权限，两者任一缺失都显示黄色警告。
 * 不读取 KSU 内核状态；没有 KSU 内核也能检测。
 */
@Composable
fun LspStatusCard(
    state: HomeUiState,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit = {},
) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        val lsp = state.lsposedInjected
        val root = state.rootGranted
        val bothReady = lsp && root
        val green = if (dark) Color(0xFF3DDC84) else Color(0xFF1B7F4C)
        val amber = if (dark) Color(0xFFFFC857) else Color(0xFFB26A00)

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (bothReady) {
                    green.copy(alpha = if (dark) 0.20f else 0.14f)
                } else {
                    amber.copy(alpha = if (dark) 0.18f else 0.12f)
                },
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 16.dp, end = 8.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = if (bothReady) green else amber,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "LSP 检测注入",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (lsp) "LSPosed：已注入" else "LSPosed：未检测到注入",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (lsp) green else amber,
                        fontWeight = FontWeight.Medium,
                    )
                    if (state.lsposedEvidence.isNotBlank()) {
                        Text(
                            text = state.lsposedEvidence,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = if (root) "Root：已授权 · uid=0" else "Root：未授权",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (root) green else amber,
                        fontWeight = FontWeight.Medium,
                    )
                    if (!root && state.rootDetail.isNotBlank()) {
                        Text(
                            text = state.rootDetail,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (bothReady) {
                    Text(
                        text = "✓",
                        fontSize = 56.sp,
                        lineHeight = 56.sp,
                        fontWeight = FontWeight.Black,
                        color = green,
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "重新检测",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
