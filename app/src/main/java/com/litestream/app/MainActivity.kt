package com.litestream.app

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.litestream.app.model.ScreenRoute
import com.litestream.app.state.LiteStreamViewModel
import com.litestream.app.ui.LiteStreamApp

class MainActivity : ComponentActivity() {

    private val viewModel: LiteStreamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val onDarkMediaTop = uiState.currentRoute is ScreenRoute.Home ||
                uiState.currentRoute is ScreenRoute.Detail ||
                uiState.currentRoute is ScreenRoute.Player

            LaunchedEffect(uiState.isDarkTheme, onDarkMediaTop, uiState.player.isLandscapeFullscreen) {
                applySystemBarMode(
                    activity = this@MainActivity,
                    darkTheme = uiState.isDarkTheme,
                    darkStatusIcons = !uiState.isDarkTheme && !onDarkMediaTop && !uiState.player.isLandscapeFullscreen,
                    fullscreenLandscape = uiState.player.isLandscapeFullscreen
                )
            }

            LiteStreamApp(
                viewModel = viewModel,
                onEnterPictureInPicture = { enterPlayerPip() }
            )
        }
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
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
