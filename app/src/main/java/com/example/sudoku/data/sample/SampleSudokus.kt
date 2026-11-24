package com.example.sudoku.data.sample

import com.example.sudoku.domain.model.Cell
import com.example.sudoku.domain.model.Sudoku
import com.example.sudoku.domain.model.SudokuType
import kotlinx.collections.immutable.toPersistentList

object SampleSudokus {
    private val solution = listOf(
        "123456789",
        "456789123",
        "789123456",
        "234567891",
        "567891234",
        "891234567",
        "345678912",
        "678912345",
        "912345678",
    )

    private val given = listOf(
        "..3.56.8.",
        "45..8....",
        "7.9...45.",
        "2.456..9.",
        "....9....",
        "..123...7",
        "34....9..",
        ".789123..",
        "...3.5...",
    )

    val standard9x9: Sudoku = run {
        require(given.size == solution.size && given.zip(solution).all { (g, s) -> g.length == s.length }) {
            "The sample puzzle and solution must have matching dimensions."
        }
        val cells = solution.mapIndexed { rowIndex, row ->
            row.mapIndexed { columnIndex, solutionDigit ->
                val givenDigit = given[rowIndex][columnIndex]
                require(givenDigit == '.' || givenDigit == solutionDigit) {
                    "The sample puzzle must match its solution."
                }
                Cell(value = solutionDigit.digitToInt(), isGiven = givenDigit != '.')
            }.toPersistentList()
        }.toPersistentList()

        Sudoku(type = SudokuType.STANDARD_9X9, cells = cells)
    }
}
