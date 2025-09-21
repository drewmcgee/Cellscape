package org.example;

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
     * Applies this scenario to the given board
     * @param board The board to modify
     */
    public void apply(int[][] board) {
        this.apply.apply(board);
    }
}