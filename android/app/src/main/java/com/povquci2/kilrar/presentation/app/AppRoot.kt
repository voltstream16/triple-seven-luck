package com.povquci2.kilrar.presentation.app

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.povquci2.kilrar.core.config.GameConfig
import com.povquci2.kilrar.core.di.AppViewModelFactory
import com.povquci2.kilrar.core.navigation.Screen
import com.povquci2.kilrar.core.theme.CircuitBase
import com.povquci2.kilrar.presentation.collection.CollectionRoute
import com.povquci2.kilrar.presentation.game.GameRoute
import com.povquci2.kilrar.presentation.levelmap.LevelMapRoute
import com.povquci2.kilrar.presentation.menu.MenuRoute
import com.povquci2.kilrar.presentation.missions.MissionsRoute
import com.povquci2.kilrar.presentation.result.ResultRoute
import com.povquci2.kilrar.presentation.settings.SettingsRoute
import com.povquci2.kilrar.presentation.splash.SplashRoute
import com.povquci2.kilrar.presentation.tutorial.TutorialRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val forward by appViewModel.forward.collectAsStateWithLifecycle()
    val activity = LocalActivity.current

    BackHandler(enabled = screen != Screen.Splash) {
        if (!appViewModel.back()) activity?.finish()
    }

    Box(modifier = Modifier.fillMaxSize().background(CircuitBase)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (initialState == Screen.Splash || targetState == Screen.Splash) {
                    fadeIn(tween(GameConfig.FADE_DURATION_MS)) togetherWith
                        fadeOut(tween(GameConfig.FADE_DURATION_MS))
                } else {
                    val direction = if (forward) 1 else -1
                    (fadeIn(tween(GameConfig.SCREEN_SLIDE_MS)) +
                        slideInHorizontally(tween(GameConfig.SCREEN_SLIDE_MS)) { full ->
                            direction * full / 6
                        }) togetherWith
                        (fadeOut(tween(GameConfig.SCREEN_SLIDE_MS)) +
                            slideOutHorizontally(tween(GameConfig.SCREEN_SLIDE_MS)) { full ->
                                -direction * full / 6
                            })
                }
            },
            label = "appScreen"
        ) { target ->
            when (target) {
                Screen.Splash -> SplashRoute(onFinished = appViewModel::openMenu)

                Screen.Menu -> MenuRoute(
                    onPlay = { nodeId -> appViewModel.navigate(Screen.Game(nodeId)) },
                    onLevelMap = { appViewModel.navigate(Screen.LevelMap) },
                    onCollection = { appViewModel.navigate(Screen.Collection) },
                    onMissions = { appViewModel.navigate(Screen.Missions) },
                    onTutorial = { appViewModel.navigate(Screen.Tutorial) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )

                is Screen.Game -> GameRoute(
                    nodeId = target.nodeId,
                    onStageFinished = { appViewModel.swap(Screen.Result) },
                    onMenu = appViewModel::backToMenu
                )

                Screen.Result -> ResultRoute(
                    onPlayAgain = { nodeId -> appViewModel.swap(Screen.Game(nodeId)) },
                    onMenu = appViewModel::backToMenu
                )

                Screen.Tutorial -> TutorialRoute(onClose = appViewModel::backToMenu)

                Screen.LevelMap -> LevelMapRoute(
                    onPlayNode = { nodeId -> appViewModel.swap(Screen.Game(nodeId)) },
                    onMenu = appViewModel::backToMenu
                )

                Screen.Collection -> CollectionRoute(onMenu = appViewModel::backToMenu)

                Screen.Missions -> MissionsRoute(onMenu = appViewModel::backToMenu)

                Screen.Settings -> SettingsRoute(onMenu = appViewModel::backToMenu)
            }
        }
    }
}
