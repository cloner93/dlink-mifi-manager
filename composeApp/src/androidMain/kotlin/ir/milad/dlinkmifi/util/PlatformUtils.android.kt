package ir.milad.dlinkmifi.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import ir.milad.dlinkmifi.MainActivity
import ir.milad.dlinkmifi.R
import ir.milad.dlinkmifi.network.AndroidContextHolder
import java.net.Inet4Address
import java.net.NetworkInterface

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
    val ctx = AndroidContextHolder.appContext ?: return
    runCatching {
        val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = "modem_battery_alerts"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "هشدار شارژ و سلامت باتری مودم",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "اعلان کمبود شارژ و تکمیل شارژ باتری مودم جیبی"
            }
            manager.createNotificationChannel(channel)
        }

        val launchIntent = Intent(ctx, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            ctx,
            2001,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(ctx, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(ctx)
        }

        val notification = builder
            .setSmallIcon(R.drawable.ic_launcher_modem)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(2001, notification)
    }
}
