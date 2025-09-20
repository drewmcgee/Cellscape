package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;

import java.util.Random;


public class App extends Application {

    public static final int ROWS = 10;
    public static final int COLUMNS = 10;

    public final Rectangle[][] cells = new Rectangle[ROWS][COLUMNS];
    public final int[][] board = new int[ROWS][COLUMNS];

    @Override
    public void start(Stage stage) {

        GridPane gridpane = new GridPane();

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                Rectangle rectangle = new Rectangle(100,100, Color.BLUE);
                gridpane.add(rectangle, j, i);
                cells[i][j] = rectangle;
                board[i][j] = 0;
                Controller.attachInputEventHandling(board, rectangle, i, j);
            }
        }
        MyTimer loop = new MyTimer(cells, board);
        loop.start();

        stage.setTitle("JavaFX is up!");
        stage.setScene(new Scene(gridpane));
        stage.show();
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
            View.render(board, cells);
            return;
        };
        if (now - last < 33_000_000) return; // 33ms. don't do anything "inside" an update time step interval.
        last = now;
        //View.render(board, cells);
        View.renderChangedCells(board,cells,Policy.changeLog);
        Policy.step(board, rand);

    }

}
