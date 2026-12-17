package ir.milad.dlinkmifi

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import ir.milad.dlinkmifi.network.AndroidContextHolder
import ir.milad.dlinkmifi.widget.ModemWidgetWorker
import java.util.concurrent.TimeUnit

class ModemApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidContextHolder.appContext = applicationContext

        val request = PeriodicWorkRequestBuilder<ModemWidgetWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "dlink_mifi_battery_widget_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
