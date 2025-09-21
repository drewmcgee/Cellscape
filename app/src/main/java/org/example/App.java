package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import java.util.Random;

public class App extends Application {

    public static final int ROWS = 100;
    public static final int COLUMNS = 100;

    private final Rectangle[][] cells = new Rectangle[ROWS][COLUMNS];
    private final int[][] board = new int[ROWS][COLUMNS];

    @Override
    public void start(Stage stage) {

        GridPane gridpane = new GridPane();

        // Apply a prebuilt scenario - just change this line to try different scenarios!
        PrebuiltScenario.PYRAMID.apply(board);

        DirtyBuffer dirty = new DirtyBuffer();
        Controller controller = new Controller(board, dirty);
        View view = new View(cells);
        Policy policy = new Policy(board, new Random(42), 30);

        buildGrid(gridpane, controller);

        SandAnimationTimer loop = new SandAnimationTimer(board, view, policy, dirty);
        loop.start();

        stage.setTitle("JavaFX is up!");
        stage.setScene(new Scene(gridpane));
        stage.show();
    }

    private void buildGrid(GridPane gridpane, Controller controller) {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                Rectangle rectangle = new Rectangle(5,5, Color.BLUE);
                gridpane.add(rectangle, j, i);
                cells[i][j] = rectangle;
                controller.attachInputEventHandling(rectangle, i, j);
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

