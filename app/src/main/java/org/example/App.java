package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class App extends Application {

    public static final int ROWS = 200;
    public static final int COLUMNS = 200;

    public final Rectangle[][] cells = new Rectangle[ROWS][COLUMNS];
    public final int[][] board = new int[ROWS][COLUMNS];

    @Override
    public void start(Stage stage) {

        GridPane gridpane = new GridPane();

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                Rectangle rectangle = new Rectangle(2,2, Color.BLUE);
                // rectangle.setStroke(Color.BLACK);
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
            r.setFill(Color.GOLD);
            board[row][col] = 1;

        } else if (e.isSecondaryButtonDown()) {
            r.setFill(Color.LIGHTGRAY);       // erase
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
        step();
        render();
    }

    private void step() {
        // iterate board bottom to top
        gravity();
    }

    private void gravity() {
        record Pair(int first, int second) {}
        List<Pair> diagonal_zeros = new ArrayList<>();
        boolean left_diagonal = false;
        boolean right_diagonal = false;
        // left, right, both, none
        for (int i = App.ROWS - 2; i >= 0; i--) {
            for (int j = 0; j < App.COLUMNS; j++) {
                if (board[i][j] == 1 && board[i+1][j] == 0) {
                    // simulate falling
                    // you must iterate bottom up.
                    board[i][j] = 0;
                    board[i+1][j] = 1;
                }
                // stacked  block condition, can fall to either diagonal.
                else if (board[i][j] == 1 && board[i+1][j] == 1) {
                    if ((i < App.ROWS - 1) && (j > 0 && j < App.COLUMNS - 2)) { // not a perfect edge of board condition
                        if (board[i+1][j-1] == 0 || board[i+1][j+1] == 0) {
                            left_diagonal = false;
                            right_diagonal = false;
                            if (board[i+1][j-1] == 0) {
                                left_diagonal = true;
                            }
                            if (board[i+1][j+1] == 0) {
                                right_diagonal = true;
                            }
                            int randDirection = this.rand.nextInt(2);
                            if (randDirection == 0) {
                                if (left_diagonal) {
                                    board[i+1][j-1] = 1;
                                    board[i][j] = 0;
                                }
                                else if (right_diagonal) {
                                    board[i+1][j+1] = 1;
                                    board[i][j] = 0;
                                }
                            } else {
                                if (right_diagonal) {
                                    board[i+1][j+1] = 1;
                                    board[i][j] = 0;
                                }
                                else if (left_diagonal) {
                                    board[i+1][j-1] = 1;
                                    board[i][j] = 0;
                                }
                            }
                        }
                    }
                }
            }
        }

    }

    private void render() {
        // update cell colors based on board values.

        for (int i = 0; i < App.ROWS; i++) {
            for (int j = 0; j < App.COLUMNS; j++) {
                if (board[i][j] == 0) {
                    cells[i][j].setFill(Color.BLUE);
                }
                else if (board[i][j] == 1) {
                    cells[i][j].setFill(Color.GOLD);
                }
            }
        }
    }
}
