package com.litestream.app

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.litestream.app.model.ScreenRoute
import com.litestream.app.model.ThemeMode
import com.litestream.app.state.LiteStreamViewModel
import com.litestream.app.ui.LiteStreamApp

class MainActivity : ComponentActivity() {

    private val viewModel: LiteStreamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hydrate persisted state from local SharedPreferences store (UX-02)
        viewModel.attachPersistence(applicationContext)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val effectiveDark = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val onDarkMediaTop = uiState.currentRoute is ScreenRoute.Home ||
                uiState.currentRoute is ScreenRoute.Detail ||
                uiState.currentRoute is ScreenRoute.Player

            LaunchedEffect(effectiveDark, onDarkMediaTop, uiState.player.isLandscapeFullscreen) {
                applySystemBarMode(
                    activity = this@MainActivity,
                    darkTheme = effectiveDark,
                    darkStatusIcons = !effectiveDark && !onDarkMediaTop && !uiState.player.isLandscapeFullscreen,
                    fullscreenLandscape = uiState.player.isLandscapeFullscreen
                )
            }

            // Configure API 31+ seamless Auto-PiP when playing (PRD F6)
            LaunchedEffect(uiState.currentRoute, uiState.player.isPlaying, uiState.settings.autoPipOnHome) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val autoEnter = uiState.currentRoute is ScreenRoute.Player &&
                        uiState.player.isPlaying &&
                        uiState.settings.autoPipOnHome
                    setPictureInPictureParams(
                        PictureInPictureParams.Builder()
                            .setAspectRatio(Rational(16, 9))
                            .setAutoEnterEnabled(autoEnter)
                            .build()
                    )
                }
            }

            LiteStreamApp(
                viewModel = viewModel,
                onEnterPictureInPicture = { enterPlayerPip() }
            )
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val state = viewModel.uiState.value
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S &&
            state.currentRoute is ScreenRoute.Player &&
            state.player.isPlaying &&
            state.settings.autoPipOnHome
        ) {
            enterPlayerPip()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setInPictureInPictureMode(isInPictureInPictureMode)
    }

    private fun enterPlayerPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        }
    }

    private fun applySystemBarMode(
        activity: Activity,
        darkTheme: Boolean,
        darkStatusIcons: Boolean,
        fullscreenLandscape: Boolean
    ) {
        val window = activity.window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = darkStatusIcons
        controller.isAppearanceLightNavigationBars = !darkTheme && !fullscreenLandscape

        if (fullscreenLandscape) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            // UX-04 fix: unlock orientation so tablets, foldables, and rotation work naturally
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
