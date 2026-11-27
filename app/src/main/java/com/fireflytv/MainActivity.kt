package com.fireflytv

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.fireflytv.ui.screens.PlayerScreen
import com.fireflytv.ui.screens.SettingsActivity
import com.fireflytv.ui.theme.FireflyTVTheme
import com.fireflytv.ui.theme.hideStatusBar
import com.fireflytv.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    // MainViewModel 是 AndroidViewModel，Activity 的默认工厂就能创建，不需要自定义 Factory。
    // 这里与 PlayerScreen 里的 viewModel() 拿到的是同一个实例（同作用域、同默认 key）。
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 隐藏状态栏。放在 setContent 之前，首帧就已经是无状态栏的画面，不会闪。
        hideStatusBar()
        // 播放页必须常亮。原生播放器模式下 PlayerView 自己会处理，但 WebView 模式下
        // 没有任何 View 会帮我们保持常亮，所以统一在窗口层加，两条链路都覆盖。
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            FireflyTVTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    PlayerScreen(
                        onOpenSettings = { openSettings() }
                    )
                }
            }
        }
    }

    // 回到桌面或进入设置页时暂停播放，回来再继续
    override fun onStart() {
        super.onStart()
        viewModel.onForegroundChanged(true)
    }

    override fun onStop() {
        viewModel.onForegroundChanged(false)
        super.onStop()
    }

    /**
     * 兜底处理。能走到这里说明按键没有被 Compose 消费 —— 通常是焦点丢了，
     * 或者部分盒子在系统层吞掉了菜单键。
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_MENU && event?.repeatCount == 0) {
            viewModel.toggleMenu()
            return true
        }
        // 媒体键兜底：部分盒子上 PlayerView / X5 WebView 会先吃掉这些键，
        // 走到这里说明 Compose 层没拿到。只在真正没被消费时才处理，不会重复切换。
        if (event?.repeatCount == 0) {
            when (keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                    viewModel.togglePlayPause()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    if (viewModel.uiState.value.isPaused) viewModel.togglePlayPause()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    if (!viewModel.uiState.value.isPaused) viewModel.togglePlayPause()
                    return true
                }
            }
        }
        // 请求播放界面重新拿回焦点，否则之后每次按键都会失效
        viewModel.requestFocusRecovery()
        return super.onKeyDown(keyCode, event)
    }

    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }
}
