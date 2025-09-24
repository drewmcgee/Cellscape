package org.example.input;

import org.example.domain.SimulationBoard;
import org.example.domain.ParticleType;
import org.example.simulation.DirtyWriter;
import org.example.rendering.View;

import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;

public class Controller {
    private final SimulationBoard board;
    private final DirtyWriter out;
    private final View view;
    private static final int DEFAULT_BRUSH_RADIUS = 5;
    private ParticleType selectedParticleType = ParticleType.SAND;

    public Controller(SimulationBoard board, DirtyWriter out, View view) {this.board = board; this.out = out; this.view = view;}
    
    public void setSelectedParticleType(ParticleType particleType) {
        this.selectedParticleType = particleType;
    }

    public void attachInputEventHandling(Rectangle rectangle, int row_index, int col_index) {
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
                if (board.isValid(row + i, col)) {
                    board.setParticle(row + i, col, selectedParticleType);
                    out.write(row, col + i);
                    view.renderCell(board, row + i, col);
                }
            }
        }
    }
}
