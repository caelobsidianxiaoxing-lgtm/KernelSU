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
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
 * 主页大卡片：只显示 LSPosed 注入检测，不读取内核版本/内核状态。
 * 没有 KSU 内核时也能正常显示。
 */
@Composable
fun LspStatusCard(
    state: HomeUiState,
    modifier: Modifier = Modifier,
) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        val injected = state.lsposedInjected
        val green = if (dark) Color(0xFF3DDC84) else Color(0xFF1B7F4C)
        val amber = if (dark) Color(0xFFFFC857) else Color(0xFFB26A00)

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (injected) {
                    green.copy(alpha = if (dark) 0.20f else 0.14f)
                } else {
                    amber.copy(alpha = if (dark) 0.18f else 0.12f)
                },
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = if (injected) green else amber,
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
                        text = if (injected) "已注入" else "未检测到注入",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (injected) green else amber,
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
                }
                if (injected) {
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "✓",
                        fontSize = 56.sp,
                        lineHeight = 56.sp,
                        fontWeight = FontWeight.Black,
                        color = green,
                    )
                }
            }
        }
    }
}
