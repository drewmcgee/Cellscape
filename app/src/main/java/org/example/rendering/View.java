package org.example.rendering;

import org.example.domain.SimulationBoard;
import org.example.domain.ParticleType;
import org.example.domain.Constants;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class View {
    private final Rectangle[][] cells;

    public View(Rectangle[][] cells) {this.cells = cells;}

    public void render(int[][] board) {
        // Legacy method - update cell colors based on board values.
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j] == 0) {
                    cells[i][j].setFill(Constants.DEFAULT_COLOR);
                } else if (board[i][j] == 1) {
                    cells[i][j].setFill(Constants.COLOR_ONE);
                }
            }
        }
    }

    public void render(SimulationBoard board) {
        // Preferred method - update cell colors using domain object
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                ParticleType particle = board.getParticle(i, j);
                switch (particle) {
                    case EMPTY -> cells[i][j].setFill(Constants.DEFAULT_COLOR);
                    case SAND -> cells[i][j].setFill(Constants.COLOR_ONE);
                    case WATER -> cells[i][j].setFill(Constants.COLOR_TWO);
                }
            }
        }
    }

    public void renderCell(int[][] board, int r, int c) {
        // Legacy method - update cell colors based on board values.
        if (board[r][c] == 0) {
            cells[r][c].setFill(Constants.DEFAULT_COLOR);
        }
        else if (board[r][c] == 1) {
            cells[r][c].setFill(Constants.COLOR_ONE);
        }
        else if (board[r][c] == 2) {
            cells[r][c].setFill(Constants.COLOR_TWO);
        }
    }

    public void renderCell(SimulationBoard board, int r, int c) {
        // Preferred method - update cell color using domain object
        if (!board.isValid(r, c)) return;
        
        ParticleType particle = board.getParticle(r, c);
        switch (particle) {
            case EMPTY -> cells[r][c].setFill(Constants.DEFAULT_COLOR);
            case SAND -> cells[r][c].setFill(Constants.COLOR_ONE);
            case WATER -> cells[r][c].setFill(Constants.COLOR_TWO);
        }
    }
}
