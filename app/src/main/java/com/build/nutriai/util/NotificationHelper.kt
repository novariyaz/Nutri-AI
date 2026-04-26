package com.build.nutriai.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.build.nutriai.MainActivity
import com.build.nutriai.R

object NotificationHelper {
    private const val CHANNEL_ID = "nutriai_notifications"
    private const val CHANNEL_NAME = "Daily Motivation & Reminders"
    private const val CHANNEL_DESC = "Notifications to keep you on track with your nutrition goals"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotification(context: Context, title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Ensure this exists or use a generic one
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    val motivationalQuotes = listOf(
        "Take care of your body. It's the only place you have to live.",
        "A healthy outside starts from the inside.",
        "Every bite you take is either fighting disease or feeding it.",
        "Fuel your body, feed your soul.",
        "Your health is an investment, not an expense.",
        "Don't start a diet that has an expiration date. Focus on a lifestyle that lasts forever.",
        "Food is the most primitive form of comfort.",
        "Good food is the foundation of genuine happiness."
    )

    fun getRandomQuote(): String = motivationalQuotes.random()

    fun getAggressionLevel(hoursLeft: Int): Int {
        return when {
            hoursLeft > 3 -> 0 // Gentle
            hoursLeft == 3 -> 1 // Light Roast
            hoursLeft == 2 -> 2 // Pressure
            else -> 3 // Peak Intensity
        }
    }

    private val morningMessages = listOf(
        "Wakey wakey! Time to become the main character. 🌅",
        "Rise and grind. Your future self is watching. 👀",
        "5 AM club? Let's get those gains while they sleep. 💪",
        "Morning! Don't let your goals be dreams today. ✨",
        "Sun's up, tasks up. Let's get it. 🚀"
    )

    private val gentleMessages = listOf(
        "Hey bestie, just a quick check on those goals. ✨",
        "Your tracker is looking a bit lonely. Want to update it? 🥺",
        "Remember why you started! You've got this. 🙌",
        "Hydration check! 💧 Have you logged your water yet?",
        "Consistent vibes only. Let's finish those tasks. 📈"
    )

    private val lightRoastMessages = listOf(
        "3 hours left. Are we actually doing this or just vibing? 🤔",
        "The couch isn't going anywhere, but your goals are. 🏃‍♂️",
        "Your streak is hanging by a thread. Just saying. 🧵",
        "If scrolling was a sport, you'd be a pro. Log your food! 📱",
        "Calculating the amount of effort you've put in... Error 404. 🤖"
    )

    private val pressureMessages = listOf(
        "2 hours left. This is getting awkward. 😬",
        "I'm not mad, just disappointed. Log your protein. 🥛",
        "You said 'tomorrow' yesterday. It's today now. 🕒",
        "The gym isn't going to visit itself. Move it! 🏋️‍♂️",
        "Your laziness is impressive, but your goals are suffering. 📉"
    )

    private val peakIntensityMessages = listOf(
        "1 HOUR LEFT. PANIC MODE ENGAGED. 🔥",
        "CLOSE THE APP AND LOG THE DATA. NOW. 👹",
        "Are we failing today? Because it looks like we're failing. 💀",
        "Final boss level laziness detected. Prove me wrong. 🥊",
        "THE STREAK IS ON THE LINE. DON'T BE THAT PERSON. 🛑"
    )

    fun getRandomMessage(level: Int, mode: String): String {
        val list = when (mode) {
            "gentle" -> gentleMessages
            "aggressive" -> {
                when (level) {
                    0 -> gentleMessages
                    1 -> lightRoastMessages
                    2 -> pressureMessages
                    else -> peakIntensityMessages
                }
            }
            else -> { // balanced
                when (level) {
                    0, 1 -> gentleMessages
                    2 -> lightRoastMessages
                    else -> pressureMessages
                }
            }
        }
        return list.random()
    }

    fun getMorningMessage() = morningMessages.random()
}
