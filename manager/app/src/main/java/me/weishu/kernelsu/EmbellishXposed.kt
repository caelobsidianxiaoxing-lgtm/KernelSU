package me.weishu.kernelsu

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * 让 LSPosed 能识别并启用本应用。当前只作为壳的入口，不修改任何宿主。
 */
class EmbellishXposed : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        // UI-only module: no hooks applied yet.
    }
}
