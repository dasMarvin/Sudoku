package com.example.sudoku.data.sample

import com.example.sudoku.domain.model.SudokuType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleSudokusTest {
    @Test
    fun standardSudokuStartsWithGivenAndEmptyCells() {
        val sudoku = SampleSudokus.standard9x9

        assertEquals(SudokuType.STANDARD_9X9, sudoku.type)
        assertFalse(sudoku.isSolved)
        assertEquals(32, sudoku.cells.flatten().count { it.isGiven })
        assertEquals(49, sudoku.cells.flatten().count { !it.isGiven })
        assertTrue(sudoku.cells.flatten().all { it.enteredValue == null && it.notes.isEmpty() })
        assertTrue(sudoku.cells.flatten().all { !it.isSolved })
        assertTrue(sudoku.cells.flatten().filter { it.isGiven }.all { it.displayValue == it.value })
        assertTrue(sudoku.cells.flatten().filter { !it.isGiven }.all { it.displayValue == null })

        assertEquals(1, sudoku[0, 0].value)
        assertNull(sudoku[0, 0].displayValue)
        assertEquals(3, sudoku[0, 2].displayValue)
    }

    @Test
    fun standardSudokuHasExactlyOneSolution() {
        val sudoku = SampleSudokus.standard9x9
        val board = Array(sudoku.type.size) { row ->
            IntArray(sudoku.type.size) { column -> sudoku[row, column].displayValue ?: 0 }
        }

        assertEquals(1, countSolutions(board))
    }

    private fun countSolutions(board: Array<IntArray>): Int {
        var bestRow = -1
        var bestColumn = -1
        var bestCandidates = emptyList<Int>()
        for (row in board.indices) {
            for (column in board.indices) {
                if (board[row][column] != 0) continue
                val candidates = (1..9).filter { value ->
                    board[row].none { it == value } &&
                        board.none { it[column] == value } &&
                        (row / 3 * 3 until row / 3 * 3 + 3).all { blockRow ->
                            (column / 3 * 3 until column / 3 * 3 + 3).all { blockColumn ->
                                board[blockRow][blockColumn] != value
                            }
                        }
                }
                if (candidates.isEmpty()) return 0
                if (bestRow == -1 || candidates.size < bestCandidates.size) {
                    bestRow = row
                    bestColumn = column
                    bestCandidates = candidates
                }
            }
        }
        if (bestRow == -1) return 1

        var count = 0
        for (value in bestCandidates) {
            board[bestRow][bestColumn] = value
            count += countSolutions(board)
            board[bestRow][bestColumn] = 0
            if (count >= 2) return count
        }
        return count
    }
}
