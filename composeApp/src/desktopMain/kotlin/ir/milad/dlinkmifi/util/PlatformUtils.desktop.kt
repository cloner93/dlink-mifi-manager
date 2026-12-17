package ir.milad.dlinkmifi.util

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.awt.Color
import java.awt.RenderingHints
import java.awt.SystemTray
import java.awt.Toolkit
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.net.Inet4Address
import java.net.NetworkInterface

private object DesktopTrayHelper {
    @Volatile
    private var trayIcon: TrayIcon? = null

    fun showNotification(title: String, message: String) {
        runCatching { Toolkit.getDefaultToolkit().beep() }
        if (!SystemTray.isSupported()) return
        runCatching {
            val icon = trayIcon ?: synchronized(this) {
                trayIcon ?: createAndAddTrayIcon().also { trayIcon = it }
            }
            icon.displayMessage(title, message, TrayIcon.MessageType.WARNING)
        }
    }

    private fun createAndAddTrayIcon(): TrayIcon {
        val image = BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB)
        val g = image.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(0x0F, 0x17, 0x2A)
        g.fillOval(0, 0, 16, 16)
        g.color = Color(0x22, 0xC5, 0x5E)
        g.fillOval(4, 4, 8, 8)
        g.dispose()

        val icon = TrayIcon(image, "D-Link MiFi Manager")
        icon.isImageAutoSize = true
        SystemTray.getSystemTray().add(icon)
        return icon
    }
}

actual fun generateQrMatrix(content: String): List<List<Boolean>> = runCatching {
    val hints = mapOf(
        EncodeHintType.CHARACTER_SET to "UTF-8",
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.MARGIN to 1
    )
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints)
    List(matrix.height) { y ->
        List(matrix.width) { x -> matrix.get(x, y) }
    }
}.getOrDefault(emptyList())

actual fun getLocalIpv4Addresses(): Set<String> = runCatching {
    buildSet {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@buildSet
        while (interfaces.hasMoreElements()) {
            val iface = interfaces.nextElement()
            val addrs = iface.inetAddresses
            while (addrs.hasMoreElements()) {
                val addr = addrs.nextElement()
                if (addr is Inet4Address && !addr.isLoopbackAddress) {
                    addr.hostAddress?.let { add(it) }
                }
            }
        }
    }
}.getOrDefault(emptySet())

actual fun sendBatteryAlertNotification(title: String, message: String) {
    DesktopTrayHelper.showNotification(title, message)
}
