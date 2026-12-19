package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameViewModel
import com.example.game.ScreenRoute
import com.example.ui.screens.BonusMineScreen
import com.example.ui.screens.DaySelectScreen
import com.example.ui.screens.DefeatScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.screens.UpgradesScreen
import com.example.ui.screens.VictoryScreen
import com.example.ui.theme.OtberiPcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            OtberiPcTheme {
                val vm: GameViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()

                AnimatedContent(
                    targetState = state.route,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                    },
                    label = "screen_route",
                    modifier = Modifier.fillMaxSize()
                ) { route ->
                    when (route) {
                        ScreenRoute.Title -> TitleScreen(
                            state = state,
                            onPlayClick = { vm.startDay(state.unlockedDay) },
                            onDaysClick = vm::openDaySelect,
                            onUpgradesClick = vm::openUpgrades,
                            onToggleSound = vm::toggleSound
                        )
                        ScreenRoute.DaySelect -> DaySelectScreen(
                            state = state,
                            onSelectDay = vm::startDay,
                            onBack = vm::goToTitle
                        )
                        ScreenRoute.Upgrades -> UpgradesScreen(
                            state = state,
                            onBuyUpgrade = vm::buyUpgrade,
                            onBack = vm::goToTitle
                        )
                        ScreenRoute.Playing -> GameplayScreen(
                            state = state,
                            onGrabStateChange = vm::setGrabbing,
                            onQuickTapGrab = vm::quickTapGrab,
                            onHideStateChange = vm::setHiding,
                            onUseGadget = vm::useGadget,
                            onPickupClick = vm::collectPickup,
                            onTogglePause = vm::togglePause,
                            onToggleSound = vm::toggleSound,
                            onDismissTutorial = vm::dismissTutorial,
                            onRetry = vm::retryDay,
                            onBackToMenu = vm::goToTitle
                        )
                        ScreenRoute.BonusMine -> BonusMineScreen(
                            state = state,
                            onHitBlock = vm::hitMineBlock,
                            onFinishEarly = vm::skipBonusMine
                        )
                        ScreenRoute.Victory -> VictoryScreen(
                            state = state,
                            onNextDay = vm::nextDay,
                            onUpgrades = vm::openUpgrades,
                            onRetry = vm::retryDay,
                            onMenu = vm::goToTitle
                        )
                        ScreenRoute.Defeat -> DefeatScreen(
                            state = state,
                            onRetry = vm::retryDay,
                            onDays = vm::openDaySelect,
                            onMenu = vm::goToTitle
                        )
                    }
                }
            }
        }
    }
}
