package com.example.testg.mock

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.testg.MainActivity
import com.example.testg.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Menjaga suntikan lokasi tetap hidup saat aplikasi di background.
 * Tanpa foreground service, sistem membekukan proses dan lokasi palsu ikut mati.
 */
class MockLocationService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var pushJob: Job? = null
    private lateinit var engine: MockLocationEngine

    @Volatile private var latitude = 0.0
    @Volatile private var longitude = 0.0

    override fun onCreate() {
        super.onCreate()
        engine = MockLocationEngine(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopMocking()
                return START_NOT_STICKY
            }

            ACTION_START -> {
                latitude = intent.getDoubleExtra(EXTRA_LATITUDE, 0.0)
                longitude = intent.getDoubleExtra(EXTRA_LONGITUDE, 0.0)
                startMocking()
            }
        }
        return START_STICKY
    }

    private fun startMocking() {
        startForegroundCompat()

        val error = engine.register()
        if (error != null) {
            FakeGpsState.onError(error)
            stopSelf()
            return
        }

        FakeGpsState.onStarted(latitude, longitude)
        pushJob?.cancel()
        pushJob = scope.launch {
            while (isActive) {
                engine.push(latitude, longitude)
                delay(PUSH_INTERVAL_MS)
            }
        }
    }

    private fun stopMocking() {
        pushJob?.cancel()
        pushJob = null
        engine.unregister()
        FakeGpsState.onStopped()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startForegroundCompat() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): android.app.Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, MockLocationService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text, latitude, longitude))
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .setContentIntent(contentIntent)
            .addAction(0, getString(R.string.action_stop), stopIntent)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    override fun onDestroy() {
        pushJob?.cancel()
        engine.unregister()
        if (FakeGpsState.status.value.isRunning) FakeGpsState.onStopped()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "fake_gps"
        private const val NOTIFICATION_ID = 1001
        private const val PUSH_INTERVAL_MS = 1000L

        const val ACTION_START = "com.example.testg.action.START"
        const val ACTION_STOP = "com.example.testg.action.STOP"
        private const val EXTRA_LATITUDE = "lat"
        private const val EXTRA_LONGITUDE = "lon"

        fun start(context: Context, latitude: Double, longitude: Double) {
            val intent = Intent(context, MockLocationService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_LATITUDE, latitude)
                .putExtra(EXTRA_LONGITUDE, longitude)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, MockLocationService::class.java).setAction(ACTION_STOP)
            context.startService(intent)
        }
    }
}
