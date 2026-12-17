package ir.milad.dlinkmifi.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ModemWidgetWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        ModemBatteryWidgetProvider.fetchAndStoreWidgetState(applicationContext)
        ModemBatteryWidgetProvider.updateAllWidgets(applicationContext)
        return Result.success()
    }
}
