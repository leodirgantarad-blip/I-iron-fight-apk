package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.GameViewModel
import com.example.model.ActiveModal
import com.example.model.AppScreen
import com.example.model.CraftingStation
import com.example.ui.screens.*
import com.example.ui.theme.IronFightTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBarsForLandscapeGame()

        setContent {
            IronFightTheme {
                IronFightRoot(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.saveProgress()
    }

    private fun hideSystemBarsForLandscapeGame() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
fun IronFightRoot(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var menuShowSettings by remember { mutableStateOf(false) }
    var menuShowBestiary by remember { mutableStateOf(false) }
    var craftStationOverride by remember { mutableStateOf(CraftingStation.BLACKSMITH) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.screen) {
            AppScreen.MAIN_MENU -> {
                MainMenuScreen(
                    viewModel = viewModel,
                    state = state,
                    onOpenSettings = { menuShowSettings = true },
                    onOpenBestiary = { menuShowBestiary = true }
                )

                if (menuShowSettings) {
                    BackHandler { menuShowSettings = false }
                    SettingsScreen(
                        viewModel = viewModel,
                        state = state,
                        onClose = { menuShowSettings = false }
                    )
                }

                if (menuShowBestiary) {
                    BackHandler { menuShowBestiary = false }
                    BestiaryScreen(
                        state = state,
                        onClose = { menuShowBestiary = false }
                    )
                }
            }

            AppScreen.GAME -> {
                GameHudScreen(viewModel = viewModel, state = state)

                if (state.activeModal != ActiveModal.NONE) {
                    BackHandler {
                        if (state.activeModal == ActiveModal.GAME_OVER) {
                            viewModel.respawnAtArs()
                        } else {
                            viewModel.closeModal()
                        }
                    }
                } else {
                    BackHandler {
                        viewModel.openModal(ActiveModal.PAUSE)
                    }
                }

                when (state.activeModal) {
                    ActiveModal.PAUSE -> PauseModal(viewModel = viewModel, state = state)
                    ActiveModal.INVENTORY -> InventoryScreen(viewModel = viewModel, state = state) { viewModel.closeModal() }
                    ActiveModal.SKILL_TREE -> SkillTreeScreen(viewModel = viewModel, state = state) { viewModel.closeModal() }
                    ActiveModal.CRAFTING -> CraftingScreen(
                        viewModel = viewModel,
                        state = state,
                        initialStation = craftStationOverride
                    ) { viewModel.closeModal() }
                    ActiveModal.SETTINGS -> SettingsScreen(viewModel = viewModel, state = state) { viewModel.closeModal() }
                    ActiveModal.DIALOGUE -> NpcDialogueOverlay(
                        viewModel = viewModel,
                        state = state,
                        onOpenCraftingStation = { st ->
                            craftStationOverride = st
                            viewModel.openModal(ActiveModal.CRAFTING)
                        }
                    )
                    ActiveModal.BESTIARY -> BestiaryScreen(state = state) { viewModel.closeModal() }
                    ActiveModal.CHAT -> ChatModal(viewModel = viewModel, state = state)
                    ActiveModal.GAME_OVER -> GameOverModal(viewModel = viewModel, state = state)
                    ActiveModal.NONE -> {}
                }
            }
        }
    }
}
