package org.example;

import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;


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

                // paint the first cell on press
                rectangle.setOnMousePressed(e -> paint((Rectangle) e.getSource(), e));

                // IMPORTANT: start a full-press-drag gesture
                rectangle.setOnDragDetected(e -> {
                    rectangle.startFullDrag();
                    e.consume();
                });


                // paint as you drag into other cells
                rectangle.setOnMouseDragEntered(e -> {
                    if (e.isPrimaryButtonDown() || e.isSecondaryButtonDown()) {
                        paint((Rectangle) e.getSource(), e);
                    }
                });

            }
        }

        stage.setTitle("JavaFX is up!");
        stage.setScene(new Scene(gridpane));
        stage.show();
    }

    private void paint(Rectangle r, MouseEvent e) {
        if (e.isPrimaryButtonDown()) {
            r.setFill(Color.GOLD);            // draw
        } else if (e.isSecondaryButtonDown()) {
            r.setFill(Color.LIGHTGRAY);       // erase
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
