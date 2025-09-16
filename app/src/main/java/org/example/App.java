package org.example;

import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;

import java.awt.*;


public class App extends Application {
    @Override
    public void start(Stage stage) {

        GridPane gridpane = new GridPane();

        int ROWS = 10;
        int COLUMNS = 10;

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                Rectangle rectangle = new Rectangle(10,10, Color.BLUE);
                gridpane.add(rectangle, j, i);
                rectangle.setStroke(Color.BLACK);
                rectangle.setOnMouseClicked(event -> {
                    rectangle.setFill(Color.RED);
                    double y_coord = rectangle.getY();
                    Pane children = gridpane.getChildren().;

                });
            }
        }

        stage.setTitle("JavaFX is up!");
        stage.setScene(new Scene(gridpane));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
