package ir.milad.dlinkmifi.util

expect fun generateQrMatrix(content: String): List<List<Boolean>>

expect fun getLocalIpv4Addresses(): Set<String>

expect fun sendBatteryAlertNotification(title: String, message: String)
