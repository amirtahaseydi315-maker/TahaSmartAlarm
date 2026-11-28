package com.taha.smartalarm

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import java.util.Calendar

class MainActivity : Activity() {
    private lateinit var nameInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var timePicker: TimePicker
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermission()
        makeChannel()
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(0xFF10152B.toInt())
        }
        fun label(text: String, size: Float = 17f) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 12, 0, 8)
        }
        val title = label("TAHA SMART ALARM", 25f).apply { gravity = Gravity.CENTER }
        root.addView(title, match())
        root.addView(label("اسم شخصی که باید بیدار شود"))
        nameInput = EditText(this).apply {
            hint = "مثلاً امیر"; setSingleLine(); textSize = 18f
            setTextColor(0xFFFFFFFF.toInt()); setHintTextColor(0xFFB8BCD0.toInt())
        }
        root.addView(nameInput, match())
        root.addView(label("پیامی که با صدای بلند خوانده می‌شود"))
        messageInput = EditText(this).apply {
            hint = "مثلاً وقت قرص خوردنه، پاشو!"; minLines = 2
            setTextColor(0xFFFFFFFF.toInt()); setHintTextColor(0xFFB8BCD0.toInt())
        }
        root.addView(messageInput, match())
        root.addView(label("ساعت آلارم"))
        timePicker = TimePicker(this).apply { setIs24HourView(true) }
        root.addView(timePicker, match())
        val save = Button(this).apply {
            text = "ذخیره و فعال‌کردن آلارم"
            setOnClickListener { scheduleAlarm() }
        }
        val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 58).apply { topMargin = 22 }
        root.addView(save, params)
        status = label("برای زنگ خوردن در زمان دقیق، اجازه آلارم و اعلان را فعال کن.", 14f)
        root.addView(status, match())
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun match() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 20)
        }
    }

    private fun makeChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel("taha_alarm", "Taha alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Voice alarm notifications"
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun scheduleAlarm() {
        val person = nameInput.text.toString().trim()
        val message = messageInput.text.toString().trim()
        if (person.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "لطفاً اسم و پیام را وارد کن", Toast.LENGTH_LONG).show()
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, timePicker.hour)
            set(Calendar.MINUTE, timePicker.minute)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("person", person); putExtra("message", message)
        }
        val pi = PendingIntent.getBroadcast(this, 1001, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val manager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
            status.text = "برای تنظیم دقیق، اجازه Alarms & reminders را فعال کن."
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            return
        }
        manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        status.text = "آلارم برای ${String.format("%02d:%02d", timePicker.hour, timePicker.minute)} فعال شد."
        Toast.makeText(this, "آلارم تنظیم شد", Toast.LENGTH_LONG).show()
    }
}
