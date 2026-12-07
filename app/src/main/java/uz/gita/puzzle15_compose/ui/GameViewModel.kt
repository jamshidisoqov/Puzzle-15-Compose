package uz.gita.puzzle15_compose.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.gita.puzzle15_compose.Saved
import uz.gita.puzzle15_compose.Sfx
import uz.gita.puzzle15_compose.app
import uz.gita.puzzle15_compose.game.Board
import uz.gita.puzzle15_compose.game.Dir
import java.time.LocalDate

data class GameUi(
    val board: Board,
    val elapsedMs: Long = 0,
    val started: Boolean = false,
    val won: Boolean = false,
    val saved: Saved? = null,
)

class GameViewModel(app: Application, val size: Int, val daily: Boolean, val art: Art) : AndroidViewModel(app) {
    private val sounds = app.app.sounds
    private val _ui = MutableStateFlow(GameUi(fresh()))
    val ui: StateFlow<GameUi> = _ui
    private var clock: Job? = null
    private var startedAt = 0L

    private fun fresh() = if (daily) Board.daily(LocalDate.now().toEpochDay()) else Board.shuffled(size)

    fun tap(index: Int) = apply(_ui.value.board.tap(index))
    fun swipe(dir: Dir) = apply(_ui.value.board.swipe(dir))

    private fun apply(next: Board?) {
        val s = _ui.value
        if (next == null || s.won) return
        if (!s.started) startClock()
        sounds.play(Sfx.Slide, 0.45f)
        _ui.update { it.copy(board = next, started = true) }
        if (next.solved) win()
    }

    private fun startClock() {
        startedAt = SystemClock.elapsedRealtime()
        clock = viewModelScope.launch {
            while (true) { _ui.update { it.copy(elapsedMs = SystemClock.elapsedRealtime() - startedAt) }; delay(200) }
        }
    }

    private fun win() {
        clock?.cancel()
        val time = SystemClock.elapsedRealtime() - startedAt
        viewModelScope.launch {
            val saved = getApplication<Application>().app.saveSolve(size, time, _ui.value.board.moves, daily)
            delay(300)
            sounds.play(Sfx.Win, 0.9f)
            _ui.update { it.copy(won = true, elapsedMs = time, saved = saved) }
        }
    }

    fun restart() {
        clock?.cancel()
        _ui.value = GameUi(fresh())
    }
}
