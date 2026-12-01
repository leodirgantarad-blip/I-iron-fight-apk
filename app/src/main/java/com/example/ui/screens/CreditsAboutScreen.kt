package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.CommunityConfig
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.*

@Composable
fun CreditsAboutScreen(
    language: AppLanguage,
    onClose: () -> Unit
) {
    val isId = language == AppLanguage.ID
    val context = LocalContext.current
    var launchFeedback by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isId) "CREDITS, TENTANG & KOMUNITAS" else "CREDITS, ABOUT & COMMUNITY",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UiGold
                    )
                    PixelButton(
                        text = if (isId) "Tutup" else "Close",
                        icon = Icons.Filled.Close,
                        danger = true,
                        onClick = onClose,
                        testTagName = "credits_close_btn"
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Left Card: Version, Creator & Acknowledgments
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(UiShadow.copy(alpha = 0.72f))
                                .border(2.dp, UiGold.copy(alpha = 0.85f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${CommunityConfig.APP_NAME} v${CommunityConfig.APP_VERSION}",
                                style = MaterialTheme.typography.titleLarge,
                                color = UiGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = CommunityConfig.EDITION_LABEL,
                                style = MaterialTheme.typography.labelMedium,
                                color = WindLight
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(UiMediumBrown)
                            )

                            Text(
                                text = if (isId) "Pembuat / Pengembang" else "Creator / Developer",
                                style = MaterialTheme.typography.labelLarge,
                                color = UiGold
                            )
                            Text(
                                text = CommunityConfig.CREATOR_NAME,
                                style = MaterialTheme.typography.bodyLarge,
                                color = UiWhite,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = if (isId) "Ucapan Terima Kasih" else "Special Thanks",
                                style = MaterialTheme.typography.labelLarge,
                                color = UiGold
                            )
                            Text(
                                text = if (isId) {
                                    "Terima kasih sebesar-besarnya kepada seluruh pemain, penguji awal, dan komunitas pecinta RPG 16-bit yang telah mendukung pengembangan IRON FIGHT dari v1.0.11 hingga v1.1.0."
                                } else {
                                    "Heartfelt thanks to all players, playtesters, and 16-bit RPG fans who supported IRON FIGHT from v1.0.11 through v1.1.0."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = UiCream
                            )
                        }

                        // Right Card: Community Channel & WhatsApp Donation/Feedback
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(UiShadow.copy(alpha = 0.72f))
                                .border(2.dp, WindMid.copy(alpha = 0.85f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isId) "SALURAN KOMUNITAS" else "COMMUNITY CHANNEL",
                                style = MaterialTheme.typography.labelLarge,
                                color = UiGold
                            )
                            Text(
                                text = if (isId) {
                                    "Ikuti info update, event, dan diskusi komunitas resmi game melalui saluran kami:"
                                } else {
                                    "Follow official game updates, events, and community discussions on our channel:"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = UiCream
                            )
                            Text(
                                text = CommunityConfig.communityChannelUrl(),
                                style = MaterialTheme.typography.labelSmall,
                                color = WindLight,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(UiDarkBrown)
                                    .border(1.dp, UiMediumBrown)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("credits_community_url")
                            )
                            PixelButton(
                                text = if (isId) "Buka Saluran Komunitas" else "Open Community Channel",
                                icon = Icons.Filled.OpenInNew,
                                onClick = {
                                    launchFeedback = openExternalUrl(
                                        context = context,
                                        url = CommunityConfig.communityChannelUrl(),
                                        fallbackMessage = if (isId) "Tidak ditemukan browser eksternal." else "No external browser found."
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTagName = "credits_community_btn"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(UiMediumBrown)
                            )

                            Text(
                                text = if (isId) "DONASI & SARAN (WHATSAPP)" else "DONATION & FEEDBACK (WHATSAPP)",
                                style = MaterialTheme.typography.labelLarge,
                                color = UiGold
                            )
                            Text(
                                text = if (isId) {
                                    "Kirim masukan bug, saran fitur baru, atau dukungan donasi melalui WhatsApp:"
                                } else {
                                    "Send bug reports, feature suggestions, or support donations via WhatsApp:"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = UiCream
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(UiDarkBrown)
                                    .border(1.dp, UiMediumBrown)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = CommunityConfig.displayWhatsAppNumber(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LightningLight,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("credits_whatsapp_number")
                                )
                            }
                            PixelButton(
                                text = if (isId) "Buka WhatsApp Donasi / Saran" else "Open WhatsApp Support",
                                icon = Icons.Filled.Chat,
                                selected = true,
                                onClick = {
                                    launchFeedback = openWhatsAppContact(
                                        context = context,
                                        isId = isId
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTagName = "credits_whatsapp_btn"
                            )
                        }
                    }

                    if (launchFeedback != null) {
                        Text(
                            text = launchFeedback!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = FireLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(UiDarkBrown)
                                .border(1.dp, FireMid)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun openExternalUrl(context: Context, url: String, fallbackMessage: String): String? {
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        null
    } catch (_: ActivityNotFoundException) {
        fallbackMessage
    } catch (_: Exception) {
        fallbackMessage
    }
}

private fun openWhatsAppContact(context: Context, isId: Boolean): String? {
    val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse(CommunityConfig.whatsAppAppUri())).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(appIntent)
        null
    } catch (_: ActivityNotFoundException) {
        openExternalUrl(
            context = context,
            url = CommunityConfig.whatsAppWebUrl(),
            fallbackMessage = if (isId) "WhatsApp dan browser tidak tersedia di perangkat." else "Neither WhatsApp nor a web browser is available."
        )
    } catch (_: Exception) {
        openExternalUrl(
            context = context,
            url = CommunityConfig.whatsAppWebUrl(),
            fallbackMessage = if (isId) "Gagal membuka tautan WhatsApp." else "Unable to open WhatsApp link."
        )
    }
}
