package org.example.scenarios;

import org.example.domain.SimulationBoard;

/**
 * PrebuiltScenario enum provides functional access to prebuilt board configurations.
 * Each scenario creates different patterns of sand particles for interesting visual effects.
 */
public enum PrebuiltScenario {
    EMPTY((b) -> Scenarios.clear(b)),
    PYRAMID((b) -> Scenarios.pyramid(b, 2, b[0].length/2, 30)),
    TOWER((b) -> Scenarios.tower(b, 3, b.length/2)),
    WALL((b) -> Scenarios.wall(b, 5)),
    DIAGONAL((b) -> Scenarios.diagonal(b, 3)),
    SPRINKLE((b) -> Scenarios.sprinkle(b, 0.05, 42L)),
    CHECKERBOARD((b) -> Scenarios.checkerboard(b, 5)),
    SPIRAL((b) -> Scenarios.spiral(b, Math.min(b.length, b[0].length)/2));
    
    public interface Applier { void apply(int[][] board); }
    public final Applier apply;
    PrebuiltScenario(Applier a) { this.apply = a; }
    
    /**
     * Applies this scenario to the given board (legacy method)
     * @param board The board to modify
     */
    public void apply(int[][] board) {
        this.apply.apply(board);
    }
    
    /**
     * Applies this scenario to the given board using domain object.
     * Preferred method - use this for new code.
     * @param board The board to modify
     */
    public void apply(SimulationBoard board) {
        // Use the new SimulationBoard-based scenario methods
        switch (this) {
            case EMPTY -> Scenarios.clear(board);
            case PYRAMID -> Scenarios.pyramid(board, 2, board.getCols()/2, 30);
            case TOWER -> Scenarios.tower(board, 3, board.getRows()/2);
            case WALL -> Scenarios.wall(board, 5);
            case DIAGONAL -> Scenarios.diagonal(board, 3);
            case SPRINKLE -> Scenarios.sprinkle(board, 0.05, 42L);
            case CHECKERBOARD -> Scenarios.checkerboard(board, 5);
            case SPIRAL -> Scenarios.spiral(board, Math.min(board.getRows(), board.getCols())/2);
        }
    }
}