package org.example;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.List;

public class View {
    private final Rectangle[][] cells;

    View(Rectangle[][] cells) {this.cells = cells;}

    void render(int[][] board) {
        // update cell colors based on board values.

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j] == 0) {
                    cells[i][j].setFill(Color.BLUE);
                } else if (board[i][j] == 1) {
                    cells[i][j].setFill(Color.GOLD);
                }
            }
        }
    }

    void renderDirtyCells(int[][] board, List<int[]> dirtyIdxs) {
        // update cell colors based on board values.
        for (int[] changeIndexes : dirtyIdxs) {
            if (board[changeIndexes[0]][changeIndexes[1]] == 0) {
                cells[changeIndexes[0]][changeIndexes[1]].setFill(Color.BLUE);
            } else if (board[changeIndexes[0]][changeIndexes[1]] == 1) {
                cells[changeIndexes[0]][changeIndexes[1]].setFill(Color.GOLD);
            }
        }
    }
}
