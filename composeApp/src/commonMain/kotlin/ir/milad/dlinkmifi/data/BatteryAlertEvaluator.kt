package ir.milad.dlinkmifi.data

import ir.milad.dlinkmifi.storage.PlatformPreferences
import ir.milad.dlinkmifi.util.sendBatteryAlertNotification

data class BatteryAlertEvent(
    val title: String,
    val message: String
)

object BatteryAlertEvaluator {

    fun determineNextZone(
        level: Int,
        currentZone: String,
        lowEnabled: Boolean,
        lowThreshold: Int,
        fullEnabled: Boolean,
        fullThreshold: Int
    ): Pair<String, BatteryAlertEvent?> {
        if (lowEnabled && level <= lowThreshold) {
            val event = if (currentZone != "LOW") {
                BatteryAlertEvent(
                    title = "هشدار کمبود شارژ مودم",
                    message = "شارژ باتری مودم به $level٪ رسیده است. لطفاً مودم را به شارژر متصل کنید."
                )
            } else {
                null
            }
            return "LOW" to event
        }

        if (fullEnabled && level >= fullThreshold) {
            val event = if (currentZone != "HIGH") {
                BatteryAlertEvent(
                    title = "محافظت از سلامت باتری مودم",
                    message = "شارژ باتری مودم به $level٪ رسید. برای جلوگیری از آسیب و باد کردن باتری، شارژر را جدا کنید."
                )
            } else {
                null
            }
            return "HIGH" to event
        }

        val shouldResetToNormal = when (currentZone) {
            "LOW" -> !lowEnabled || level >= lowThreshold + 3
            "HIGH" -> !fullEnabled || level <= fullThreshold - 3
            else -> true
        }
        val nextZone = if (shouldResetToNormal) "NORMAL" else currentZone
        return nextZone to null
    }

    fun evaluateAndNotify(level: Int, prefs: PlatformPreferences) {
        val (nextZone, event) = determineNextZone(
            level = level,
            currentZone = prefs.lastBatteryAlertZone,
            lowEnabled = prefs.batteryLowAlertEnabled,
            lowThreshold = prefs.batteryLowThreshold,
            fullEnabled = prefs.batteryFullProtectionEnabled,
            fullThreshold = prefs.batteryFullThreshold
        )
        prefs.lastBatteryAlertZone = nextZone
        if (event != null) {
            sendBatteryAlertNotification(event.title, event.message)
        }
    }
}
