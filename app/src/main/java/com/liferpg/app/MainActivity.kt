package com.liferpg.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.liferpg.app.data.local.LifeRpgDatabase
import com.liferpg.app.data.sensor.StepCounterManager
import com.liferpg.app.ui.screens.CharacterCreationScreen
import com.liferpg.app.ui.screens.DashboardScreen
import com.liferpg.app.ui.theme.LifeRpgTheme
import com.liferpg.app.ui.theme.SlateBg
import com.liferpg.app.ui.viewmodel.LifeRpgViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var stepCounterManager: StepCounterManager
    private var stepJob: Job? = null

    private val viewModel: LifeRpgViewModel by viewModels {
        LifeRpgViewModel.Factory(LifeRpgDatabase.getInstance(applicationContext).dao())
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startStepCollection()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        stepCounterManager = StepCounterManager(applicationContext)
        ensureActivityRecognitionPermission()

        setContent {
            LifeRpgTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.checkDailyRolloverIfNeeded()
                }

                when {
                    state.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(SlateBg),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    state.profile == null -> {
                        CharacterCreationScreen(
                            onStartGame = { name, gender, s, c, i ->
                                viewModel.createCharacter(name, gender, s, c, i)
                            }
                        )
                    }

                    else -> {
                        val profile = state.profile!!
                        val todayLog = state.todayLog!!
                        DashboardScreen(
                            profile = profile,
                            todayLog = todayLog,
                            hasStepSensor = stepCounterManager.isSensorAvailable,
                            statusMessage = state.statusMessage,
                            onAllocatePoint = { viewModel.allocateFreePoint(it) },
                            onAddSimulatedSteps = { viewModel.addSimulatedSteps(it) },
                            onCheckSleepBed = { viewModel.checkInSleepBed() },
                            onCheckSleepWake = { viewModel.checkInSleepWake() },
                            onCheckMeal = { viewModel.checkInMeal(it) },
                            onCompleteFocus = { viewModel.completeDemoFocusSession() },
                            onSimulateEndDay = { viewModel.simulateEndDay() },
                            onResetCharacter = { viewModel.resetCharacter() }
                        )
                    }
                }
            }
        }
    }

    private fun ensureActivityRecognitionPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                startStepCollection()
            } else {
                permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        } else {
            startStepCollection()
        }
    }

    private fun startStepCollection() {
        if (!stepCounterManager.isSensorAvailable || stepJob != null) return
        stepJob = lifecycleScope.launch {
            stepCounterManager.observeCumulativeSteps().collect { cumulativeSteps ->
                viewModel.onHardwareStepReading(cumulativeSteps)
            }
        }
    }
}
