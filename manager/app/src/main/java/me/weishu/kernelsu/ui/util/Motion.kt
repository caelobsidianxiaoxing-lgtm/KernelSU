package me.weishu.kernelsu.ui.util

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * 读取系统「动画时长缩放」与「过渡动画缩放」。
 * 任一为 0 时视为用户要求减少动画，新增动效必须降级为瞬时切换。
 */
fun motionEnabled(context: Context): Boolean = runCatching {
    val resolver = context.contentResolver
    Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f &&
        Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f) > 0f
}.getOrDefault(true)

@Composable
fun rememberMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) { motionEnabled(context) }
}
