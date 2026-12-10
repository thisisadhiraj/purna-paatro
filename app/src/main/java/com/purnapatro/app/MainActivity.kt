package com.purnapatro.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.purnapatro.app.ui.components.BottomNavTab
import com.purnapatro.app.ui.components.BottomPillBar
import com.purnapatro.app.ui.components.SplashScreen
import com.purnapatro.app.ui.components.TopHeader
import com.purnapatro.app.ui.screens.CalendarScreen
import com.purnapatro.app.ui.screens.DateConverterScreen
import com.purnapatro.app.ui.screens.JyotishScreen
import com.purnapatro.app.ui.screens.MarketNewsScreen
import com.purnapatro.app.ui.screens.MarketSectionMode
import com.purnapatro.app.ui.screens.SaitScreen
import com.purnapatro.app.ui.theme.PatroColors
import com.purnapatro.app.ui.theme.PurnaPatroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PurnaPatroTheme {
                PurnaPatroAppRoot()
            }
        }
    }
}

@Composable
fun PurnaPatroAppRoot() {
    var showSplash by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(BottomNavTab.CALENDAR) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PatroColors.BackgroundGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopHeader(
                activeTab = activeTab,
                onSelectTab = { activeTab = it }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Crossfade(
                    targetState = activeTab,
                    animationSpec = tween(durationMillis = 180),
                    label = "screen_crossfade"
                ) { tab ->
                    when (tab) {
                        BottomNavTab.CALENDAR -> CalendarScreen(onNavigateTab = { activeTab = it })
                        BottomNavTab.CONVERTER -> DateConverterScreen()
                        BottomNavTab.SAIT -> SaitScreen()
                        BottomNavTab.JYOTISH -> JyotishScreen()
                        BottomNavTab.BAJAR -> MarketNewsScreen(mode = MarketSectionMode.MARKET)
                        BottomNavTab.SAMACHAR -> MarketNewsScreen(mode = MarketSectionMode.NEWS)
                    }
                }
            }

            BottomPillBar(
                activeTab = activeTab,
                onSelectTab = { activeTab = it }
            )
        }
    }
}
