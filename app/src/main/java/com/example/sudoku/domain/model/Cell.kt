package com.example.sudoku.domain.model

import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentSetOf

data class Cell(
    val value: Int,
    val isGiven: Boolean,
    val enteredValue: Int? = null,
    val notes: PersistentSet<Int> = persistentSetOf(),
) {
    init {
        require(value > 0) { "A cell's solution must be positive." }
        require(enteredValue == null || enteredValue > 0) { "An entered value must be positive." }
        require(notes.all { it > 0 }) { "Notes must be positive." }
        require(!isGiven || enteredValue == null) {
            "A given cell cannot have a player-entered value."
        }
    }

    val isSolved: Boolean
        get() = !isGiven && enteredValue == value

    val displayValue: Int?
        get() = if (isGiven) value else enteredValue

    val isVisible: Boolean
        get() = displayValue != null
}
