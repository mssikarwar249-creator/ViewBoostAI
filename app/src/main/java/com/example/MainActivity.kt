package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.data.local.AbExperimentRepository
import com.example.data.local.AiHistoryRepository
import com.example.data.local.AppDatabase
import com.example.data.local.AuthRepository
import com.example.data.local.ChannelRepository
import com.example.data.local.ContentCalendarRepository
import com.example.data.local.LiveIntelRepository
import com.example.data.local.SessionManager
import com.example.ui.ViewBoostApp
import com.example.ui.state.AiStudioViewModel
import com.example.ui.state.CreatorStudioViewModel
import com.example.ui.state.GrowthHubViewModel
import com.example.ui.state.LiveIntelViewModel
import com.example.ui.state.ViewBoostViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val sessionManager = SessionManager(applicationContext)
        val authRepository = AuthRepository(
            userDao = database.userDao(),
            sessionManager = sessionManager,
        )
        val channelRepository = ChannelRepository(
            channelDao = database.channelDao(),
            sessionManager = sessionManager,
        )
        val aiHistoryRepository = AiHistoryRepository(
            aiHistoryDao = database.aiHistoryDao(),
            sessionManager = sessionManager,
        )
        val liveIntelRepository = LiveIntelRepository(
            liveIntelDao = database.liveIntelDao(),
            sessionManager = sessionManager,
        )
        val contentCalendarRepository = ContentCalendarRepository(
            dao = database.contentCalendarDao(),
            sessionManager = sessionManager,
        )
        val abExperimentRepository = AbExperimentRepository(
            dao = database.abExperimentDao(),
            sessionManager = sessionManager,
        )

        setContent {
            val viewModel: ViewBoostViewModel = viewModel(
                factory = ViewBoostViewModel.factory(authRepository, channelRepository, sessionManager),
            )
            val aiViewModel: AiStudioViewModel = viewModel(
                factory = AiStudioViewModel.factory(aiHistoryRepository),
            )
            val liveViewModel: LiveIntelViewModel = viewModel(
                factory = LiveIntelViewModel.factory(liveIntelRepository),
            )
            val studioViewModel: CreatorStudioViewModel = viewModel(
                factory = CreatorStudioViewModel.factory(contentCalendarRepository),
            )
            val hubViewModel: GrowthHubViewModel = viewModel(
                factory = GrowthHubViewModel.factory(abExperimentRepository, sessionManager),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val aiState by aiViewModel.uiState.collectAsStateWithLifecycle()
            val liveState by liveViewModel.uiState.collectAsStateWithLifecycle()
            val studioState by studioViewModel.uiState.collectAsStateWithLifecycle()
            val hubState by hubViewModel.uiState.collectAsStateWithLifecycle()
            ViewBoostApp(
                state = uiState,
                aiState = aiState,
                liveState = liveState,
                studioState = studioState,
                hubState = hubState,
                viewModel = viewModel,
                aiViewModel = aiViewModel,
                liveViewModel = liveViewModel,
                studioViewModel = studioViewModel,
                hubViewModel = hubViewModel,
            )
        }
    }
}
