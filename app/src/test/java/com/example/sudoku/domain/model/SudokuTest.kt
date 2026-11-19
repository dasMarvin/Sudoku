package com.example.sudoku.domain.model

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuTest {
    private fun solution(type: SudokuType, isGiven: Boolean = false): PersistentList<PersistentList<Cell>> =
        List(type.size) { row ->
            List(type.size) { column ->
                Cell(
                    value = (row * type.boxColumns + row / type.boxRows + column) % type.size + 1,
                    isGiven = isGiven,
                )
            }.toPersistentList()
        }.toPersistentList()

    @Test
    fun standardSudokuProvidesZeroBasedAccess() {
        val type = SudokuType.STANDARD_9X9
        val sudoku = Sudoku(type, solution(type))

        assertEquals(1, sudoku[0, 0].value)
        assertEquals((1..9).toList(), sudoku.row(0).map { it.value })
        assertEquals(listOf(1, 4, 7, 2, 5, 8, 3, 6, 9), sudoku.column(0).map { it.value })
        assertEquals(
            listOf(5, 6, 7, 8, 9, 1, 2, 3, 4),
            sudoku.block(4, 4).map { it.value },
        )
        assertThrows(IndexOutOfBoundsException::class.java) { sudoku[-1, 0] }
        assertThrows(IndexOutOfBoundsException::class.java) { sudoku[0, 9] }
        assertThrows(IndexOutOfBoundsException::class.java) { sudoku.row(9) }
        assertThrows(IndexOutOfBoundsException::class.java) { sudoku.column(-1) }
        assertThrows(IndexOutOfBoundsException::class.java) { sudoku.block(9, 0) }
    }

    @Test
    fun supportsRectangularBlocksAndLargerBoards() {
        val six = SudokuType(size = 6, boxRows = 2, boxColumns = 3)
        val sixteen = SudokuType(size = 16, boxRows = 4, boxColumns = 4)
        val sixSudoku = Sudoku(six, solution(six))
        val sixteenSudoku = Sudoku(sixteen, solution(sixteen))

        assertEquals(listOf(1, 2, 3, 4, 5, 6), sixSudoku.block(1, 2).map { it.value })
        assertEquals(16, sixteenSudoku.row(0).last().value)
        assertEquals(16, sixteenSudoku.block(15, 15).size)
    }

    @Test
    fun rejectsInvalidTypes() {
        assertThrows(IllegalArgumentException::class.java) { SudokuType(0, 1, 1) }
        assertThrows(IllegalArgumentException::class.java) { SudokuType(9, 0, 3) }
        assertThrows(IllegalArgumentException::class.java) { SudokuType(9, 3, 2) }
        assertThrows(IllegalArgumentException::class.java) { SudokuType(6, 4, 2) }
    }

    @Test
    fun rejectsInvalidCells() {
        assertThrows(IllegalArgumentException::class.java) { Cell(value = 0, isGiven = false) }
        assertThrows(IllegalArgumentException::class.java) {
            Cell(value = 1, isGiven = true, enteredValue = 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Cell(value = 1, isGiven = true, enteredValue = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Cell(value = 1, isGiven = false, enteredValue = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Cell(value = 1, isGiven = false, notes = persistentSetOf(0))
        }
    }

    @Test
    fun rejectsIncorrectGridDimensionsAndOutOfRangeValues() {
        val type = SudokuType.STANDARD_9X9
        val grid = solution(type)
        assertThrows(IllegalArgumentException::class.java) {
            Sudoku(type, grid.removeAt(0))
        }
        assertThrows(IllegalArgumentException::class.java) {
            Sudoku(type, grid.set(0, grid[0].removeAt(0)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            Sudoku(type, grid.set(0, grid[0].set(0, Cell(value = 10, isGiven = false))))
        }
        assertThrows(IllegalArgumentException::class.java) {
            Sudoku(type, grid.set(0, grid[0].set(0, grid[0][0].copy(notes = persistentSetOf(10)))))
        }
    }

    @Test
    fun playerEntriesMustBeWithinTheBoardSize() {
        val types = listOf(
            SudokuType(size = 6, boxRows = 2, boxColumns = 3),
            SudokuType.STANDARD_9X9,
            SudokuType(size = 16, boxRows = 4, boxColumns = 4),
        )
        for (type in types) {
            val grid = solution(type)
            val entryAtUpperBound = grid[0][0].copy(enteredValue = type.size)
            val sudoku = Sudoku(type, grid.set(0, grid[0].set(0, entryAtUpperBound)))
            assertEquals(type.size, sudoku[0, 0].enteredValue)

            val entryAboveUpperBound = grid[0][0].copy(enteredValue = type.size + 1)
            assertThrows(IllegalArgumentException::class.java) {
                Sudoku(type, grid.set(0, grid[0].set(0, entryAboveUpperBound)))
            }
        }
    }

    @Test
    fun rejectsSolutionsWithDuplicateValues() {
        val type = SudokuType.STANDARD_9X9
        val grid = solution(type)

        val duplicateInRow = grid.set(0, grid[0].set(0, grid[0][1]))
        assertThrows(IllegalArgumentException::class.java) { Sudoku(type, duplicateInRow) }

        val duplicateInColumn = grid.set(0, grid[0].set(0, grid[0][1]).set(1, grid[0][0]))
        assertThrows(IllegalArgumentException::class.java) { Sudoku(type, duplicateInColumn) }

        val latinSquare = List(type.size) { row ->
            List(type.size) { column ->
                Cell(value = (row + column) % type.size + 1, isGiven = false)
            }.toPersistentList()
        }.toPersistentList()
        assertThrows(IllegalArgumentException::class.java) { Sudoku(type, latinSquare) }
    }

    @Test
    fun playerEntriesCanBeWrongCorrectedAndCleared() {
        val given = Cell(value = 1, isGiven = true)
        val hidden = Cell(value = 2, isGiven = false)
        val wrong = hidden.copy(enteredValue = 1)
        val found = wrong.copy(enteredValue = 2)
        val cleared = found.copy(enteredValue = null)

        assertTrue(given.isVisible)
        assertEquals(1, given.displayValue)
        assertFalse(given.isSolved)
        assertFalse(hidden.isVisible)
        assertNull(hidden.displayValue)
        assertTrue(wrong.isVisible)
        assertEquals(1, wrong.displayValue)
        assertEquals(2, wrong.value)
        assertFalse(wrong.isSolved)
        assertTrue(found.isVisible)
        assertEquals(2, found.displayValue)
        assertTrue(found.isSolved)
        assertFalse(cleared.isVisible)
        assertNull(cleared.displayValue)
        assertFalse(cleared.isSolved)
    }

    @Test
    fun completionRequiresCorrectEntriesNotJustVisibleCells() {
        val type = SudokuType.STANDARD_9X9
        val completed = Sudoku(type, solution(type, isGiven = true))
        val openCell = completed[0, 0].copy(isGiven = false)
        val wrong = completed.copy(
            cells = completed.cells.set(0, completed.row(0).set(0, openCell.copy(enteredValue = 2))),
        )
        val corrected = wrong.copy(
            cells = wrong.cells.set(0, wrong.row(0).set(0, wrong[0, 0].copy(enteredValue = 1))),
        )
        val cleared = corrected.copy(
            cells = corrected.cells.set(0, corrected.row(0).set(0, corrected[0, 0].copy(enteredValue = null))),
        )

        assertTrue(completed.isSolved)
        assertTrue(wrong.cells.all { row -> row.all { it.isVisible } })
        assertFalse(wrong.isSolved)
        assertTrue(corrected.isSolved)
        assertFalse(cleared.isSolved)
    }

    @Test
    fun updatesDoNotChangeTheOriginalSudoku() {
        val type = SudokuType.STANDARD_9X9
        val original = Sudoku(type, solution(type))
        val updatedCell = original[0, 0].copy(
            enteredValue = original[0, 0].value,
            notes = original[0, 0].notes.add(2),
        )
        val updated = original.copy(cells = original.cells.set(0, original.row(0).set(0, updatedCell)))

        assertFalse(original[0, 0].isSolved)
        assertTrue(original[0, 0].notes.isEmpty())
        assertTrue(updated[0, 0].isSolved)
        assertEquals(persistentSetOf(2), updated[0, 0].notes)
    }
}
