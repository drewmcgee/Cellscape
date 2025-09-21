package org.example;

import javafx.application.Application;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class App extends Application {

    public static final int ROWS = 100;
    public static final int COLUMNS = 100;

    private final Rectangle[][] cells = new Rectangle[ROWS][COLUMNS];
    private final int[][] board = new int[ROWS][COLUMNS];
    private SimulationView simulationView;

    @Override
    public void start(Stage stage) {
        simulationView = new SimulationView(stage, board, cells);
        simulationView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

