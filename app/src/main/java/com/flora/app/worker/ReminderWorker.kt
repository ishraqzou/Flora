package com.flora.app.worker

import android.annotation.SuppressLint
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.flora.app.FloraApp
import com.flora.app.MainActivity
import com.flora.app.R
import com.flora.app.data.*
import com.flora.app.util.Util
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

object Scheduler {
    fun schedule(ctx: Context, r: Reminder) {
        val delay = maxOf(0L, r.nextTime - System.currentTimeMillis())
        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("id" to r.id))
            .build()
        WorkManager.getInstance(ctx).enqueueUniqueWork("reminder_${r.id}", ExistingWorkPolicy.REPLACE, req)
    }

    fun cancel(ctx: Context, id: Long) {
        WorkManager.getInstance(ctx).cancelUniqueWork("reminder_$id")
    }
}

class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        val id = inputData.getLong("id", -1)
        val dao = FloraDatabase.get(applicationContext).dao()
        val r = dao.getReminder(id) ?: return Result.success()
        if (!r.active || r.done) return Result.success()

        val enabled = applicationContext.dataStore.data.first()[Settings.NOTIF] ?: true
        val nm = NotificationManagerCompat.from(applicationContext)
        if (enabled && nm.areNotificationsEnabled()) {
            val pi = android.app.PendingIntent.getActivity(
                applicationContext, 0, android.content.Intent(applicationContext, MainActivity::class.java),
                android.app.PendingIntent.FLAG_IMMUTABLE)
            val n = NotificationCompat.Builder(applicationContext, FloraApp.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_leaf)
                .setContentTitle("🌱 ${r.plantName}")
                .setContentText("Il est temps : ${r.type}")
                .setContentIntent(pi).setAutoCancel(true).build()
            nm.notify(r.id.toInt(), n)
        }

        val now = System.currentTimeMillis()
        dao.insertJournal(JournalEntry(plantId = r.plantId, plantName = r.plantName, date = now,
            activity = "Rappel : ${r.type}", details = "Notification envoyée"))

        if (r.frequencyDays > 0) {
            var next = r.nextTime
            do { next += r.frequencyDays * Util.DAY } while (next <= now)
            val upd = r.copy(nextTime = next)
            dao.updateReminder(upd)
            Scheduler.schedule(applicationContext, upd)
        } else {
            dao.updateReminder(r.copy(done = true))
        }
        return Result.success()
    }
}
