package org.example;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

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
}
