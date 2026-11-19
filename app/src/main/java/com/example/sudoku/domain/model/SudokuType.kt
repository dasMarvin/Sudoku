package com.example.sudoku.domain.model

data class SudokuType(
    val size: Int,
    val boxRows: Int,
    val boxColumns: Int,
) {
    init {
        require(size > 0) { "Sudoku size must be positive." }
        require(boxRows > 0 && boxColumns > 0) { "Block dimensions must be positive." }
        require(boxRows <= size && size % boxRows == 0 && size / boxRows == boxColumns) {
            "Block dimensions must multiply to the Sudoku size."
        }
    }

    companion object {
        val STANDARD_9X9 = SudokuType(size = 9, boxRows = 3, boxColumns = 3)
    }
}
