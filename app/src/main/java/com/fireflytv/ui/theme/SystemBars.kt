package com.fireflytv.ui.theme

import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * 隐藏状态栏（顶部时间/电量那条）。
 *
 * 为什么不直接在主题里写 android:windowFullscreen：FLAG_FULLSCREEN 在 API 35
 * 已被官方弃用，targetSdk 36 下不能继续依赖旧旗标的行为；WindowInsetsController
 * 是官方推荐的替代路径，compat 层向下覆盖到本项目的 minSdk 23，新旧系统一致。
 *
 * 呼出方式：屏幕边缘上滑会临时显示状态栏，松手几秒后自动缩回 —— 手机/平板上
 * 还能看一眼时间电量；电视盒子没有触摸输入，本来也看不见这条栏。
 */
fun Activity.hideStatusBar() {
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(WindowInsetsCompat.Type.statusBars())
}
