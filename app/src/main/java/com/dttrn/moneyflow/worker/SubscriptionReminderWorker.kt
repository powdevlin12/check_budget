package com.dttrn.moneyflow.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dttrn.moneyflow.domain.repository.ISubscriptionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.text.NumberFormat
import java.util.Locale

@HiltWorker
class SubscriptionReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val subscriptionRepository: ISubscriptionRepository
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "subscription_reminders"
        const val WORK_NAME = "subscription_reminder_daily"
    }

    override suspend fun doWork(): Result {
        createNotificationChannel()
        val upcoming = subscriptionRepository.getUpcomingRenewals(3).first()
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))

        upcoming.forEachIndexed { index, sub ->
            val daysLeft = ((sub.nextBilling - System.currentTimeMillis()) / (24 * 60 * 60 * 1000L)).coerceAtLeast(0L)
            val daysText = if (daysLeft == 0L) "hôm nay!" else "sau $daysLeft ngày"
            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("🔔 ${sub.name} gia hạn $daysText")
                .setContentText("${formatter.format(sub.amount)} ₫ – ${billingCycleText(sub.billingCycle.name)}")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(1000 + index, notification)
        }
        return Result.success()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Subscription Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Nhắc nhở gia hạn dịch vụ" }
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    private fun billingCycleText(cycle: String) = when (cycle) {
        "WEEKLY" -> "hàng tuần"
        "MONTHLY" -> "hàng tháng"
        "YEARLY" -> "hàng năm"
        else -> cycle
    }
}
