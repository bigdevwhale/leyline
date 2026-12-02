package app.leyline.trip

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import app.leyline.MainActivity
import app.leyline.R
import app.leyline.container
import app.leyline.domain.Metro
import app.leyline.domain.Ride
import app.leyline.domain.fmt1
import app.leyline.domain.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * A ride with the screen off: GPS on in a foreground service, a quiet notification with the way so far, an
 * optional voice for new quarters. It ends itself after twenty still minutes (a warning comes five minutes before,
 * with a «Pause» on it), or never while paused. With the phone's location switched off it says so at once (#13).
 *
 * By metro the GPS stays off: there are no satellites under the ground, only a flat battery. One position is
 * taken at the entrance and one at «Arrived»; when either can't be found, the station is picked by hand.
 */
class TripService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var holding = false
    /** The GPS is kept on (not by metro). */
    private var listening = false
    /** Looking for the metro's exit. */
    private var seeking = false
    private var lost = false
    private var ticker: Job? = null
    /** The «ends by itself soon» warning was shown for this stretch of standing. */
    private var warned = false
    /** The location switch was seen off (so it's said once, and again only after it was on). */
    private var dark = false
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val c = container
        if (intent?.action == ACTION_PAUSE || intent?.action == ACTION_RESUME) {
            val pause = intent.action == ACTION_PAUSE
            scope.launch { if (pause) c.game.pause() else c.game.resume(); warned = false; hushAlert(); if (holding) refresh() else stopSelf() }
            return if (holding) START_STICKY else START_NOT_STICKY
        }
        if (intent?.action == ACTION_STOP) {
            val t = c.game.now.trip
            if (t == null || Ride.of(t.ride) != Ride.METRO || !holding) {
                scope.launch { c.game.endTrip(); stopSelf() }
                return START_NOT_STICKY
            }
            if (!seeking) exit()
            return START_STICKY
        }
        if (!c.feed.permitted() || c.game.now.trip == null) { stopSelf(); return START_NOT_STICKY }
        try {
            ServiceCompat.startForeground(this, ID, note(this), if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION else 0)
        } catch (_: Exception) { stopSelf(); return START_NOT_STICKY }
        if (!holding) {
            holding = true
            if (Ride.of(c.game.now.trip?.ride ?: "") == Ride.METRO) entrance() else { listening = true; c.feed.acquire() }
            watch()
            ticker = scope.launch {
                while (true) {
                    delay(15_000)
                    if (c.game.now.trip == null) { stopSelf(); break }
                    if (c.game.idle()) { hushAlert(); c.game.endTrip(); stopSelf(); break }
                    watch()
                    if (!seeking) refresh()
                }
            }
            scope.launch {
                c.game.news.collect { n ->
                    if (n.speak && c.game.now.voice) say(n.text)
                }
            }
        }
        return START_STICKY
    }

    private fun refresh() = getSystemService(NotificationManager::class.java).notify(ID, note(this, lost))

    /**
     * What has to be said out loud, not just in the quiet notification: the location switch is off (the ride gets
     * nothing until it's on, #13), or the ride is about to end by itself – a long change may need a pause (#11).
     */
    private fun watch() {
        val c = container
        val t = c.game.now.trip ?: return
        val metro = Ride.of(t.ride) == Ride.METRO
        val off = !metro && !c.feed.enabled()
        if (off && !dark) {
            dark = true
            alert(tr("Геолокация выключена", "Location is off"),
                tr("Поездка идёт, но без геолокации дорога ничего не принесёт. Включите её – нажмите здесь.", "The ride is on, but without location the road brings nothing. Switch it on – tap here."),
                PendingIntent.getActivity(this, 3, Feed.settings(this), PendingIntent.FLAG_IMMUTABLE), pause = false)
        } else if (!off && dark) { dark = false; hushAlert(); c.feed.restart() }
        if (metro || t.paused || off) { warned = false; return }
        val left = c.game.idleLeft()
        if (left in 0..app.leyline.data.Idle.WARN && !warned) {
            warned = true
            alert(tr("Поездка скоро закончится сама", "The ride will end by itself soon"),
                tr("Вы стоите уже давно. Пересадка или ждёте транспорт? Нажмите «Пауза» – поездка подождёт.", "You've been standing a long while. A change, or waiting for a bus? Tap «Pause» and the ride will wait."),
                null, pause = true)
        } else if (left > app.leyline.data.Idle.WARN && warned) { warned = false; hushAlert() }
    }

    private fun alert(title: String, text: String, tap: PendingIntent?, pause: Boolean) {
        val open = tap ?: PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)
        val b = NotificationCompat.Builder(this, ALERTS).setSmallIcon(R.drawable.ic_stat)
            .setContentTitle(title).setContentText(text).setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_HIGH).setCategory(NotificationCompat.CATEGORY_REMINDER)
        if (pause) b.addAction(0, tr("Пауза", "Pause"), action(this, ACTION_PAUSE, 4))
        runCatching { getSystemService(NotificationManager::class.java).notify(ALERT_ID, b.build()) }
    }

    private fun hushAlert() { runCatching { getSystemService(NotificationManager::class.java).cancel(ALERT_ID) } }

    /** By metro: the stations are loaded while the network is still there, and the entrance is found once. */
    private fun entrance() {
        val c = container
        scope.launch { c.game.stations() }
        scope.launch {
            if (c.game.now.trip?.lastAt != 0L) return@launch
            val t = System.currentTimeMillis()
            val f = c.game.live.value.fix?.takeIf { t - it.time < 90_000 && it.accuracy <= Metro.GOOD }
                ?: c.feed.once(30_000)?.takeIf { it.accuracy <= Metro.GOOD }
            if (f != null) c.game.metroFrom(f.lat, f.lon, auto = true)
            refresh()
        }
    }

    /** «Arrived» by metro from the notification: one position at the exit. Not found, the app asks for the station. */
    private fun exit() {
        val c = container
        seeking = true; lost = false
        getSystemService(NotificationManager::class.java).notify(ID, seekNote(this))
        scope.launch {
            // with no entrance the exit alone makes no ride: the app asks for both
            val f = if (c.game.now.trip?.lastAt == 0L) null else c.feed.once(30_000)?.takeIf { it.accuracy <= Metro.GOOD }
            seeking = false
            if (f != null && c.game.now.trip != null) { c.game.metroEnd(f.lat, f.lon); stopSelf() }
            else { lost = true; refresh() }
        }
    }

    private fun say(text: String) {
        val t = tts
        if (t == null) {
            tts = TextToSpeech(this) { ok ->
                ttsReady = ok == TextToSpeech.SUCCESS
                if (ttsReady) { tts?.language = if (app.leyline.domain.Lang.ru) Locale.forLanguageTag("ru") else Locale.UK; tts?.speak(text, TextToSpeech.QUEUE_ADD, null, "c") }
            }
        } else if (ttsReady) t.speak(text, TextToSpeech.QUEUE_ADD, null, "c")
    }

    override fun onDestroy() {
        hushAlert()
        if (listening) container.feed.release()
        holding = false; listening = false
        tts?.shutdown()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val ACTION_STOP = "app.leyline.STOP_TRIP"
        private const val ACTION_PAUSE = "app.leyline.PAUSE_TRIP"
        private const val ACTION_RESUME = "app.leyline.RESUME_TRIP"
        const val ID = 7
        private const val ALERT_ID = 9
        const val CHANNEL = "trip"
        /** What can't wait: the location is off, the ride is about to end by itself. */
        const val ALERTS = "trip_alerts"

        fun channels(c: Context) {
            if (Build.VERSION.SDK_INT >= 26) c.getSystemService(NotificationManager::class.java).run {
                createNotificationChannel(NotificationChannel(CHANNEL, tr("Поездка", "Trip"), NotificationManager.IMPORTANCE_LOW).apply { setShowBadge(false) })
                createNotificationChannel(NotificationChannel(ALERTS, tr("Важное в пути", "On the way: important"), NotificationManager.IMPORTANCE_HIGH).apply { setShowBadge(false) })
            }
        }

        private fun action(c: Context, a: String, code: Int): PendingIntent =
            PendingIntent.getService(c, code, Intent(c, TripService::class.java).setAction(a), PendingIntent.FLAG_IMMUTABLE)

        /** A pause from the app (#11): the running service hears it too, to redraw its notification. */
        fun pause(c: Context, on: Boolean) {
            runCatching { c.startService(Intent(c, TripService::class.java).setAction(if (on) ACTION_PAUSE else ACTION_RESUME)) }
                .onFailure { val k = c.container; k.scope.launch { if (on) k.game.pause() else k.game.resume() } }
        }

        /** [lost]: by metro, the exit wasn't found and the station has to be picked in the app. */
        fun note(c: Context, lost: Boolean = false): Notification {
            val g = c.container.game
            val t = g.now.trip
            val q = g.now.quarters[g.now.here]
            val metro = t != null && Ride.of(t.ride) == Ride.METRO
            val text = when {
                t == null -> ""
                !metro && !c.container.feed.enabled() -> tr("Геолокация выключена – включите её, иначе поездка не засчитается", "Location is off – switch it on, or the ride won't count")
                t.paused -> tr("Пауза · ${fmt1(t.km)} км. Поездка ждёт и продолжится, когда поедете", "Paused · ${fmt1(t.km)} km. The ride waits and goes on once you move")
                lost -> tr("Не нашёл, где вы вышли. Откройте и выберите станцию", "Couldn't find where you came out. Open and pick the station")
                metro && t.lastAt == 0L -> tr("Не нашёл вход. Откройте и выберите станцию", "Couldn't find the entrance. Open and pick the station")
                metro -> tr("GPS спит до выхода. На выходе – «Приехали»", "The GPS sleeps till the exit. Out there – «Arrived»")
                else -> tr("${fmt1(t.km)} км · ${Ride.of(t.ride).beast.ru} собирает силу дороги", "${fmt1(t.km)} km · your ${Ride.of(t.ride).beast.en.lowercase()} gathers the road's power")
            }
            val title = if (t?.paused == true) tr("Пауза", "Paused") else if (metro) g.metroStart()?.let { tr("Метро · от «${it.ru}»", "Metro · from ${it.en}") } ?: tr("Метро", "Metro")
                else q?.let { tr("В пути · ${it.ru}", "On the way · ${it.en}") } ?: tr("В пути", "On the way")
            val b = base(c).setContentTitle(title).setContentText(text)
            if (t != null && !metro) b.addAction(0, if (t.paused) tr("Продолжить", "Go on") else tr("Пауза", "Pause"), action(c, if (t.paused) ACTION_RESUME else ACTION_PAUSE, 2))
            return b.build()
        }

        private fun seekNote(c: Context): Notification =
            base(c).setContentTitle(tr("Метро", "Metro")).setContentText(tr("Ищу, где вы вышли…", "Finding where you came out…")).build()

        private fun base(c: Context): NotificationCompat.Builder {
            val open = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)
            val stop = PendingIntent.getService(c, 1, Intent(c, TripService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE)
            return NotificationCompat.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat)
                .setOngoing(true).setOnlyAlertOnce(true).setSilent(true)
                .setContentIntent(open)
                .addAction(0, tr("Приехали", "Arrived"), stop)
        }

        fun start(c: Context, ride: Ride) {
            val k = c.container
            if (!k.feed.permitted()) return
            k.scope.launch {
                k.game.startTrip(ride)
                ContextCompat.startForegroundService(c, Intent(c, TripService::class.java))
            }
        }

        /** Resumes a trip left on by a killed process. */
        fun resume(c: Context) {
            if (c.container.game.now.trip != null && c.container.feed.permitted()) ContextCompat.startForegroundService(c, Intent(c, TripService::class.java))
        }

        /** The metro's exit, picked in the app: the ride ends there. */
        fun arrive(c: Context, lat: Double, lon: Double) {
            val k = c.container
            k.scope.launch { k.game.metroEnd(lat, lon); c.stopService(Intent(c, TripService::class.java)) }
        }

        fun stop(c: Context) {
            val k = c.container
            // by metro the exit is looked for first, by the running service (it may still use location)
            if (k.game.now.trip?.let { Ride.of(it.ride) == Ride.METRO } == true &&
                runCatching { c.startService(Intent(c, TripService::class.java).setAction(ACTION_STOP)) }.isSuccess) return
            k.scope.launch { k.game.endTrip() }
            c.stopService(Intent(c, TripService::class.java))
        }
    }
}
