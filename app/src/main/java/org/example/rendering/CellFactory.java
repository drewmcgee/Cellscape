package org.example.rendering;

import org.example.domain.Constants;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * CellFactory creates standardized cell objects for the simulation.
 * Provides a single source of truth for cell configuration and makes it easy
 * to change cell implementation in the future.
 */
public class CellFactory {

    /**
     * Creates a standard cell with default configuration
     * @return A Rectangle configured as a simulation cell
     */
    public static Rectangle createCell() {
        return new Rectangle(Constants.CELL_SIZE, Constants.CELL_SIZE, Constants.DEFAULT_COLOR);
    }
    
    /**
     * Creates a cell with custom size but default color
     * @param size The size of the cell
     * @return A Rectangle configured as a simulation cell
     */
    public static Rectangle createCell(int size) {
        return new Rectangle(size, size, Constants.DEFAULT_COLOR);
    }
    
    /**
     * Creates a cell with custom size and color
     * @param size The size of the cell
     * @param color The color of the cell
     * @return A Rectangle configured as a simulation cell
     */
    public static Rectangle createCell(int size, Color color) {
        return new Rectangle(size, size, color);
    }
}
