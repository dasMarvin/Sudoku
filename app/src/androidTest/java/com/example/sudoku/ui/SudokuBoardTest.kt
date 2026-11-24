package com.example.sudoku.ui

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.sudoku.MainActivity
import com.example.sudoku.R
import com.example.sudoku.data.sample.SampleSudokus
import com.example.sudoku.domain.model.Cell
import com.example.sudoku.domain.model.Sudoku
import com.example.sudoku.domain.model.SudokuType
import com.example.sudoku.ui.theme.SudokuTheme
import kotlinx.collections.immutable.toPersistentList
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivitySudokuTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun showsSampleSudokuOnLaunch() {
        val context = composeRule.activity
        val sample = SampleSudokus.standard9x9
        for (row in 0 until sample.type.size) {
            for (column in 0 until sample.type.size) {
                val cell = sample[row, column]
                val description = if (cell.isGiven) {
                    context.getString(R.string.sudoku_given_cell, row + 1, column + 1, cell.value)
                } else {
                    context.getString(R.string.sudoku_empty_cell, row + 1, column + 1)
                }
                composeRule.onNodeWithContentDescription(description).assertIsDisplayed()
            }
        }
    }
}

@RunWith(AndroidJUnit4::class)
class SudokuBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsPlayerEntryInsteadOfSolutionInSmallLandscapeArea() {
        val sample = SampleSudokus.standard9x9
        val entry = sample[0, 0].copy(enteredValue = 2)
        val sudoku = sample.copy(cells = sample.cells.set(0, sample.row(0).set(0, entry)))
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeRule.setContent {
            SudokuTheme {
                SudokuBoard(sudoku, Modifier.size(width = 240.dp, height = 120.dp))
            }
        }

        composeRule.onNodeWithContentDescription(
            context.getString(R.string.sudoku_entered_cell, 1, 1, 2),
        ).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.sudoku_empty_cell, 9, 9),
        ).assertIsDisplayed()
    }

    @Test
    fun supportsOtherBoardDimensions() {
        val type = SudokuType(size = 6, boxRows = 2, boxColumns = 3)
        val cells = List(type.size) { row ->
            List(type.size) { column ->
                Cell(
                    value = (row * type.boxColumns + row / type.boxRows + column) % type.size + 1,
                    isGiven = true,
                )
            }.toPersistentList()
        }.toPersistentList()
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeRule.setContent {
            SudokuTheme {
                SudokuBoard(Sudoku(type, cells), Modifier.size(240.dp))
            }
        }

        composeRule.onNodeWithContentDescription(
            context.getString(R.string.sudoku_given_cell, 1, 1, 1),
        ).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.sudoku_given_cell, 6, 6, 5),
        ).assertIsDisplayed()
    }
}
