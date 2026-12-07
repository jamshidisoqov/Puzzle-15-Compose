package uz.gita.puzzle15_compose.game

import kotlin.random.Random

enum class Dir { Up, Down, Left, Right }

/**
 * Sliding puzzle, row-major, 0 = gap. Immutable: every move returns a new board.
 * Tapping a tile in the gap's row or column slides the whole line, like a real puzzle.
 */
data class Board(val size: Int, val tiles: List<Int>, val moves: Int = 0) {
    val gap get() = tiles.indexOf(0)
    val solved get() = tiles == goal(size)
    /** Tiles already in their final cell: drives the progress bar. */
    val correct get() = tiles.withIndex().count { (i, v) -> v != 0 && v == i + 1 }

    fun tap(index: Int): Board? {
        val g = gap
        val (r, c) = index / size to index % size
        val (gr, gc) = g / size to g % size
        if (index == g || (r != gr && c != gc)) return null
        val t = tiles.toMutableList()
        if (r == gr) {
            val step = if (c < gc) -1 else 1
            var cur = gc
            while (cur != c) { t[r * size + cur] = t[r * size + cur + step]; cur += step }
        } else {
            val step = if (r < gr) -1 else 1
            var cur = gr
            while (cur != r) { t[cur * size + c] = t[(cur + step) * size + c]; cur += step }
        }
        t[index] = 0
        return copy(tiles = t, moves = moves + 1)
    }

    /** A swipe moves the neighbour on the opposite side of the gap into it. */
    fun swipe(dir: Dir): Board? {
        val (gr, gc) = gap / size to gap % size
        val (r, c) = when (dir) {
            Dir.Left -> gr to gc + 1
            Dir.Right -> gr to gc - 1
            Dir.Up -> gr + 1 to gc
            Dir.Down -> gr - 1 to gc
        }
        if (r !in 0 until size || c !in 0 until size) return null
        return tap(r * size + c)
    }

    companion object {
        fun goal(size: Int) = (1 until size * size) + 0

        fun solvable(size: Int, tiles: List<Int>): Boolean {
            val seq = tiles.filter { it != 0 }
            var inv = 0
            for (i in seq.indices) for (j in i + 1 until seq.size) if (seq[i] > seq[j]) inv++
            if (size % 2 == 1) return inv % 2 == 0
            val gapRowFromBottom = size - tiles.indexOf(0) / size
            return (inv + gapRowFromBottom) % 2 == 1
        }

        /** Uniform random solvable shuffle that is never already solved. */
        fun shuffled(size: Int, rnd: Random = Random): Board {
            while (true) {
                val t = goal(size).shuffled(rnd)
                if (t != goal(size) && solvable(size, t)) return Board(size, t)
            }
        }

        /** Today's shared puzzle: same for everyone on the same day. */
        fun daily(epochDay: Long) = shuffled(4, Random(epochDay * 7919 + 15))
    }
}
