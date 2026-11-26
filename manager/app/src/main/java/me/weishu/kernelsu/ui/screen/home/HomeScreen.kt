package me.weishu.kernelsu.ui.screen.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import me.weishu.kernelsu.ui.navigation3.Navigator

/**
 * 壳化主页：不创建 HomeViewModel，不读取 KSU 服务状态，
 * 只做 Root + LSPosed 的一次性环境检测。
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun HomePager(
    navigator: Navigator,
    bottomInnerPadding: Dp,
    isCurrentPage: Boolean = true,
) {
    EnvironmentHomeScreen(bottomInnerPadding)
}
