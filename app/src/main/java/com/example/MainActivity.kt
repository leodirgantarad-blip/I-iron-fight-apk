package com.example

import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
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
import com.example.multiplayer.ui.MultiplayerScreen
import com.example.multiplayer.ui.WorldPreviewScreen
import com.example.multiplayer.worldonline.ui.WorldOnlineScreen
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()
    private val pressedMoveKeys = mutableSetOf<Int>()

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
        clearExternalMovement()
        viewModel.saveProgress()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val state = viewModel.uiState.value
        if (state.screen != AppScreen.GAME) {
            return super.dispatchKeyEvent(event)
        }

        val code = event.keyCode
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val isUp = event.action == KeyEvent.ACTION_UP

        // Esc / Controller Start always toggles Pause or closes modal/edit mode
        if ((code == KeyEvent.KEYCODE_ESCAPE || code == KeyEvent.KEYCODE_BUTTON_START) && isDown && event.repeatCount == 0) {
            clearExternalMovement()
            when {
                state.isEditHudMode -> viewModel.setEditHudMode(false)
                state.activeModal == ActiveModal.GAME_OVER -> viewModel.respawnAtArs()
                state.activeModal == ActiveModal.CUTSCENE -> viewModel.skipCutscene()
                state.activeModal != ActiveModal.NONE -> viewModel.closeModal()
                else -> viewModel.openModal(ActiveModal.PAUSE)
            }
            return true
        }

        // Do not intercept typing or UI navigation while a modal or HUD editor is open
        if (state.activeModal != ActiveModal.NONE || state.isEditHudMode) {
            if (pressedMoveKeys.isNotEmpty()) clearExternalMovement()
            return super.dispatchKeyEvent(event)
        }

        // Movement Keys (WASD + Arrows / D-Pad)
        if (isMovementKey(code)) {
            if (isDown) {
                if (pressedMoveKeys.add(code)) updateKeyboardMovement()
                return true
            } else if (isUp) {
                if (pressedMoveKeys.remove(code)) updateKeyboardMovement()
                return true
            }
        }

        // Combat & Action Keys / Gamepad Buttons
        if (isDown && event.repeatCount == 0) {
            when (code) {
                KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_BUTTON_A -> {
                    viewModel.triggerBasicAttack()
                    return true
                }
                KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT, KeyEvent.KEYCODE_BUTTON_B -> {
                    viewModel.triggerDodge()
                    return true
                }
                KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_NUMPAD_1, KeyEvent.KEYCODE_BUTTON_L1 -> {
                    viewModel.triggerSkillSlot(0)
                    return true
                }
                KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_NUMPAD_2, KeyEvent.KEYCODE_BUTTON_R1 -> {
                    viewModel.triggerSkillSlot(1)
                    return true
                }
                KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_NUMPAD_3, KeyEvent.KEYCODE_BUTTON_L2 -> {
                    viewModel.triggerSkillSlot(2)
                    return true
                }
                KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_NUMPAD_4, KeyEvent.KEYCODE_BUTTON_R2 -> {
                    viewModel.triggerSkillSlot(3)
                    return true
                }
                KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_BUTTON_X -> {
                    viewModel.interactWithWorld()
                    return true
                }
                KeyEvent.KEYCODE_Q, KeyEvent.KEYCODE_BUTTON_Y -> {
                    viewModel.useQuickPotion()
                    return true
                }
            }
        }

        return super.dispatchKeyEvent(event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        val state = viewModel.uiState.value
        val isJoystickSource = (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
            (event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
        if (state.screen == AppScreen.GAME &&
            state.activeModal == ActiveModal.NONE &&
            !state.isEditHudMode &&
            isJoystickSource &&
            event.action == MotionEvent.ACTION_MOVE
        ) {
            val ax = event.getAxisValue(MotionEvent.AXIS_X)
            val ay = event.getAxisValue(MotionEvent.AXIS_Y)
            val hx = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            val hy = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
            val rawX = if (abs(ax) > abs(hx)) ax else hx
            val rawY = if (abs(ay) > abs(hy)) ay else hy
            val deadzone = 0.18f
            val dx = if (abs(rawX) < deadzone) 0f else rawX.coerceIn(-1f, 1f)
            val dy = if (abs(rawY) < deadzone) 0f else rawY.coerceIn(-1f, 1f)
            viewModel.setGamepadAxis(dx, dy)
            return true
        }
        return super.onGenericMotionEvent(event)
    }

    private fun isMovementKey(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_D,
        KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
        KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> true
        else -> false
    }

    private fun updateKeyboardMovement() {
        var dx = 0f
        var dy = 0f
        if (KeyEvent.KEYCODE_A in pressedMoveKeys || KeyEvent.KEYCODE_DPAD_LEFT in pressedMoveKeys) dx -= 1f
        if (KeyEvent.KEYCODE_D in pressedMoveKeys || KeyEvent.KEYCODE_DPAD_RIGHT in pressedMoveKeys) dx += 1f
        if (KeyEvent.KEYCODE_W in pressedMoveKeys || KeyEvent.KEYCODE_DPAD_UP in pressedMoveKeys) dy -= 1f
        if (KeyEvent.KEYCODE_S in pressedMoveKeys || KeyEvent.KEYCODE_DPAD_DOWN in pressedMoveKeys) dy += 1f
        viewModel.setKeyboardDirection(dx, dy)
    }

    private fun clearExternalMovement() {
        pressedMoveKeys.clear()
        viewModel.setKeyboardDirection(0f, 0f)
        viewModel.setGamepadAxis(0f, 0f)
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
    var menuShowCredits by remember { mutableStateOf(false) }
    var showMultiplayer by remember { mutableStateOf(false) }
    var showWorldPreview by remember { mutableStateOf(false) }
    var showWorldOnline by remember { mutableStateOf(false) }
    var craftStationOverride by remember { mutableStateOf(CraftingStation.BLACKSMITH) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.screen) {
            AppScreen.MAIN_MENU -> {
                MainMenuScreen(
                    viewModel = viewModel,
                    state = state,
                    onOpenSettings = {
                        menuShowBestiary = false
                        menuShowCredits = false
                        menuShowSettings = true
                    },
                    onOpenBestiary = {
                        menuShowSettings = false
                        menuShowCredits = false
                        menuShowBestiary = true
                    },
                    onOpenCredits = {
                        menuShowSettings = false
                        menuShowBestiary = false
                        menuShowCredits = true
                    },
            onOpenMultiplayer = {
                menuShowSettings = false
                menuShowBestiary = false
                menuShowCredits = false
                showMultiplayer = true
            }
                )

                if (menuShowSettings) {
                    BackHandler { menuShowSettings = false }
                    SettingsScreen(
                        viewModel = viewModel,
                        state = state,
                        onClose = { menuShowSettings = false }
                    )
                } else if (menuShowBestiary) {
                    BackHandler { menuShowBestiary = false }
                    BestiaryScreen(
                        state = state,
                        onClose = { menuShowBestiary = false }
                    )
                } else if (menuShowCredits) {
                    BackHandler { menuShowCredits = false }
                    CreditsAboutScreen(
                        language = state.settings.language,
                        onClose = { menuShowCredits = false }
                    )
                } else if (showWorldPreview) {
            BackHandler { showWorldPreview = false }
            WorldPreviewScreen(startZoneId = "ars_village", onClose = { showWorldPreview = false })
        } else if (showWorldOnline) {
            BackHandler { showWorldOnline = false }
            WorldOnlineScreen(zoneId = "ars_village", onClose = { showWorldOnline = false })
        } else if (showMultiplayer) {
            BackHandler { showMultiplayer = false }
            MultiplayerScreen(
                onClose = { showMultiplayer = false },
                onOpenWorldPreview = { showWorldPreview = true },
                onPlayOnline = { showWorldOnline = true }
            )
        }
            }

            AppScreen.CHARACTER_CREATION -> {
                BackHandler { viewModel.backToMainMenuFromCreation() }
                CharacterCreationScreen(viewModel = viewModel, state = state)
            }

            AppScreen.GAME -> {
                GameHudScreen(viewModel = viewModel, state = state)

                if (state.isEditHudMode) {
                    BackHandler {
                        viewModel.setEditHudMode(false)
                    }
                } else if (state.activeModal != ActiveModal.NONE) {
                    BackHandler {
                        when (state.activeModal) {
                            ActiveModal.GAME_OVER -> viewModel.respawnAtArs()
                            ActiveModal.CUTSCENE -> viewModel.skipCutscene()
                            else -> viewModel.closeModal()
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
                    ActiveModal.QUEST_LOG -> QuestJournalModal(viewModel = viewModel, state = state) { viewModel.closeModal() }
                    ActiveModal.CUTSCENE -> ChapterCutsceneOverlay(viewModel = viewModel, state = state)
                    ActiveModal.NONE -> {}
                }
            }
        }
    }
}
