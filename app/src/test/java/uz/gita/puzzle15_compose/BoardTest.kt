package uz.gita.puzzle15_compose

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.gita.puzzle15_compose.game.Board
import uz.gita.puzzle15_compose.game.Dir
import kotlin.random.Random

class BoardTest {
    @Test fun shuffleIsSolvableAndNotSolved() {
        for (n in 3..6) repeat(30) { seed ->
            val b = Board.shuffled(n, Random(seed))
            assertTrue(Board.solvable(n, b.tiles)); assertFalse(b.solved)
        }
    }

    @Test fun knownUnsolvableIsRejected() {
        // Classic 14-15 swap cannot be solved.
        val t = (1..13) + listOf(15, 14, 0)
        assertFalse(Board.solvable(4, t))
        assertTrue(Board.solvable(4, Board.goal(4)))
    }

    @Test fun tapSlidesWholeRow() {
        val b = Board(3, listOf(1, 2, 3, 4, 5, 6, 0, 7, 8))
        val after = b.tap(8)!!
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8, 0), after.tiles)
        assertEquals(1, after.moves); assertTrue(after.solved)
        assertNull(b.tap(1)) // not in line with gap
    }

    @Test fun swipeMovesNeighbourIntoGap() {
        val b = Board(3, listOf(1, 2, 3, 4, 5, 6, 7, 0, 8))
        assertTrue(b.swipe(Dir.Left)!!.solved)
        assertNull(Board(3, Board.goal(3)).swipe(Dir.Left))
    }

    @Test fun dailyIsStablePerDay() {
        assertEquals(Board.daily(20000).tiles, Board.daily(20000).tiles)
        assertFalse(Board.daily(20000).tiles == Board.daily(20001).tiles)
    }
}
