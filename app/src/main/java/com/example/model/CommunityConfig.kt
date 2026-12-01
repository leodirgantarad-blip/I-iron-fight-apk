package com.example.model

/**
 * Single configuration file for Credits, About, Community Channel & Donation/Feedback Contact (FASE 12).
 * Update [LINK_SALURAN_KOMUNITAS] or [NOMOR_WA_DONASI] here to change them everywhere in the app.
 */
object CommunityConfig {
    const val APP_NAME = "IRON FIGHT"
    const val APP_VERSION = "1.1.0"
    const val EDITION_LABEL = "ARS EDITION"
    const val CREATOR_NAME = "Leo Dirgantara / Iron Fight Dev"

    const val LINK_SALURAN_KOMUNITAS = "https://whatsapp.com/channel/0029Vb8XLU0ICVfk3AwgJw0C"
    const val NOMOR_WA_DONASI = "62882018048974"

    fun normalizedWhatsAppDigits(raw: String = NOMOR_WA_DONASI): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("0") && digits.length > 1 -> "62" + digits.drop(1)
            else -> digits
        }
    }

    fun displayWhatsAppNumber(raw: String = NOMOR_WA_DONASI): String {
        val digits = normalizedWhatsAppDigits(raw)
        return if (digits.isNotEmpty()) "+$digits" else raw.trim()
    }

    fun whatsAppAppUri(raw: String = NOMOR_WA_DONASI): String {
        val clean = normalizedWhatsAppDigits(raw)
        return "whatsapp://send?phone=$clean"
    }

    fun whatsAppWebUrl(raw: String = NOMOR_WA_DONASI): String {
        val clean = normalizedWhatsAppDigits(raw)
        return "https://wa.me/$clean"
    }

    fun communityChannelUrl(): String = LINK_SALURAN_KOMUNITAS.trim()
}
