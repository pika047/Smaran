package com.smaran.core.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.smaran.core.model.Occasion
import com.smaran.core.model.OccasionKind
import com.smaran.core.model.Note
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Shows and removes reminder and occasion notifications. One notification per note or occasion. */
@Singleton
internal class ReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val manager = NotificationManagerCompat.from(context)

    @SuppressLint("MissingPermission") // Checked by canNotify() just above.
    fun show(note: Note) {
        if (!canNotify(context)) return
        ensureChannel()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(note.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(note.text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            // Spec default: reminder text is visible on the lock screen, which helps older users.
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .addAction(0, context.getString(R.string.reminder_action_done), ReminderIntents.done(context, note.id))
            .addAction(0, context.getString(R.string.reminder_action_snooze), ReminderIntents.snooze(context, note.id))
            .build()

        manager.notify(notificationId(note.id), notification)
    }

    fun dismiss(noteId: Long) {
        manager.cancel(notificationId(noteId))
    }

    @SuppressLint("MissingPermission") // Checked by canNotify() just above.
    fun showOccasion(occasion: Occasion) {
        if (!canNotify(context)) return
        ensureOccasionChannel()
        val (titleRes, textRes) = when (occasion.kind) {
            OccasionKind.Birthday -> R.string.birthday_notification_title to R.string.birthday_notification_text
            OccasionKind.Anniversary -> R.string.anniversary_notification_title to R.string.anniversary_notification_text
        }
        val text = context.getString(textRes, occasion.name)

        val notification = NotificationCompat.Builder(context, OCCASION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(context.getString(titleRes))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .build()

        // A separate tag keeps occasion ids from clashing with note ids.
        manager.notify(OCCASION_TAG, notificationId(occasion.id), notification)
    }

    fun dismissOccasion(occasionId: Long) {
        manager.cancel(OCCASION_TAG, notificationId(occasionId))
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.reminder_channel_description)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** Its own channel, so people can see and control "Special days" separately in system settings. */
    private fun ensureOccasionChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            OCCASION_CHANNEL_ID,
            context.getString(R.string.occasion_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.occasion_channel_description)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun openAppIntent(): PendingIntent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        return PendingIntent.getActivity(context, 0, launch, PendingIntent.FLAG_IMMUTABLE)
    }

    private fun notificationId(noteId: Long): Int = noteId.hashCode()

    private companion object {
        const val CHANNEL_ID = "reminders"
        const val OCCASION_TAG = "occasion"
        const val OCCASION_CHANNEL_ID = "special_days"
    }
}

internal fun canNotify(context: Context): Boolean {
    val permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    return permissionGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
}
