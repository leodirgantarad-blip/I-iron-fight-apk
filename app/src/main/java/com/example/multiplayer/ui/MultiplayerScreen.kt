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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.multiplayer.api.ApiClient
import com.example.multiplayer.api.AuthApi
import com.example.multiplayer.api.AuthRepository
import com.example.multiplayer.api.RegionApi
import com.example.multiplayer.api.RegionDto
import com.example.multiplayer.api.TokenStorage
import com.example.multiplayer.api.toUiMessage
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

private enum class MultiplayerStage { WELCOME, LOGIN, REGISTER, REGION, LOBBY }

private data class AccountInfo(val accountId: String, val username: String)

/**
 * Memori sesi proses (bukan DataStore): bertahan saat user tekan Kembali lalu buka tab MULTIPLAYER lagi.
 * Token tetap di DataStore "mp_auth"; yang ada di sini hanya data tampilan.
 */
private object MultiplayerMemory {
    var account: AccountInfo? = null
    var region: String? = null

    fun clear() {
        account = null
        region = null
    }
}

private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_]{3,24}$")

@Composable
fun MultiplayerScreen(
    onClose: () -> Unit,
    onOpenWorldPreview: (() -> Unit)? = null,
    onPlayOnline: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val repo = remember(context) { AuthRepository(AuthApi(ApiClient.http()), TokenStorage(context)) }
    val regionApi = remember { RegionApi(ApiClient.http()) }
    val scope = rememberCoroutineScope()

    var stage by remember { mutableStateOf(MultiplayerStage.WELCOME) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var account by remember { mutableStateOf(MultiplayerMemory.account) }
    var selectedRegion by remember { mutableStateOf(MultiplayerMemory.region) }
    var regions by remember { mutableStateOf<List<RegionDto>>(emptyList()) }
    var regionReload by remember { mutableStateOf(0) }

    // Auto-login: token valid -> REGION/LOBBY; token expired -> refresh; refresh gagal -> WELCOME tanpa sesi.
    LaunchedEffect(Unit) {
        loading = true
        try {
            val result = repo.tryAutoLogin()
            if (result != null) {
                val me = result.getOrNull()
                if (me != null) {
                    val info = AccountInfo(me.accountId, me.username)
                    account = info
                    MultiplayerMemory.account = info
                    stage = if (selectedRegion == null) MultiplayerStage.REGION else MultiplayerStage.LOBBY
                } else {
                    errorMsg = result.exceptionOrNull().toUiMessage()
                }
            }
        } finally {
            loading = false
        }
    }

    // Load daftar region dari API saat masuk stage REGION.
    LaunchedEffect(stage, regionReload) {
        if (stage == MultiplayerStage.REGION && regions.isEmpty()) {
            loading = true
            try {
                val result = regionApi.list()
                val list = result.getOrNull()
                if (list != null) {
                    regions = list
                    errorMsg = null
                } else {
                    errorMsg = result.exceptionOrNull().toUiMessage()
                }
            } finally {
                loading = false
            }
        }
    }

    fun resetForm() {
        username = ""
        password = ""
        confirmPassword = ""
        errorMsg = null
    }

    fun submitLogin() {
        val err = validateUsername(username) ?: validatePassword(password)
        if (err != null) {
            errorMsg = err
            return
        }
        val name = username.trim()
        scope.launch {
            loading = true
            errorMsg = null
            try {
                val result = repo.loginAndSave(name, password)
                val ok = result.getOrNull()
                if (ok != null) {
                    val info = AccountInfo(ok.accountId, name)
                    account = info
                    MultiplayerMemory.account = info
                    password = ""
                    stage = MultiplayerStage.REGION
                } else {
                    errorMsg = result.exceptionOrNull().toUiMessage()
                }
            } finally {
                loading = false
            }
        }
    }

    fun submitRegister() {
        val err = validateRegister(username, password, confirmPassword)
        if (err != null) {
            errorMsg = err
            return
        }
        val name = username.trim()
        scope.launch {
            loading = true
            errorMsg = null
            try {
                val result = repo.registerAndSave(name, password)
                val ok = result.getOrNull()
                if (ok != null) {
                    val info = AccountInfo(ok.accountId, name)
                    account = info
                    MultiplayerMemory.account = info
                    password = ""
                    confirmPassword = ""
                    stage = MultiplayerStage.REGION
                } else {
                    errorMsg = result.exceptionOrNull().toUiMessage()
                }
            } finally {
                loading = false
            }
        }
    }

    fun doLogout() {
        scope.launch {
            loading = true
            try {
                repo.logout()
            } finally {
                loading = false
            }
            MultiplayerMemory.clear()
            account = null
            selectedRegion = null
            regions = emptyList()
            resetForm()
            stage = MultiplayerStage.WELCOME
        }
    }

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
                        loading = loading,
                        errorMsg = errorMsg,
                        onLogin = { errorMsg = null; stage = MultiplayerStage.LOGIN },
                        onRegister = { errorMsg = null; stage = MultiplayerStage.REGISTER },
                        onClose = onClose
                    )
                    MultiplayerStage.LOGIN -> LoginStage(
                        username = username,
                        onUsernameChange = { username = it; errorMsg = null },
                        password = password,
                        onPasswordChange = { password = it; errorMsg = null },
                        loading = loading,
                        errorMsg = errorMsg,
                        onSubmit = { submitLogin() },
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
                        loading = loading,
                        errorMsg = errorMsg,
                        onSubmit = { submitRegister() },
                        onBack = { errorMsg = null; stage = MultiplayerStage.WELCOME },
                        onGoLogin = { errorMsg = null; stage = MultiplayerStage.LOGIN }
                    )
                    MultiplayerStage.REGION -> RegionStage(
                        regions = regions,
                        selected = selectedRegion,
                        loading = loading,
                        errorMsg = errorMsg,
                        onSelect = { code -> selectedRegion = code },
                        onRetry = { regionReload += 1 },
                        onContinue = {
                            val code = selectedRegion
                            if (code != null) {
                                MultiplayerMemory.region = code
                                errorMsg = null
                                stage = MultiplayerStage.LOBBY
                            }
                        },
                        onBack = { errorMsg = null; stage = MultiplayerStage.WELCOME }
                    )
                    MultiplayerStage.LOBBY -> LobbyStage(
                        username = account?.username ?: "Player",
                        regionCode = selectedRegion ?: "-",
                        loading = loading,
                        onOpenWorldPreview = onOpenWorldPreview,
                        onPlayOnline = onPlayOnline,
                        onLogout = { doLogout() },
                        onClose = onClose
                    )
                }
            }
        }
    }
}

private fun validateUsername(raw: String): String? {
    val name = raw.trim()
    return when {
        name.length !in 3..24 -> "Username harus 3-24 karakter"
        !USERNAME_REGEX.matches(name) -> "Username hanya boleh huruf, angka, dan underscore"
        else -> null
    }
}

private fun validatePassword(password: String): String? =
    if (password.length < 6) "Password minimal 6 karakter" else null

private fun validateRegister(username: String, password: String, confirm: String): String? {
    validateUsername(username)?.let { return it }
    validatePassword(password)?.let { return it }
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
private fun LoadingRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = UiGold
        )
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = UiCream)
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) {
        Text(text = message, color = Color(0xFFFF7B7B), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun WelcomeStage(
    loading: Boolean,
    errorMsg: String?,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onClose: () -> Unit
) {
    Text(
        text = "Masuk ke dunia online IRON FIGHT.\nKarakter server terpisah dari save offline.",
        style = MaterialTheme.typography.bodyMedium,
        color = UiCream
    )
    if (loading) LoadingRow("Memeriksa sesi...")
    ErrorText(errorMsg)
    PixelButton(text = "Login", onClick = onLogin, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_welcome_login")
    PixelButton(text = "Register", onClick = onRegister, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_welcome_register")
    PixelButton(text = "Kembali", onClick = onClose, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_welcome_back")
}

@Composable
private fun LoginStage(
    username: String, onUsernameChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    loading: Boolean,
    errorMsg: String?, onSubmit: () -> Unit, onBack: () -> Unit, onGoRegister: () -> Unit
) {
    Text(text = "Login", style = MaterialTheme.typography.titleMedium, color = UiGold, fontWeight = FontWeight.Bold)
    OutlinedTextField(value = username, onValueChange = onUsernameChange, label = { Text("Username") }, singleLine = true, enabled = !loading, modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    OutlinedTextField(value = password, onValueChange = onPasswordChange, label = { Text("Password") }, singleLine = true, enabled = !loading, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    if (loading) LoadingRow("Memuat...")
    ErrorText(errorMsg)
    PixelButton(text = "Masuk", onClick = onSubmit, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_login_submit")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PixelButton(text = "Kembali", onClick = onBack, enabled = !loading, modifier = Modifier.weight(1f), testTagName = "mp_login_back")
        PixelButton(text = "Ke Register", onClick = onGoRegister, enabled = !loading, modifier = Modifier.weight(1f), testTagName = "mp_login_go_register")
    }
}

@Composable
private fun RegisterStage(
    username: String, onUsernameChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    confirmPassword: String, onConfirmChange: (String) -> Unit,
    loading: Boolean,
    errorMsg: String?, onSubmit: () -> Unit, onBack: () -> Unit, onGoLogin: () -> Unit
) {
    Text(text = "Register", style = MaterialTheme.typography.titleMedium, color = UiGold, fontWeight = FontWeight.Bold)
    OutlinedTextField(value = username, onValueChange = onUsernameChange, label = { Text("Username") }, singleLine = true, enabled = !loading, modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    OutlinedTextField(value = password, onValueChange = onPasswordChange, label = { Text("Password") }, singleLine = true, enabled = !loading, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    OutlinedTextField(value = confirmPassword, onValueChange = onConfirmChange, label = { Text("Konfirmasi Password") }, singleLine = true, enabled = !loading, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = fieldColors())
    if (loading) LoadingRow("Memuat...")
    ErrorText(errorMsg)
    PixelButton(text = "Daftar", onClick = onSubmit, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_register_submit")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PixelButton(text = "Kembali", onClick = onBack, enabled = !loading, modifier = Modifier.weight(1f), testTagName = "mp_register_back")
        PixelButton(text = "Ke Login", onClick = onGoLogin, enabled = !loading, modifier = Modifier.weight(1f), testTagName = "mp_register_go_login")
    }
}

@Composable
private fun RegionStage(
    regions: List<RegionDto>,
    selected: String?,
    loading: Boolean,
    errorMsg: String?,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    Text(text = "Pilih Region", style = MaterialTheme.typography.titleMedium, color = UiGold, fontWeight = FontWeight.Bold)
    Text(text = "Sementara hanya Asia yang online. Region lain menyusul.", style = MaterialTheme.typography.labelSmall, color = UiCream)
    if (loading) LoadingRow("Memuat region...")
    ErrorText(errorMsg)
    if (regions.isEmpty() && !loading && errorMsg != null) {
        PixelButton(text = "Coba lagi", onClick = onRetry, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_region_retry")
    }
    regions.forEach { region ->
        val prefix = if (selected == region.code) "[OK] " else ""
        val note = if (region.online) "${region.datacenter} - Online" else "Coming soon"
        PixelButton(
            text = "$prefix${region.name} - $note",
            enabled = region.online && !loading,
            onClick = { if (region.online) onSelect(region.code) },
            modifier = Modifier.fillMaxWidth(),
            testTagName = "mp_region_${region.code.lowercase()}"
        )
    }
    PixelButton(text = "Lanjut ke Lobby", enabled = selected != null && !loading, onClick = onContinue, modifier = Modifier.fillMaxWidth(), testTagName = "mp_region_continue")
    PixelButton(text = "Kembali", onClick = onBack, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_region_back")
}

@Composable
private fun LobbyStage(
    username: String,
    regionCode: String,
    loading: Boolean,
    onOpenWorldPreview: (() -> Unit)?,
    onPlayOnline: (() -> Unit)?,
    onLogout: () -> Unit,
    onClose: () -> Unit
) {
    Text(text = "LOBBY", style = MaterialTheme.typography.titleMedium, color = UiGold, fontWeight = FontWeight.Bold)
    Text(text = "Selamat datang, $username", style = MaterialTheme.typography.bodyMedium, color = UiCream)
    Text(text = "Region: $regionCode", style = MaterialTheme.typography.labelSmall, color = UiCream)
    Text(
        text = "M2 backend tersambung \u2713\nLogin lewat server aktif.\nOffline mode tetap lokal dan aman.",
        style = MaterialTheme.typography.labelSmall,
        color = UiCream
    )
    if (loading) LoadingRow("Memproses...")
    PixelButton(
        text = "PLAY ONLINE",
        onClick = { onPlayOnline?.invoke() },
        modifier = Modifier.fillMaxWidth(),
        testTagName = "mp_lobby_play_online"
    )
    PixelButton(
        text = "WORLD PREVIEW",
        onClick = { onOpenWorldPreview?.invoke() },
        modifier = Modifier.fillMaxWidth(),
        testTagName = "mp_lobby_world_preview"
    )
    PixelButton(text = "Logout", onClick = onLogout, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_lobby_logout")
    PixelButton(text = "Kembali", onClick = onClose, enabled = !loading, modifier = Modifier.fillMaxWidth(), testTagName = "mp_lobby_close")
}
