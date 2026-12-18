package com.example.spazabook.ui.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationManagerTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Clear prefs before each test
        NotificationManager.clearAll(context)
        context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        NotificationManager.clearAll(context)
        context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun testAddNotification() {
        NotificationManager.addNotification(context, "Test Title", "Test Message", "TEST", "123")
        val notifications = NotificationManager.getNotifications(context)
        
        assertEquals(1, notifications.size)
        assertEquals("Test Title", notifications[0].title)
        assertEquals("Test Message", notifications[0].message)
        assertEquals("TEST", notifications[0].targetType)
        assertEquals("123", notifications[0].targetId)
        assertEquals(false, notifications[0].isRead)
    }

    @Test
    fun testMarkAsRead() {
        NotificationManager.addNotification(context, "Test Title", "Test Message", "TEST", "123")
        var notifications = NotificationManager.getNotifications(context)
        val notifId = notifications[0].id
        
        NotificationManager.markAsRead(context, notifId)
        notifications = NotificationManager.getNotifications(context)
        assertTrue(notifications[0].isRead)
    }

    @Test
    fun testCreditNotificationLogic() {
        // Enable setting
        context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("notify_credit", true)
            .commit()

        // 3 days overdue
        NotificationManager.checkCustomerCreditLogic(
            context = context,
            customerId = "id_john",
            customerName = "John Doe",
            overdueDays = 3,
            outstanding = 150.0,
            isNewCredit = false
        )

        var notifications = NotificationManager.getNotifications(context)
        assertEquals(1, notifications.size)
        assertEquals("Debt Overdue", notifications[0].title)
        assertTrue(notifications[0].message.contains("3 days overdue"))

        // Run again with 3 days, should not create a duplicate because of SharedPreferences spam logic
        NotificationManager.checkCustomerCreditLogic(
            context = context,
            customerId = "id_john",
            customerName = "John Doe",
            overdueDays = 3,
            outstanding = 150.0,
            isNewCredit = false
        )
        notifications = NotificationManager.getNotifications(context)
        assertEquals(1, notifications.size) // still 1

        // New credit taken
        NotificationManager.checkCustomerCreditLogic(
            context = context,
            customerId = "id_john",
            customerName = "John Doe",
            overdueDays = 0,
            outstanding = 250.0,
            isNewCredit = true
        )
        notifications = NotificationManager.getNotifications(context)
        assertEquals(2, notifications.size)
        assertEquals("New Credit Taken", notifications[0].title) // newest first
    }

    @Test
    fun testStockNotificationLogic() {
        // Enable setting
        context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("notify_stock", true)
            .commit()

        // Low stock
        NotificationManager.checkStockLogic(context, "id_bread", "Bread", 5, 10)
        
        var notifications = NotificationManager.getNotifications(context)
        assertEquals(1, notifications.size)
        assertEquals("Low Stock", notifications[0].title)
        
        // Out of stock
        NotificationManager.checkStockLogic(context, "id_milk", "Milk", 0, 10)
        notifications = NotificationManager.getNotifications(context)
        assertEquals(2, notifications.size)
        assertEquals("Out of Stock", notifications[0].title)
    }
}
