package com.example.sudoku.domain.model

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList

data class Sudoku(
    val type: SudokuType,
    val cells: PersistentList<PersistentList<Cell>>,
) {
    init {
        require(cells.size == type.size && cells.all { it.size == type.size }) {
            "The grid must contain exactly size x size cells."
        }
        require(cells.flatten().all { cell ->
            cell.value in 1..type.size &&
                (cell.enteredValue == null || cell.enteredValue in 1..type.size) &&
                cell.notes.all { it in 1..type.size }
        }) {
            "Solution values, player entries and notes must be within 1..size."
        }
        for (index in 0 until type.size) {
            require(row(index).map { it.value }.toSet().size == type.size) {
                "Each row of the solution must contain every value exactly once."
            }
            require(column(index).map { it.value }.toSet().size == type.size) {
                "Each column of the solution must contain every value exactly once."
            }
        }
        for (row in 0 until type.size step type.boxRows) {
            for (column in 0 until type.size step type.boxColumns) {
                require(block(row, column).map { it.value }.toSet().size == type.size) {
                    "Each block of the solution must contain every value exactly once."
                }
            }
        }
    }

    val isSolved: Boolean
        get() = cells.all { row -> row.all { it.isGiven || it.isSolved } }

    operator fun get(row: Int, column: Int): Cell {
        checkIndex(row)
        checkIndex(column)
        return cells[row][column]
    }

    fun row(index: Int): PersistentList<Cell> {
        checkIndex(index)
        return cells[index]
    }

    fun column(index: Int): PersistentList<Cell> {
        checkIndex(index)
        return cells.map { it[index] }.toPersistentList()
    }

    /** Returns the block containing the zero-based row and column. */
    fun block(row: Int, column: Int): PersistentList<Cell> {
        checkIndex(row)
        checkIndex(column)
        val firstRow = row / type.boxRows * type.boxRows
        val firstColumn = column / type.boxColumns * type.boxColumns
        return (firstRow until firstRow + type.boxRows).flatMap { rowIndex ->
            (firstColumn until firstColumn + type.boxColumns).map { columnIndex ->
                cells[rowIndex][columnIndex]
            }
        }.toPersistentList()
    }

    private fun checkIndex(index: Int) {
        if (index !in 0 until type.size) {
            throw IndexOutOfBoundsException("Index $index is outside 0 until ${type.size}.")
        }
    }
}
