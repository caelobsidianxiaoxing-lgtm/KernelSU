package me.weishu.kernelsu.ui.screen.about

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.util.rememberMotionEnabled

@Composable
fun AboutScreen() {
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current
    val htmlString = stringResource(
        id = R.string.about_source_code,
        "<b><a href=\"https://github.com/tiann/KernelSU\">GitHub</a></b>",
        "<b><a href=\"https://t.me/KernelSU\">Telegram</a></b>"
    )
    val state = AboutUiState(
        title = stringResource(R.string.about),
        appName = stringResource(R.string.app_name),
        versionName = BuildConfig.VERSION_NAME,
        links = extractLinks(htmlString),
    )
    val actions = AboutScreenActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onOpenLink = uriHandler::openUri,
    )

    // 轻量进入：不改变 NavDisplay 的转场，只在内容层做一次 160ms 淡入 + 8dp 上移。
    val motion = rememberMotionEnabled()
    val visibleState = remember { MutableTransitionState(false).apply { targetState = true } }
    val enter = if (motion) {
        fadeIn(tween(160, delayMillis = 40)) +
            slideInVertically(tween(160, delayMillis = 40)) { height -> height / 28 }
    } else {
        EnterTransition.None
    }

    AnimatedVisibility(
        visibleState = visibleState,
        enter = enter,
        exit = ExitTransition.None,
    ) {
        when (LocalUiMode.current) {
            UiMode.Miuix -> AboutScreenMiuix(state, actions)
            UiMode.Material -> AboutScreenMaterial(state, actions)
        }
    }
}
