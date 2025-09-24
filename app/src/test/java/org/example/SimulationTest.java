package org.example;

import org.example.domain.SimulationBoard;
import org.example.simulation.Simulation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class SimulationTest {

    // --- helpers ---
    private static int[][] zeros(int rows, int cols) {
        return new int[rows][cols];
    }

    private static int sum(int[][] a) {
        int s = 0;
        for (int[] row : a) for (int v : row) s += v;
        return s;
    }

    private static void assertBoardsEqual(int[][] a, int[][] b) {
        assertEquals(a.length, b.length, "row count");
        assertEquals(a[0].length, b[0].length, "col count");
        for (int r = 0; r < a.length; r++) {
            assertArrayEquals(a[r], b[r], "row " + r);
        }
    }

    private static int[][] deepCopy(int[][] src) {
        int[][] dst = new int[src.length][src[0].length];
        for (int r = 0; r < src.length; r++) {
            System.arraycopy(src[r], 0, dst[r], 0, src[0].length);
        }
        return dst;
    }

    // 1) A single grain above empty space falls straight down to the bottom.
    @Test
    void singleGrainFallsStraightDown() {
        int rows = 5, cols = 3, c = 1;
        int[][] board = zeros(rows, cols);
        board[0][c] = 1; // grain at top, same column empty below

        Simulation sim = new Simulation(new SimulationBoard(board));
        sim.stepN(10);

        // Expect grain at bottom in same column, nothing else changed
        for (int r = 0; r < rows - 1; r++) {
            assertEquals(0, board[r][c], "should have fallen past row " + r);
        }
        assertEquals(1, board[rows - 1][c], "should rest on bottom");
        assertEquals(1, sum(board), "mass conserved: exactly one grain");
    }


    // 3) Trapped grain at edge with blocked diagonals does not move.
    @Test
    void trappedEdgeIsStable() {
        // Layout:
        // [row 0] 1 . .
        // [row 1] 1 1 .
        int[][] board = zeros(2, 3);
        board[0][0] = 1; // the grain under test
        board[1][0] = 1; // block below
        board[1][1] = 1; // block right-diagonal; left-diagonal is out of bounds

        int[][] before = deepCopy(board);

        Simulation sim = new Simulation(new SimulationBoard(board));
        sim.stepN(20);

        assertBoardsEqual(before, board);
        assertEquals(sum(before), sum(board), "mass conserved");
    }

    // 4) Mass is conserved for arbitrary patterns.
    @Test
    void massConservedOverManySteps() {
        int rows = 20, cols = 20;
        int[][] board = zeros(rows, cols);

        // Simple pattern: a diagonal line of 1s near the top-left
        for (int i = 0; i < 10; i++) board[i][i] = 1;

        int massBefore = sum(board);
        Simulation sim = new Simulation(new SimulationBoard(board));
        sim.stepN(500);

        assertEquals(massBefore, sum(board));
    }

    // 5) Determinism: same initial board produces the same final board
    //    (Simulation uses a fixed seed Random(42) internally).
    @Test
    void deterministicGivenSameInitialBoard() {
        int rows = 12, cols = 12;
        int[][] a = zeros(rows, cols);
        // A small pyramid
        a[0][6] = 1;
        a[1][5] = a[1][6] = a[1][7] = 1;
        a[2][4] = a[2][5] = a[2][6] = a[2][7] = a[2][8] = 1;

        int[][] b = deepCopy(a);

        Simulation sim1 = new Simulation(new SimulationBoard(a));
        Simulation sim2 = new Simulation(new SimulationBoard(b));

        sim1.stepN(400);
        sim2.stepN(400);

        assertBoardsEqual(a, b);
    }
}
