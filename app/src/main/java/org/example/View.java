package org.example;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.List;

public class View {
    static void render(int[][] board, Rectangle[][] cells) {
        // update cell colors based on board values.

        for (int i = 0; i < App.ROWS; i++) {
            for (int j = 0; j < App.COLUMNS; j++) {
                if (board[i][j] == 0) {
                    cells[i][j].setFill(Color.BLUE);
                } else if (board[i][j] == 1) {
                    cells[i][j].setFill(Color.GOLD);
                }
            }
        }
    }
    static void renderChangedCells(int[][] board, Rectangle[][] cells, List<int[]> changeLog) {
        // update cell colors based on board values.

        // if (changeLog.isEmpty()) {return;}

        for (int[] changeIndexes : changeLog) {
            if (board[changeIndexes[0]][changeIndexes[1]] == 0) {
                cells[changeIndexes[0]][changeIndexes[1]].setFill(Color.BLUE);
            } else if (board[changeIndexes[0]][changeIndexes[1]] == 1) {
                cells[changeIndexes[0]][changeIndexes[1]].setFill(Color.GOLD);
            }
        }
        changeLog.clear();
    }
}
