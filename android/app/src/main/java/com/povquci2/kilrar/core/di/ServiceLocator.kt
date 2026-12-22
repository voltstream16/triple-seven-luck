package com.povquci2.kilrar.core.di

import android.content.Context
import com.povquci2.kilrar.data.local.CircuitPreferences
import com.povquci2.kilrar.data.repository.MissionRepositoryImpl
import com.povquci2.kilrar.data.repository.ProgressRepositoryImpl
import com.povquci2.kilrar.data.repository.SettingsRepositoryImpl
import com.povquci2.kilrar.domain.repository.MissionRepository
import com.povquci2.kilrar.domain.repository.ProgressRepository
import com.povquci2.kilrar.domain.repository.SettingsRepository
import com.povquci2.kilrar.domain.usecase.BuildLevelMapUseCase
import com.povquci2.kilrar.domain.usecase.DrawGatesUseCase
import com.povquci2.kilrar.domain.usecase.EvaluateStageUseCase
import com.povquci2.kilrar.domain.usecase.ScoreRoundUseCase
import com.povquci2.kilrar.domain.usecase.UpdateMissionsUseCase

object ServiceLocator {

    private var progress: ProgressRepository? = null
    private var missions: MissionRepository? = null
    private var settings: SettingsRepository? = null

    val drawGates = DrawGatesUseCase()
    val scoreRound = ScoreRoundUseCase()
    val evaluateStage = EvaluateStageUseCase()
    val updateMissions = UpdateMissionsUseCase()
    val buildLevelMap = BuildLevelMapUseCase()

    fun init(context: Context) {
        if (progress != null) return
        val store = CircuitPreferences(context.applicationContext)
        progress = ProgressRepositoryImpl(store)
        missions = MissionRepositoryImpl(store)
        settings = SettingsRepositoryImpl(store)
    }

    val progressRepository: ProgressRepository
        get() = progress ?: error(NOT_READY)

    val missionRepository: MissionRepository
        get() = missions ?: error(NOT_READY)

    val settingsRepository: SettingsRepository
        get() = settings ?: error(NOT_READY)

    private const val NOT_READY = "ServiceLocator.init must run before any ViewModel"
}
