package com.zerlina.pawhealth.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class NotificationWorker(
    val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val title = inputData.getString("title") ?: "Reminder"
        val message = inputData.getString("message") ?: "You have a new reminder."
        val type = inputData.getString("type") ?: "System"

        NotificationHelper.showNotification(
            context = context,
            title = title,
            message = message,
            type = type,
            saveToFirestore = true
        )

        return Result.success()
    }
}
