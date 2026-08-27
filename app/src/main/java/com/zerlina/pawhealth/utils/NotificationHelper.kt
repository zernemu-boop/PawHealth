package com.zerlina.pawhealth.utils

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.zerlina.pawhealth.models.Notification
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object NotificationHelper {
    private const val CHANNEL_ID = "paw_health_notifications"
    private const val CHANNEL_NAME = "Paw Health Reminders"

    @SuppressLint("MissingPermission")
    fun showNotification(
        context: Context, 
        title: String, 
        message: String, 
        type: String = "System",
        saveToFirestore: Boolean = true,
        targetUserId: String? = null
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)

        if (saveToFirestore) {
            saveNotification(title, message, type, targetUserId)
        }
    }

    private fun saveNotification(title: String, message: String, type: String, targetUserId: String? = null) {
        val uid = targetUserId ?: FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance().getReference("notifications")
        val id = database.push().key ?: return
        val notification = Notification(
            id = id,
            userId = uid,
            title = title,
            message = message,
            type = type
        )
        database.child(id).setValue(notification)
    }

    fun scheduleVaccinationReminder(
        context: Context,
        petId: String,
        petName: String,
        vaccineName: String,
        dueDate: String
    ) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(dueDate) ?: return
            
            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.add(Calendar.DAY_OF_YEAR, -2) // 2 days before
            
            val reminderTime = calendar.timeInMillis
            val currentTime = System.currentTimeMillis()
            val delay = reminderTime - currentTime

            if (delay > 0) {
                val data = workDataOf(
                    "title" to "Vaccination Reminder",
                    "message" to "$petName's $vaccineName is due in 2 days.",
                    "type" to "Vaccine"
                )

                val request = OneTimeWorkRequestBuilder<NotificationWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(data)
                    .build()

                WorkManager.getInstance(context).enqueueUniqueWork(
                    "vaccine_${petId}_$vaccineName",
                    ExistingWorkPolicy.REPLACE,
                    request
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
