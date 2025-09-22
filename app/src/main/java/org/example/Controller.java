package org.example;

import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;

public class Controller {
    private final int[][] board;
    private final DirtyWriter out;
    private final View view;
    private static final int DEFAULT_BRUSH_RADIUS = 5;

    Controller(int[][] board, DirtyWriter out, View view) {this.board = board; this.out = out; this.view = view;}

    void attachInputEventHandling(Rectangle rectangle, int row_index, int col_index) {
        rectangle.setOnMousePressed(e -> paint((Rectangle) e.getSource(), e, row_index, col_index));

        // IMPORTANT: start a full-press-drag gesture
        rectangle.setOnDragDetected(e -> {
            rectangle.startFullDrag();
            e.consume();
        });

        // paint as you drag into other cells
        rectangle.setOnMouseDragEntered(e -> {
            if (e.isPrimaryButtonDown() || e.isSecondaryButtonDown()) {
                paint((Rectangle) e.getSource(), e, row_index, col_index);
            }
        });
    }

    private void paint(Rectangle r, MouseEvent e, int row, int col) {
        paint(r,e,row,col, DEFAULT_BRUSH_RADIUS);
    }

    private void paint(Rectangle r, MouseEvent e, int row, int col, int brushSize) {
        if (e.isPrimaryButtonDown()) {
            for (int i = 0; i < brushSize; i++) {
                if (col + i < board[0].length) {
                    // board[row][col + i] = 1;
                    this.board[row + i][col] = 1;
                    out.write(row, col + i);
                    view.renderCell(board, row + i, col);

                }
            }
        }
    }
}
