package org.example;

import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;

public class Controller {

    private static final int DEFAULT_BRUSH_RADIUS = 5;

    static void attachInputEventHandling(int[][] board, Rectangle rectangle, int row_index, int col_index) {
        rectangle.setOnMousePressed(e -> paint(board,(Rectangle) e.getSource(), e, row_index, col_index));

        // IMPORTANT: start a full-press-drag gesture
        rectangle.setOnDragDetected(e -> {
            rectangle.startFullDrag();
            e.consume();
        });

        // paint as you drag into other cells
        rectangle.setOnMouseDragEntered(e -> {
            if (e.isPrimaryButtonDown() || e.isSecondaryButtonDown()) {
                paint(board, (Rectangle) e.getSource(), e, row_index, col_index);
            }
        });
    }

    private static void paint(int[][] board, Rectangle r, MouseEvent e, int row, int col) {
        paint(board,r,e,row,col, DEFAULT_BRUSH_RADIUS);
    }

    private static void paint(int[][] board, Rectangle r, MouseEvent e, int row, int col, int brushSize) {
        if (e.isPrimaryButtonDown()) {
            for (int i = 0; i < brushSize; i++) {
                if (col + i < App.COLUMNS) {
                    // board[row][col + i] = 1;
                    board[row + i][col] = 1;
                    Policy.changeLog.add(new int[]{row, col + i});
                }
            }
        }
    }
}
