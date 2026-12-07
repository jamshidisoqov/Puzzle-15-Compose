package uz.gita.puzzle15_compose

import android.app.Application
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

private val Context.store by preferencesDataStore("stats")

val SIZES = 3..6

data class Best(val timeMs: Long = 0, val moves: Int = 0) { val exists get() = timeMs > 0 }

data class Stats(
    val best: Map<Int, Best> = emptyMap(),
    val solved: Int = 0,
    val dailyDoneDay: Long = -1,
    val dailyStreak: Int = 0,
    val size: Int = 4,
    val art: String = "Classic",
    val sound: Boolean = true,
    val haptics: Boolean = true,
) {
    val today get() = LocalDate.now().toEpochDay()
    val dailyDone get() = dailyDoneDay == today
    /** A streak survives until the end of the day after the last solve. */
    val liveStreak get() = if (dailyDoneDay >= today - 1) dailyStreak else 0
}

data class Saved(val newBest: Boolean, val streak: Int)

class App : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    lateinit var stats: StateFlow<Stats>
        private set
    lateinit var sounds: Sounds
        private set

    override fun onCreate() {
        super.onCreate()
        stats = store.data.map { p ->
            Stats(
                best = SIZES.associateWith { Best(p[timeKey(it)] ?: 0, p[movesKey(it)] ?: 0) },
                solved = p[SOLVED] ?: 0,
                dailyDoneDay = p[DAILY_DAY] ?: -1,
                dailyStreak = p[STREAK] ?: 0,
                size = p[SIZE] ?: 4,
                art = p[ART] ?: "Classic",
                sound = p[SOUND] ?: true,
                haptics = p[HAPTICS] ?: true,
            )
        }.stateIn(scope, SharingStarted.Eagerly, Stats())
        sounds = Sounds(this) { stats.value.sound }
    }

    suspend fun saveSolve(size: Int, timeMs: Long, moves: Int, daily: Boolean): Saved {
        var newBest = false
        var streak = 0
        store.edit { p ->
            p[SOLVED] = (p[SOLVED] ?: 0) + 1
            val old = p[timeKey(size)] ?: 0
            if (old == 0L || timeMs < old) { p[timeKey(size)] = timeMs; newBest = true }
            val oldMoves = p[movesKey(size)] ?: 0
            if (oldMoves == 0 || moves < oldMoves) p[movesKey(size)] = moves
            if (daily) {
                val today = LocalDate.now().toEpochDay()
                val last = p[DAILY_DAY] ?: -1
                if (last != today) {
                    p[STREAK] = if (last == today - 1) (p[STREAK] ?: 0) + 1 else 1
                    p[DAILY_DAY] = today
                }
                streak = p[STREAK] ?: 1
            }
        }
        return Saved(newBest, streak)
    }

    suspend fun <T> set(key: Preferences.Key<T>, value: T) = store.edit { it[key] = value }

    private fun timeKey(s: Int) = longPreferencesKey("best_time_$s")
    private fun movesKey(s: Int) = intPreferencesKey("best_moves_$s")

    companion object {
        private val SOLVED = intPreferencesKey("solved")
        private val DAILY_DAY = longPreferencesKey("daily_day")
        private val STREAK = intPreferencesKey("streak")
        val SIZE = intPreferencesKey("size")
        val ART = stringPreferencesKey("art")
        val SOUND = booleanPreferencesKey("sound")
        val HAPTICS = booleanPreferencesKey("haptics")
    }
}

val Context.app get() = applicationContext as App

enum class Sfx { Slide, Win }

class Sounds(context: Context, private val enabled: () -> Boolean) {
    private val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private val ids = mapOf(Sfx.Slide to pool.load(context, R.raw.slide, 1), Sfx.Win to pool.load(context, R.raw.win, 1))

    fun play(s: Sfx, volume: Float = 0.7f) {
        if (enabled()) ids[s]?.let { pool.play(it, volume, volume, 1, 0, 1f) }
    }
}
