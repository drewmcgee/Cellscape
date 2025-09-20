package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;


public class App extends Application {

    public static final int ROWS = 100;
    public static final int COLUMNS = 100;

    public final Rectangle[][] cells = new Rectangle[ROWS][COLUMNS];
    public final int[][] board = new int[ROWS][COLUMNS];

    @Override
    public void start(Stage stage) {

        GridPane gridpane = new GridPane();
        buildGrid(gridpane);

        SandAnimationTimer loop = new SandAnimationTimer(cells, board);
        loop.start();

        stage.setTitle("JavaFX is up!");
        stage.setScene(new Scene(gridpane));
        stage.show();
    }

    private void buildGrid(GridPane gridpane) {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                Rectangle rectangle = new Rectangle(5,5, Color.BLUE);
                gridpane.add(rectangle, j, i);
                cells[i][j] = rectangle;
                board[i][j] = 0;
                Controller.attachInputEventHandling(board, rectangle, i, j);
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

