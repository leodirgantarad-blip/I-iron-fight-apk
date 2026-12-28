package com.example.multiplayer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.*

private enum class MultiplayerStage { WELCOME, LOGIN, REGISTER, REGION, LOBBY }

private data class RegionOption(
    val code: String,
    val name: String,
    val online: Boolean,
    val note: String
)

private val RegionOptions = listOf(
    RegionOption("ASIA", "Asia", true, "Singapore - Online"),
    RegionOption("US", "US", false, "Coming soon"),
    RegionOption("UK", "UK", false, "Coming soon"),
    RegionOption("NA", "NA", false, "Coming soon")
)

@Composable
fun MultiplayerScreen(onClose: () -> Unit, onOpenWorldPreview: (() -> Unit)? = null) {
    var stage by remember { mutableStateOf(MultiplayerStage.WELCOME) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var selectedRegion by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0A06))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "MULTIPLAYER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = UiGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "MMO-lite - Offline mode tetap lokal",
                    style = MaterialTheme.typography.labelSmall,
                    color = UiCream
                )
                Spacer(Modifier.height(2.dp))
                when (stage) {
                    MultiplayerStage.WELCOME -> WelcomeStage(
                        onLogin = { errorMsg = null; stage = MultiplayerStage.LOGIN },
                        onRegister = { errorMsg = null; stage = MultiplayerStage.REGISTER },
                        onClose = onClose
                    )
                    MultiplayerStage.LOGIN -> LoginStage(
                        username = username,
                        onUsernameChange = { username = it; errorMsg = null },
                        password = password,
                        onPasswordChange = { password = it; errorMsg = null },
                        errorMsg = errorMsg,
                        onSubmit = {
                            val err = validateLogin(username, password)
                            if (err != null) errorMsg = err
                            else { errorMsg = null; stage = MultiplayerStage.REGION }
                        },
                        onBack = { errorMsg = null; stage = MultiplayerStage.WELCOME },
                        onGoRegister = { errorMsg = null; stage = MultiplayerStage.REGISTER }
                    )
                    MultiplayerStage.REGISTER -> RegisterStage(
                        username = username,
                        onUsernameChange = { username = it; errorMsg = null },
                        password = password,
                        onPasswordChange = { password = it; errorMsg = null },
                        confirmPassword = confirmPassword,
                        onConfirmChange = { confirmPassword = it; errorMsg = null },
                        errorMsg = errorMsg,
                        onSubmit = {
                            val err = validateRegister(username, password, confirmPassword)
                            if (err != null) errorMsg = err
                            else { errorMsg = null; stage = MultiplayerStage.REGION }
                        },
                        onBack = { errorMsg = null; stage = MultiplayerStage.WELCOME },
                        onGoLogin = { errorMsg = null; stage = MultiplayerStage.LOGIN }
                    )
                    MultiplayerStage.REGION -> RegionStage(
                        selected = selectedRegion,
                        onSelect = { selectedRegion = it },
                        onContinue = { if (selectedRegion != null) stage = MultiplayerStage.LOBBY },
                        onBack = { stage = MultiplayerStage.WELCOME }
                    )
                    MultiplayerStage.LOBBY -> LobbyStage(
                        username = username.ifBlank { "Player" },
                        regionCode = selectedRegion ?: "ASIA",
                        onClose = onClose,
                        onOpenWorldPreview = onOpenWorldPreview
                    )
                }
            }
        }
    }
}

private fun validateLogin(username: String, password: String): String? {
    if (username.trim().length < 3) return "Username minimal 3 karakter"
    if (password.length < 6) return "Password minimal 6 karakter"
    return null
}

private fun validateRegister(username: String, password: String, confirm: String): String? {
    if (username.trim().length < 3) return "Username minimal 3 karakter"
    if (password.length < 6) return "Password minimal 6 karakter"
    if (password != confirm) return "Konfirmasi password tidak cocok"
    return null
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = UiGold,
    unfocusedBorderColor = UiGold.copy(alpha = 0.6f),
    focusedTextColor = UiCream,
    unfocusedTextColor = UiCream,
    cursorColor = UiGold,
    focusedLabelColor = UiGold,
    unfocusedLabelColor = UiCream.copy(alpha = 0.7f)
)

@Composable
private fun WelcomeStage(onLogin: () -> Unit, onRegister: () -> Unit, onClose: () -> Unit) {
    Text(
        text = "Masuk ke dunia online IRON FIGHT.\nKarakter server terpisah dari save offline.",
        style = MaterialTheme.typography.bodyMedium,
        color = UiCream
    )
    PixelButton(text = "Login", onClick = onLogin, modifier = Modifier.fillMaxWidth(), testTagName = "mp_welcome_login")
    PixelButton(text = "Register", onClick = onRegister, modifier = Modifier.fillMaxWidth(), testTagName = "mp_welcome_register")
    PixelButton(text = "Kembali", onClick = onClose, modifier = Modifier.fillMaxWidth(), testTagName = "mp_welcome_back")
}

@Composable
private fun LoginStage(
    username: String, onUsernameChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    errorMsg: String?, onSubmit: () -> Unit, onBack: () -> Unit, onGoRegister: () -> Unit
) {
    Text(text = "Login", style = MaterialTheme.typography.titleMedium, color = UiGold, fontWeight = FontWeight.Bold)
    OutlinedTextField(value = username, onValueChange = onUsernameChange, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    OutlinedTextField(value = password, onValueChange = onPasswordChange, label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    if (errorMsg != null) {
        Text(text = errorMsg, color = Color(0xFFFF7B7B), style = MaterialTheme.typography.labelSmall)
    }
    PixelButton(text = "Masuk (Lokal)", onClick = onSubmit, modifier = Modifier.fillMaxWidth(), testTagName = "mp_login_submit")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PixelButton(text = "Kembali", onClick = onBack, modifier = Modifier.weight(1f), testTagName = "mp_login_back")
        PixelButton(text = "Ke Register", onClick = onGoRegister, modifier = Modifier.weight(1f), testTagName = "mp_login_go_register")
    }
}

@Composable
private fun RegisterStage(
    username: String, onUsernameChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    confirmPassword: String, onConfirmChange: (String) -> Unit,
    errorMsg: String?, onSubmit: () -> Unit, onBack: () -> Unit, onGoLogin: () -> Unit
) {
    Text(text = "Register", style = MaterialTheme.typography.titleMedium, color = UiGold, fontWeight = FontWeight.Bold)
    OutlinedTextField(value = username, onValueChange = onUsernameChange, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    OutlinedTextField(value = password, onValueChange = onPasswordChange, label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    OutlinedTextField(value = confirmPassword, onValueChange = onConfirmChange, label = { Text("Konfirmasi Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    if (errorMsg != null) {
        Text(text = errorMsg, color = Color(0xFFFF7B7B), style = MaterialTheme.typography.labelSmall)
    }
    PixelButton(text = "Daftar (Lokal)", onClick = onSubmit, modifier = Modifier.fillMaxWidth(), testTagName = "mp_register_submit")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PixelButton(text = "Kembali", onClick = onBack, modifier = Modifier.weight(1f), testTagName = "mp_register_back")
        PixelButton(text = "Ke Login", onClick = onGoLogin, modifier = Modifier.weight(1f), testTagName = "mp_register_go_login")
    }
}

@Composable
private fun RegionStage(selected: String?, onSelect: (String) -> Unit, onContinue: () -> Unit, onBack: () -> Unit) {
    Text(text = "Pilih Region", style = MaterialTheme.typography.titleMedium, color = UiGold, fontWeight = FontWeight.Bold)
    Text(text = "Sementara hanya Asia yang online. Region lain menyusul.", style = MaterialTheme.typography.labelSmall, color = UiCream)
    RegionOptions.forEach { region ->
        val prefix = if (selected == region.code) "[OK] " else ""
        PixelButton(
            text = "$prefix${region.name} - ${region.note}",
            enabled = region.online,
            onClick = { if (region.online) onSelect(region.code) },
            modifier = Modifier.fillMaxWidth(),
            testTagName = "mp_region_${region.code.lowercase()}"
        )
    }
    PixelButton(text = "Lanjut ke Lobby", enabled = selected != null, onClick = onContinue, modifier = Modifier.fillMaxWidth(), testTagName = "mp_region_continue")
    PixelButton(text = "Kembali", onClick = onBack, modifier = Modifier.fillMaxWidth(), testTagName = "mp_region_back")
}

@Composable
private fun LobbyStage(username: String, regionCode: String, onClose: () -> Unit, onOpenWorldPreview: (() -> Unit)?) {
    Text(text = "LOBBY", style = MaterialTheme.typography.titleMedium, color = UiGold, fontWeight = FontWeight.Bold)
    Text(text = "Selamat datang, $username", style = MaterialTheme.typography.bodyMedium, color = UiCream)
    Text(text = "Region: $regionCode", style = MaterialTheme.typography.labelSmall, color = UiCream)
    Text(
        text = "M2 (backend Ktor) belum tersambung.\nIni placeholder untuk uji UI.\nOffline mode tetap aman.",
        style = MaterialTheme.typography.labelSmall,
        color = UiCream
    )
    PixelButton(
        text = "WORLD PREVIEW",
        onClick = { onOpenWorldPreview?.invoke() },
        modifier = Modifier.fillMaxWidth(),
        testTagName = "mp_lobby_world_preview"
    )
    PixelButton(text = "Keluar", onClick = onClose, modifier = Modifier.fillMaxWidth(), testTagName = "mp_lobby_close")
}
