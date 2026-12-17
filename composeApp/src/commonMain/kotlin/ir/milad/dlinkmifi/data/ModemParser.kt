package ir.milad.dlinkmifi.data

import kotlinx.serialization.json.Json
import kotlin.random.Random

object ModemParser {

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val ussdRegex = Regex("""\*[\d*]+#""")

    fun unwrapJsonp(raw: String, callbackName: String = "cb"): String {
        var trimmed = raw.trim()
        if (trimmed.endsWith(";")) {
            trimmed = trimmed.dropLast(1).trim()
        }
        val prefix = "$callbackName("
        val openIdx = trimmed.indexOf(prefix)
        val inner = if (openIdx >= 0 && trimmed.endsWith(")")) {
            trimmed.substring(openIdx + prefix.length, trimmed.length - 1).trim()
        } else {
            val genericOpen = trimmed.indexOf('(')
            if (genericOpen > 0 && trimmed.endsWith(")")) {
                trimmed.substring(genericOpen + 1, trimmed.length - 1).trim()
            } else {
                trimmed
            }
        }
        return if (inner.startsWith("\"") && inner.endsWith("\"")) {
            runCatching { json.decodeFromString<String>(inner) }.getOrElse {
                inner.removeSurrounding("\"")
                    .replace("\\\"", "\"")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r")
                    .replace("\\t", "\t")
            }
        } else {
            inner
        }
    }

    fun extractXmlTag(xml: String, tag: String): String {
        val pattern = Regex("<$tag>(.*?)</$tag>", setOf(RegexOption.DOT_MATCHES_ALL))
        val rawValue = pattern.find(xml)?.groupValues?.get(1)?.trim() ?: return ""
        return decodeXmlEntities(rawValue)
    }

    fun extractXmlItems(xml: String, itemTag: String = "Item"): List<String> {
        val pattern = Regex("<$itemTag>(.*?)</$itemTag>", setOf(RegexOption.DOT_MATCHES_ALL))
        return pattern.findAll(xml).map { it.groupValues[1] }.toList()
    }

    fun parseDashboard(rawJsonp: String): DashboardInfo {
        val xml = unwrapJsonp(rawJsonp)
        val batteryText = extractXmlTag(xml, "batteryPercent").ifBlank { "0%" }
        val batteryInt = batteryText.filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 100) ?: 0
        val networkRaw = extractXmlTag(xml, "networkType")
        val normalizedNet = networkRaw.replace(Regex("\\s+"), " ").trim()
        return DashboardInfo(
            batteryPercentText = batteryText,
            batteryLevel = batteryInt,
            uptime = extractXmlTag(xml, "functionTimes"),
            connectedClients = extractXmlTag(xml, "hotcount").toIntOrNull() ?: 0,
            hwVersion = extractXmlTag(xml, "hwVersion"),
            swVersion = extractXmlTag(xml, "swVersion"),
            imei = extractXmlTag(xml, "imei"),
            iccid = extractXmlTag(xml, "dashIccid"),
            wanIp = extractXmlTag(xml, "ipAddress"),
            hasSim = extractXmlTag(xml, "issim").equals("true", ignoreCase = true),
            macAddress = extractXmlTag(xml, "macAddress"),
            networkType = normalizedNet,
            networkMask = extractXmlTag(xml, "networkmask"),
            strengthDbm = extractXmlTag(xml, "strengthDbm"),
            strengthLevel = extractXmlTag(xml, "strengthLevel").toIntOrNull()?.coerceIn(0, 5) ?: 0,
            sinr = extractXmlTag(xml, "dashSinr"),
            band = extractXmlTag(xml, "dashBand"),
            wifiSsid = extractXmlTag(xml, "wifihotname"),
            wifiSecurity = extractXmlTag(xml, "wifisafetype"),
            serialNumber = extractXmlTag(xml, "sn")
        )
    }

    fun parseInternetConnection(rawJsonp: String): InternetConnectionInfo {
        val xml = unwrapJsonp(rawJsonp)
        val netCode = extractXmlTag(xml, "netType").toIntOrNull() ?: 2
        return InternetConnectionInfo(
            isDataOpen = extractXmlTag(xml, "isDataOpen").equals("true", ignoreCase = true),
            isRoaming = extractXmlTag(xml, "isRoaming").equals("true", ignoreCase = true),
            hasSim = extractXmlTag(xml, "issim").equals("true", ignoreCase = true),
            netMode = NetworkMode.fromCode(netCode)
        )
    }

    fun parseTrafficStats(rawJsonp: String): TrafficStatsInfo {
        val xml = unwrapJsonp(rawJsonp)
        val downloaded = extractXmlTag(xml, "m__ip")
        if (downloaded.equals("false", ignoreCase = true)) {
            return TrafficStatsInfo(
                hasSim = false,
                downloaded = "0K",
                uploaded = "0K",
                speed = "0K/s",
                total = "0K"
            )
        }
        return TrafficStatsInfo(
            hasSim = true,
            downloaded = downloaded.ifBlank { "0K" },
            uploaded = extractXmlTag(xml, "mac__address").ifBlank { "0K" },
            speed = extractXmlTag(xml, "speed").ifBlank { "0K/s" },
            total = extractXmlTag(xml, "sumstatis").ifBlank { "0K" }
        )
    }

    fun parseConnectedDevices(rawJsonp: String): List<ConnectedDevice> {
        val xml = unwrapJsonp(rawJsonp)
        return extractXmlItems(xml, "Item").mapNotNull { itemXml ->
            val ip = extractXmlTag(itemXml, "m__ip")
            val mac = extractXmlTag(itemXml, "mac__address")
            if (ip.isBlank() && mac.isBlank()) null else ConnectedDevice(ip = ip, mac = mac)
        }
    }

    fun parseSmsPage(rawJsonp: String): SmsPageResponse {
        val jsonBody = unwrapJsonp(rawJsonp)
        return json.decodeFromString<SmsPageResponse>(jsonBody)
    }

    fun parseStateInt(rawJsonp: String): Int {
        val jsonBody = unwrapJsonp(rawJsonp)
        return runCatching { json.decodeFromString<StateIntResponse>(jsonBody).state }.getOrDefault(0)
    }

    fun parseStateString(rawJsonp: String): String {
        val jsonBody = unwrapJsonp(rawJsonp)
        return runCatching { json.decodeFromString<StateStringResponse>(jsonBody).state }.getOrDefault("")
    }

    fun extractUssdCodes(text: String): List<String> =
        ussdRegex.findAll(text).map { it.value }.distinct().toList()

    fun parseWifiSettings(rawJsonp: String): WifiSettingsInfo {
        val xml = unwrapJsonp(rawJsonp)
        val ssid = extractXmlTag(xml, "m__ip")
            .replace("0x92", "<")
            .replace("0x93", ">")
        val password = extractXmlTag(xml, "mac__address")
            .replace("0x92", "<")
            .replace("0x93", ">")
        val maxClients = extractXmlTag(xml, "maxnum").toIntOrNull()?.coerceIn(1, 10) ?: 10
        return WifiSettingsInfo(
            ssid = ssid,
            password = password,
            maxClients = maxClients,
            isBroadcast = extractXmlTag(xml, "iswifihot").ifBlank { "1" },
            bandType = extractXmlTag(xml, "bandtype").toIntOrNull() ?: 0,
            wifiType = extractXmlTag(xml, "wifitype").toIntOrNull() ?: 1,
            isHidden = extractXmlTag(xml, "isHide").equals("true", ignoreCase = true)
        )
    }

    fun validateWifiCredentials(ssid: String, password: String): String? {
        val cleanSsid = ssid.trim()
        val cleanPassword = password.trim()
        fun isAsciiSafe(s: String): Boolean = s.all { it.code in 1..254 && it != '"' && it != '\'' }

        if (cleanSsid.isEmpty()) {
            return "نام وای‌فای نمی‌تواند خالی باشد."
        }
        if (cleanSsid.length > 32) {
            return "نام وای‌فای باید حداکثر ۳۲ کاراکتر باشد."
        }
        if (cleanSsid.contains(' ')) {
            return "نام وای‌فای نباید شامل فاصله (Space) باشد."
        }
        if (!isAsciiSafe(cleanSsid)) {
            return "نام وای‌فای فقط باید شامل حروف و اعداد انگلیسی و نمادهای مجاز باشد."
        }

        if (cleanPassword.length !in 8..60) {
            return "رمز وای‌فای باید بین ۸ تا ۶۰ کاراکتر باشد."
        }
        if (cleanPassword.contains(' ')) {
            return "رمز وای‌فای نباید شامل فاصله (Space) باشد."
        }
        if (!isAsciiSafe(cleanPassword)) {
            return "رمز وای‌فای فقط باید شامل حروف، اعداد و نمادهای انگلیسی مجاز باشد."
        }
        return null
    }

    fun parseMacFilter(rawJsonp: String): MacFilterInfo {
        val xml = unwrapJsonp(rawJsonp)
        val status = extractXmlTag(xml, "macStatus")
        val allMac = extractXmlTag(xml, "allMac")
        val macs = allMac
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(10)
        return MacFilterInfo(
            isDenyEnabled = status == "2",
            blockedMacs = macs
        )
    }

    fun validateMacAddress(mac: String): String? {
        val clean = mac.trim().lowercase()
        val macRegex = Regex("^([0-9a-f]{2}:){5}[0-9a-f]{2}$")
        if (!macRegex.matches(clean)) {
            return "فرمت نشانی مک معتبر نیست (مثال: 40:4d:8e:6d:80:7d)."
        }
        if (clean == "00:00:00:00:00:00" || clean == "ff:ff:ff:ff:ff:ff") {
            return "نشانی مک وارد شده معتبر نیست."
        }
        val secondCharVal = clean[1].digitToInt(16)
        if (secondCharVal % 2 != 0) {
            return "نشانی مک چندپخشی مجاز نیست (باید یکتا باشد)."
        }
        return null
    }

    fun buildWifiQrPayload(ssid: String, password: String, isHidden: Boolean): String {
        fun escapeQr(value: String): String = value
            .replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(",", "\\,")
            .replace(":", "\\:")
            .replace("\"", "\\\"")

        return "WIFI:T:WPA;S:${escapeQr(ssid)};P:${escapeQr(password)};H:${if (isHidden) "true" else "false"};;"
    }

    fun generateGuestPassword(): String {
        val digits = Random.nextInt(1000, 10000)
        return "Guest$digits"
    }

    private fun decodeXmlEntities(value: String): String =
        value
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
}
