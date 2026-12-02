package com.taksssss.carone

import android.graphics.Insets
import android.os.Build
import android.view.WindowInsets

/**
 * 隔离 WindowInsets.Type（API 30+）的类型引用。
 *
 * 直接调用 WindowInsets.Type.systemBars() 的类在 API 29 上可能在类校验阶段
 * 就去找不存在的方法（比 try-catch 更早发生）。本对象把 API 30 的类型引用
 * 单独圈起来，低版本走旧 API，避免校验期失败。
 */
internal object InsetsCompat {

    /** systemBars + displayCutout 的四边 inset；API 30+ 用 Type，低版本退回系统栏粗算。 */
    fun systemBars(insets: WindowInsets): Insets =
        if (Build.VERSION.SDK_INT >= 30) {
            Bars30.systemBars(insets)
        } else {
            legacy(insets)
        }

    /** 仅 navigationBars 的 inset；低版本退回底部系统栏高度。 */
    fun navigationBars(insets: WindowInsets): Insets =
        if (Build.VERSION.SDK_INT >= 30) {
            Bars30.navigationBars(insets)
        } else {
            legacy(insets)
        }

    /** systemGestures 的 inset；低版本返回 0。 */
    fun systemGestures(insets: WindowInsets): Insets =
        if (Build.VERSION.SDK_INT >= 30) {
            Bars30.systemGestures(insets)
        } else {
            NONE
        }

    /** 仅 ime 的 inset；低版本返回 0（调用方有 InputMethodManager 兜底）。 */
    fun ime(insets: WindowInsets): Insets =
        if (Build.VERSION.SDK_INT >= 30) {
            Bars30.ime(insets)
        } else {
            NONE
        }

    /** systemBars + displayCutout，供浏览器页 edge-to-edge 使用。 */
    fun browserBars(insets: WindowInsets): Insets =
        if (Build.VERSION.SDK_INT >= 30) {
            Bars30.browserBars(insets)
        } else {
            legacy(insets)
        }

    private fun legacy(insets: WindowInsets): Insets =
        Insets.of(
            insets.systemWindowInsetLeft,
            insets.systemWindowInsetTop,
            insets.systemWindowInsetRight,
            insets.systemWindowInsetBottom
        )

    private val NONE: Insets = Insets.of(0, 0, 0, 0)

    /** API 30+ 的类型引用单独放这里，低版本不加载本类。 */
    private object Bars30 {
        fun systemBars(i: WindowInsets): Insets =
            i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())

        fun navigationBars(i: WindowInsets): Insets =
            i.getInsets(WindowInsets.Type.navigationBars())

        fun systemGestures(i: WindowInsets): Insets =
            i.getInsets(WindowInsets.Type.systemGestures())

        fun ime(i: WindowInsets): Insets =
            i.getInsets(WindowInsets.Type.ime())

        fun browserBars(i: WindowInsets): Insets =
            i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
    }
}
