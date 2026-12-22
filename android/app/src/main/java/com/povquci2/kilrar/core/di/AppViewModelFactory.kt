package com.povquci2.kilrar.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.povquci2.kilrar.presentation.app.AppViewModel
import com.povquci2.kilrar.presentation.collection.CollectionViewModel
import com.povquci2.kilrar.presentation.game.GameViewModel
import com.povquci2.kilrar.presentation.levelmap.LevelMapViewModel
import com.povquci2.kilrar.presentation.menu.MenuViewModel
import com.povquci2.kilrar.presentation.missions.MissionsViewModel
import com.povquci2.kilrar.presentation.result.ResultViewModel
import com.povquci2.kilrar.presentation.settings.SettingsViewModel
import com.povquci2.kilrar.presentation.splash.SplashViewModel
import com.povquci2.kilrar.presentation.tutorial.TutorialViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()

            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()

            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(
                progressRepository = ServiceLocator.progressRepository,
                missionRepository = ServiceLocator.missionRepository,
                settingsRepository = ServiceLocator.settingsRepository,
                buildLevelMap = ServiceLocator.buildLevelMap
            )

            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                progressRepository = ServiceLocator.progressRepository,
                missionRepository = ServiceLocator.missionRepository,
                settingsRepository = ServiceLocator.settingsRepository,
                drawGates = ServiceLocator.drawGates,
                scoreRound = ServiceLocator.scoreRound,
                evaluateStage = ServiceLocator.evaluateStage,
                updateMissions = ServiceLocator.updateMissions
            )

            modelClass.isAssignableFrom(ResultViewModel::class.java) -> ResultViewModel(
                progressRepository = ServiceLocator.progressRepository,
                settingsRepository = ServiceLocator.settingsRepository
            )

            modelClass.isAssignableFrom(TutorialViewModel::class.java) -> TutorialViewModel()

            modelClass.isAssignableFrom(LevelMapViewModel::class.java) -> LevelMapViewModel(
                progressRepository = ServiceLocator.progressRepository,
                buildLevelMap = ServiceLocator.buildLevelMap
            )

            modelClass.isAssignableFrom(CollectionViewModel::class.java) -> CollectionViewModel(
                progressRepository = ServiceLocator.progressRepository
            )

            modelClass.isAssignableFrom(MissionsViewModel::class.java) -> MissionsViewModel(
                missionRepository = ServiceLocator.missionRepository,
                progressRepository = ServiceLocator.progressRepository
            )

            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(
                settingsRepository = ServiceLocator.settingsRepository,
                progressRepository = ServiceLocator.progressRepository,
                missionRepository = ServiceLocator.missionRepository
            )

            else -> AppViewModel()
        }
        return created as T
    }
}
