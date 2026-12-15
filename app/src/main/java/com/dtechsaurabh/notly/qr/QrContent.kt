package com.dtechsaurabh.notly.qr

import java.net.URI
import java.net.URLDecoder

/**
 * Parsed QR content. [raw] always keeps the complete scanned text.
 */
sealed interface QrContent {
    val raw: String

    data class Url(override val raw: String, val url: String) : QrContent

    data class Text(override val raw: String) : QrContent

    data class Email(
        override val raw: String,
        val address: String,
        val subject: String?,
        val body: String?
    ) : QrContent

    data class Phone(override val raw: String, val number: String) : QrContent

    data class Wifi(
        override val raw: String,
        val ssid: String,
        val security: String,
        val password: String?,
        val hidden: Boolean
    ) : QrContent

    data class Contact(
        override val raw: String,
        val name: String?,
        val phones: List<String>,
        val emails: List<String>,
        val organization: String?
    ) : QrContent

    data class Sms(override val raw: String, val number: String, val message: String?) : QrContent

    data class Other(override val raw: String, val scheme: String?) : QrContent
}

/**
 * Turns raw QR text into a typed [QrContent]. Pure Kotlin, so it is easy to
 * test and never touches the Android framework.
 */
object QrContentParser {

    private val SCHEME_REGEX = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):")

    /** URI schemes we treat as structured content instead of plain text. */
    private val KNOWN_SCHEMES = setOf(
        "geo", "otpauth", "bitcoin", "ethereum", "market", "upi", "intent",
        "file", "content", "ftp", "ftps", "spotify", "youtube", "whatsapp"
    )

    fun parse(raw: String): QrContent {
        val value = raw.trim()
        if (value.isEmpty()) return QrContent.Text(raw)

        wifi(value)?.let { return it }
        vCard(value)?.let { return it }
        if (value.startsWith("mailto:", ignoreCase = true)) {
            mailto(value)?.let { return it }
        }
        if (value.startsWith("tel:", ignoreCase = true)) {
            tel(value)?.let { return it }
        }
        if (value.startsWith("sms:", ignoreCase = true) || value.startsWith("smsto:", ignoreCase = true)) {
            sms(value)?.let { return it }
        }
        webUrl(value)?.let { return QrContent.Url(raw, it) }
        other(value)?.let { return it }
        return QrContent.Text(raw)
    }

    // ── Wi-Fi ───────────────────────────────────────────────────────────

    private fun wifi(raw: String): QrContent.Wifi? {
        if (!raw.startsWith("WIFI:", ignoreCase = true)) return null
        val fields = parseWifiFields(raw.substring(5))
        val ssid = fields["S"] ?: return null
        return QrContent.Wifi(
            raw = raw,
            ssid = ssid,
            security = fields["T"].orEmpty().ifBlank { "nopass" },
            password = fields["P"]?.takeIf { it.isNotEmpty() },
            hidden = fields["H"]?.equals("true", ignoreCase = true) == true
        )
    }

    /** Parses `S:name;T:WPA;P:secret;` while honouring escaped `\;`, `\:` and `\\`. */
    private fun parseWifiFields(body: String): Map<String, String> {
        val fields = mutableMapOf<String, String>()
        val key = StringBuilder()
        val value = StringBuilder()
        var inValue = false
        var index = 0

        while (index < body.length) {
            val char = body[index]
            when {
                char == '\\' && index + 1 < body.length -> {
                    index++
                    (if (inValue) value else key).append(body[index])
                }

                char == ':' && !inValue -> inValue = true

                char == ';' -> {
                    if (key.isNotEmpty()) fields[key.toString().uppercase()] = value.toString()
                    key.clear()
                    value.clear()
                    inValue = false
                }

                else -> (if (inValue) value else key).append(char)
            }
            index++
        }
        if (key.isNotEmpty()) fields[key.toString().uppercase()] = value.toString()
        return fields
    }

    // ── Contact (vCard) ─────────────────────────────────────────────────

    private fun vCard(raw: String): QrContent.Contact? {
        if (!raw.startsWith("BEGIN:VCARD", ignoreCase = true)) return null

        var name: String? = null
        var organization: String? = null
        val phones = mutableListOf<String>()
        val emails = mutableListOf<String>()

        raw.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
            val key = line.substringBefore(':', "")
                .substringBefore(';')
                .substringAfterLast('.')
                .uppercase()
            val value = line.substringAfter(':', "").trim()
            when (key) {
                "FN" -> name = value
                "N" -> if (name.isNullOrBlank()) {
                    name = value.split(';')
                        .filter { it.isNotBlank() }
                        .reversed()
                        .joinToString(" ")
                }

                "TEL" -> if (value.isNotBlank()) phones += value
                "EMAIL" -> if (value.isNotBlank()) emails += value
                "ORG" -> organization = value.replace(';', ' ').trim()
            }
        }

        return QrContent.Contact(
            raw = raw,
            name = name?.takeIf { it.isNotBlank() },
            phones = phones,
            emails = emails,
            organization = organization?.takeIf { it.isNotBlank() }
        )
    }

    // ── Email / phone / SMS ─────────────────────────────────────────────

    private fun mailto(raw: String): QrContent.Email? = try {
        val uri = URI(raw)
        // mailto is an opaque URI, so rawQuery is null – split it manually.
        val schemeSpecificPart = uri.schemeSpecificPart
        val address = schemeSpecificPart
            .substringBefore('?')
            .removePrefix("//")
            .trim()
        if (address.isEmpty()) null else {
            val params = queryParams(
                schemeSpecificPart.substringAfter('?', "").ifBlank { null }
            )
            QrContent.Email(
                raw = raw,
                address = address,
                subject = params["subject"],
                body = params["body"]
            )
        }
    } catch (_: Exception) {
        null
    }

    private fun tel(raw: String): QrContent.Phone? =
        raw.substringAfter(':').trim()
            .takeIf { it.isNotEmpty() }
            ?.let { QrContent.Phone(raw, it) }

    private fun sms(raw: String): QrContent.Sms? {
        val body = raw.substringAfter(':').removePrefix("//")
        val base = body.substringBefore('?')
        val number = base.substringBefore(':').trim()
        if (number.isEmpty()) return null

        val inlineMessage = base.substringAfter(':', "").ifBlank { null }
        val queryMessage = queryParams(body.substringAfter('?', "").ifBlank { null })["body"]
        return QrContent.Sms(raw, number, queryMessage ?: inlineMessage)
    }

    private fun queryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        return rawQuery.split('&')
            .filter { it.isNotBlank() }
            .associate { pair ->
                val key = pair.substringBefore('=')
                val value = pair.substringAfter('=', "")
                key.lowercase() to URLDecoder.decode(value, "UTF-8")
            }
    }

    // ── URL / other schemes ─────────────────────────────────────────────

    /** Only http(s) URLs (or explicit www. hosts) count as website links. */
    private fun webUrl(raw: String): String? {
        val candidate = when {
            raw.startsWith("http://", ignoreCase = true) ||
                raw.startsWith("https://", ignoreCase = true) -> raw

            raw.startsWith("www.", ignoreCase = true) -> "https://$raw"
            else -> return null
        }
        return try {
            val uri = URI(candidate)
            candidate.takeIf { !uri.host.isNullOrBlank() }
        } catch (_: Exception) {
            null
        }
    }

    private fun other(raw: String): QrContent.Other? {
        val scheme = SCHEME_REGEX.find(raw)?.groupValues?.get(1)?.lowercase() ?: return null
        // Invalid http(s) values stay plain text instead of becoming "other" links.
        if (scheme == "http" || scheme == "https") return null
        val rest = raw.substringAfter(':')
        val looksLikeUri = rest.startsWith("//") || scheme in KNOWN_SCHEMES
        return if (looksLikeUri) QrContent.Other(raw, scheme) else null
    }
}
