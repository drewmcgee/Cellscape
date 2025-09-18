package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;

import java.util.Random;


public class App extends Application {

    public static final int ROWS = 100;
    public static final int COLUMNS = 100;

    public final Rectangle[][] cells = new Rectangle[ROWS][COLUMNS];
    public final int[][] board = new int[ROWS][COLUMNS];

    @Override
    public void start(Stage stage) {

        GridPane gridpane = new GridPane();

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                Rectangle rectangle = new Rectangle(2,2, Color.BLUE);
                gridpane.add(rectangle, j, i);
                cells[i][j] = rectangle;
                board[i][j] = 0;


                final int row_index = i;
                final int col_index = j;
                // paint the first cell on press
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
        }
        MyTimer loop = new MyTimer(cells, board);
        loop.start();

        stage.setTitle("JavaFX is up!");
        stage.setScene(new Scene(gridpane));
        stage.show();
    }

    private void paint(Rectangle r, MouseEvent e, int row, int col) {
        if (e.isPrimaryButtonDown()) {
            board[row][col] = 1;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

class MyTimer extends AnimationTimer {
    private long last = 0;
    private final Rectangle[][] cells;
    private final int[][] board;
    private final Random rand;

    MyTimer(Rectangle[][] cells, int[][] board) {
        this.cells = cells;
        this.board = board;
        this.rand = new Random(42);
    }

    @Override
    public void handle(long now) {
        if (last == 0) {
            last = now;
            return;
        };
        if (now - last < 33_000_000) return; // 33ms. don't do anything "inside" an update time step interval.
        last = now;
        Policy.step(board, rand);
        View.render(board, cells);
    }

}
