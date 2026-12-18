package com.example.spazabook.ui.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.spazabook.ui.Models.AppNotification
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID
import android.app.NotificationChannel
import android.app.NotificationManager as AndroidNotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import com.example.spazabook.ui.MainActivity
import com.example.spazabook.R

object NotificationManager {
    // sharedPreferences file + keys (Android Developers, n.d.e)
    private const val PREFS_NAME = "notifications_prefs"
    private const val KEY_NOTIFICATIONS = "notifications_list"
    private const val CHANNEL_ID = "spazabook_alerts"

    // Returns the prefs file used to persist the notification list (Android Developers, n.d.e)
    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    //** Channels are required on Android 8.0 (API 26)+; safe to call repeatedly (Android Developers, n.d.b)
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "SpazaBook Alerts"
            val descriptionText = "Notifications for credit and stock alerts"
            val importance = AndroidNotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: AndroidNotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as AndroidNotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    //** Posts a system notification; tapping it opens MainActivity (Android Developers, n.d.a; n.d.f)
    private fun showSystemNotification(context: Context, title: String, message: String, targetType: String? = null, targetId: String? = null) {
        createNotificationChannel(context)

        // Android 13+ requires POST_NOTIFICATIONS to be granted at runtime (Android Developers, n.d.c)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        // intent that launches the app and carries the deep-link target (Android Developers, n.d.f)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            if (targetType != null) putExtra("targetType", targetType)
            if (targetId != null) putExtra("targetId", targetId)
        }

        // random request code keeps each notification's PendingIntent (and extras) distinct;
        // FLAG_IMMUTABLE is required when targeting Android 12+ (Android Developers, n.d.d)
        val pendingIntent = PendingIntent.getActivity(
            context,
            UUID.randomUUID().hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // builds the notification content and tap behaviour (Android Developers, n.d.a)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT) // pre-Android 8 priority
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // dismiss when tapped

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as AndroidNotificationManager
        // Unique ID - every alert appears separately instead of replacing the last one (Android Developers, n.d.a)
        notificationManager.notify(UUID.randomUUID().hashCode(), builder.build())
    }

    // loads saved notifications
    fun getNotifications(context: Context): List<AppNotification> {
        val prefs = getPrefs(context)
        val json = prefs.getString(KEY_NOTIFICATIONS, "[]")
        val type = object : TypeToken<List<AppNotification>>() {}.type
        return Gson().fromJson(json, type) ?: emptyList()
    }

    /** Saves the list as JSON; apply() writes asynchronously (Android Developers, n.d.e). */
    private fun saveNotifications(context: Context, notifications: List<AppNotification>) {
        val prefs = getPrefs(context)
        val json = Gson().toJson(notifications)
        prefs.edit().putString(KEY_NOTIFICATIONS, json).apply()
    }

    // Stores a notification in-app (newest first) and also shows a system notification
    fun addNotification(context: Context, title: String, message: String, targetType: String? = null, targetId: String? = null) {
        val notifications = getNotifications(context).toMutableList()
        val newNotification = AppNotification(
            id = UUID.randomUUID().toString(),
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            isRead = false,
            targetType = targetType,
            targetId = targetId
        )
        notifications.add(0, newNotification)
        saveNotifications(context, notifications)

        // triggers the push notification
        showSystemNotification(context, title, message, targetType, targetId)
    }

    // marks one notification as read (immutable data class copy)
    fun markAsRead(context: Context, notificationId: String) {
        val notifications = getNotifications(context).map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
        saveNotifications(context, notifications)
    }

    // marks every stored notification as read
    fun markAllAsRead(context: Context) {
        val notifications = getNotifications(context).map { it.copy(isRead = true) }
        saveNotifications(context, notifications)
    }

    // clears all stored notifications
    fun clearAll(context: Context) {
        saveNotifications(context, emptyList())
    }

    /**
     * sends credit alerts if enabled in settings: once on new credit, and once per
     * overdue day interval
     * a SharedPreferences flag prevents repeats (Android Developers, n.d.e)
     */
    fun checkCustomerCreditLogic(context: Context, customerId: String, customerName: String, overdueDays: Int, outstanding: Double, isNewCredit: Boolean = false) {
        val prefs = context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("notify_credit", true)
        if (!enabled) return

        if (isNewCredit) {
            addNotification(context, "New Credit Taken", "$customerName took new credit. Outstanding: R$outstanding", "CUSTOMER", customerId)
        }

        if (overdueDays > 0) {
            // De-duplication key: one alert per customer per milestone
            val notifKey = "notified_${customerName}_$overdueDays"
            if (prefs.getBoolean(notifKey, false)) return

            when (overdueDays) {
                3 -> {
                    addNotification(context, "Debt Overdue", "$customerName is 3 days overdue.", "CUSTOMER", customerId)
                    prefs.edit().putBoolean(notifKey, true).apply()
                }
                7 -> {
                    addNotification(context, "Debt Overdue", "$customerName is 7 days overdue.", "CUSTOMER", customerId)
                    prefs.edit().putBoolean(notifKey, true).apply()
                }
                14 -> {
                    addNotification(context, "Debt Overdue", "$customerName is 2 weeks overdue.", "CUSTOMER", customerId)
                    prefs.edit().putBoolean(notifKey, true).apply()
                }
                1 -> {
                    addNotification(context, "Debt Overdue", "$customerName is now overdue on their debt.", "CUSTOMER", customerId)
                    prefs.edit().putBoolean(notifKey, true).apply()
                }
            }
        }
    }

    /**
     * sends an out-of-stock or low-stock alert if its enabled in settings
     * The flag key includes the quantity, so each new stock level can alert once (Android Developers, n.d.e)
     */
    fun checkStockLogic(context: Context, stockId: String, stockName: String, quantity: Int, threshold: Int) {
        val prefs = context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("notify_stock", true)
        if (!enabled) return

        val notifKey = "notified_stock_${stockName}_$quantity"
        if (prefs.getBoolean(notifKey, false)) return

        if (quantity == 0) {
            addNotification(context, "Out of Stock", "$stockName is completely out of stock!", "STOCK", stockId)
            prefs.edit().putBoolean(notifKey, true).apply()
        } else if (quantity <= threshold) {
            addNotification(context, "Low Stock", "$stockName is running low ($quantity left).", "STOCK", stockId)
            prefs.edit().putBoolean(notifKey, true).apply()
        }
    }
}

/**
 * Stores in-app notifications, and also posts
 * system notifications for credit and stock alerts
 *
 * References:
 *
 * Android Developers, n.d.a. Create a notification. [online] Available at:
 * <https://developer.android.com/develop/ui/views/notifications/build-notification>
 * [Accessed 4 November 2026]
 *
 * Android Developers, n.d.b. Create and manage notification channels. [online] Available at:
 * <https://developer.android.com/develop/ui/views/notifications/channels>
 * [Accessed 4 November 2026]
 *
 * Android Developers, n.d.c. Notification runtime permission. [online] Available at:
 * <https://developer.android.com/develop/ui/views/notifications/notification-permission>
 * [Accessed 4 November 2026]
 *
 * Android Developers, n.d.d. PendingIntent. [online] Available at:
 * <https://developer.android.com/reference/android/app/PendingIntent>
 * [Accessed 4 November 2026]
 *
 * Android Developers, n.d.e. Save key-value data. [online] Available at:
 * <https://developer.android.com/training/data-storage/shared-preferences>
 * [Accessed 4 November 2026]
 *
 * Android Developers, n.d.f. Start an Activity from a notification. [online] Available at:
 * <https://developer.android.com/develop/ui/views/notifications/navigation>
 * [Accessed 4 November 2026]
 *
 * Google, n.d. Gson User Guide. [online] Available at:
 * <https://github.com/google/gson/blob/main/UserGuide.md>
 * [Accessed 4 November 2026]
 *
 */
