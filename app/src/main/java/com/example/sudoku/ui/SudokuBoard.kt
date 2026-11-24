package com.example.sudoku.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.sudoku.R
import com.example.sudoku.data.sample.SampleSudokus
import com.example.sudoku.domain.model.Sudoku
import com.example.sudoku.ui.theme.SudokuTheme

@Composable
fun SudokuBoard(sudoku: Sudoku, modifier: Modifier = Modifier) {
    val gridColor = MaterialTheme.colorScheme.onSurface
    val cellTextStyle = MaterialTheme.typography.titleLarge

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val boardSize = minOf(maxWidth, maxHeight)
        val fontSize = with(LocalDensity.current) {
            val maxFontSize = (boardSize / sudoku.type.size * 0.6f).toPx()
            minOf(cellTextStyle.fontSize.toPx(), maxFontSize).toSp()
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .size(boardSize)
                    .border(2.dp, gridColor)
                    .drawBehind {
                        for (index in 1 until sudoku.type.size) {
                            val x = size.width * index / sudoku.type.size
                            val y = size.height * index / sudoku.type.size
                            val isBlockColumn = index % sudoku.type.boxColumns == 0
                            val isBlockRow = index % sudoku.type.boxRows == 0
                            drawLine(
                                color = if (isBlockColumn) gridColor else gridColor.copy(alpha = 0.4f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = (if (isBlockColumn) 2.dp else 0.5.dp).toPx(),
                            )
                            drawLine(
                                color = if (isBlockRow) gridColor else gridColor.copy(alpha = 0.4f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = (if (isBlockRow) 2.dp else 0.5.dp).toPx(),
                            )
                        }
                    },
            ) {
                for (row in 0 until sudoku.type.size) {
                    Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        for (column in 0 until sudoku.type.size) {
                            val cell = sudoku[row, column]
                            val displayValue = cell.displayValue
                            val description = when {
                                displayValue == null ->
                                    stringResource(R.string.sudoku_empty_cell, row + 1, column + 1)
                                cell.isGiven ->
                                    stringResource(R.string.sudoku_given_cell, row + 1, column + 1, displayValue)
                                else ->
                                    stringResource(R.string.sudoku_entered_cell, row + 1, column + 1, displayValue)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clearAndSetSemantics { contentDescription = description },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (displayValue != null) {
                                    Text(
                                        text = displayValue.toString(),
                                        style = cellTextStyle,
                                        fontSize = fontSize,
                                        fontWeight = if (cell.isGiven) FontWeight.Bold else FontWeight.Normal,
                                        color = gridColor,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SudokuBoardPreview() {
    SudokuTheme {
        Surface {
            SudokuBoard(
                sudoku = SampleSudokus.standard9x9,
                modifier = Modifier.size(360.dp),
            )
        }
    }
}
