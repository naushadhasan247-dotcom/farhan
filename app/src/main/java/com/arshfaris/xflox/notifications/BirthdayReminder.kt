package com.arshfaris.xflox.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.arshfaris.xflox.MainActivity
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class Birthday(val name: String, val day: Int, val month: Int) {
    /** 29 Feb birthdays are celebrated on 28 Feb in non-leap years. */
    fun isOn(date: Calendar): Boolean {
        val d = date.get(Calendar.DAY_OF_MONTH)
        val m = date.get(Calendar.MONTH) + 1
        if (d == day && m == month) return true
        val leapYear = date.getActualMaximum(Calendar.DAY_OF_YEAR) > 365
        return month == 2 && day == 29 && !leapYear && m == 2 && d == 28
    }

    val isValid: Boolean
        get() = name.isNotBlank() && month in 1..12 &&
            day in 1..intArrayOf(31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)[month - 1]
}

/** Birthdays are saved on this device only. */
object BirthdayStore {
    private const val PREFS = "xflox_birthdays"
    private const val KEY = "list"

    fun load(context: Context): List<Birthday> = runCatching {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]")
        val arr = JSONArray(raw)
        List(arr.length()) {
            val o = arr.getJSONObject(it)
            Birthday(o.getString("name"), o.getInt("day"), o.getInt("month"))
        }
    }.getOrDefault(emptyList())

    fun save(context: Context, list: List<Birthday>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("name", it.name).put("day", it.day).put("month", it.month))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
        schedule(context)
    }

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<BirthdayWorker>(6, TimeUnit.HOURS).build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            "xflox_birthdays",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}

class BirthdayWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val context = applicationContext
        val now = Calendar.getInstance()
        if (now.get(Calendar.HOUR_OF_DAY) < 7) return Result.success()
        val sent = context.getSharedPreferences("xflox_birthdays_sent", Context.MODE_PRIVATE)
        val today = "${now.get(Calendar.YEAR)}-${now.get(Calendar.DAY_OF_YEAR)}"
        BirthdayStore.load(context).filter { it.isOn(now) }.forEach { birthday ->
            val key = "${birthday.name}-${birthday.day}-${birthday.month}"
            val manager = NotificationManagerCompat.from(context)
            if (sent.getString(key, "") == today || !manager.areNotificationsEnabled()) return@forEach
            NotificationHelper.ensureChannels(context)
            val open = PendingIntent.getActivity(
                context,
                key.hashCode(),
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_SOCIAL)
                .setSmallIcon(context.applicationInfo.icon)
                .setContentTitle("\uD83C\uDF82 ${birthday.name} ka birthday hai!")
                .setContentText("Aaj wish karna mat bhoolna")
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            try {
                manager.notify(key.hashCode(), notification)
                sent.edit().putString(key, today).apply()
            } catch (_: SecurityException) {
            }
        }
        return Result.success()
    }
}
