package org.example.simulation;

import org.example.domain.SimulationBoard;

import java.util.Random;

public class Policy {
    private final int stickingProbability;
    private final SimulationBoard simulationBoard;
    private final int[][] board; // Legacy access - will be removed eventually
    private final Random rand;
    private final int EMPTY = 0;
    private final int SAND = 1;
    private final int WATER = 2;

    Policy(SimulationBoard simulationBoard, Random rand, int stickingProbability) {
        this.simulationBoard = simulationBoard; 
        this.board = simulationBoard.getRawBoard(); // For gradual migration
        this.rand = rand; 
        this.stickingProbability = stickingProbability;
    }

    private static class Alternator {
        private int binary;

        Alternator() {
            this.binary = 0;
        }

        public int get() {
            return binary;
        }

        public void alternate() {
            if (binary == 0) {
                binary = 1;
            } else {
                binary = 0;
            }
        }
    }


    private void twoTypePhysics(DirtyWriter out) {
        Alternator alternator = new Alternator();
        for (int i = board.length - 1; i >= 0; i--) {
            int altValue = alternator.get();
            alternator.alternate();
            for (int j_loop = 0; j_loop < board[0].length; j_loop++) {
                int j = j_loop;
                if (altValue == 0) {j = j_loop;} else {j = board[0].length - 1 - j_loop;}

                if (board[i][j] == EMPTY) {
                    continue;
                }
                if (isEmptyBelow(i, j)) {
                    fallVertically(out, i, j, board[i][j]);
                    continue;
                }

                if (sandOnWater(i, j)) {
                    swapPixelValues(out, i, j);
                    continue;
                }

                if (waterOnSand(i, j)) {
                    if (fallDiagonally(out, j, i)) {continue;}
                    if (oozeSideways(out, i, j)) {continue;}
                    continue;
                }

                if (waterOnGround(i, j)) {
                    oozeSideways(out, i, j);
                }

                if (waterOnWater(i, j)) {
                    int blockId = board[i][j];
                    if (fallDiagonally(out, j, i)) {continue;}
                    if (slideSideways(out, i, j)) {continue;}
                    if (oozeSideways(out, j, i)) {continue;}
                    continue;
                }
            }
        }
    }

    private void swapPixelValues(DirtyWriter out, int i, int j) {
        int initialTopValue = board[i][j];
        int initialBottomValue = board[i + 1][j];
        board[i][j] = initialBottomValue;
        board[i + 1][j] = initialTopValue;
        out.write(i, j);
        out.write(i + 1, j);
    }

    private boolean isEmptyBelow (int i, int j) {
        return isFallingCellType(i, j) && rowInBounds(i + 1) && board[i + 1][j] == EMPTY;
    }

    private boolean sandOnWater(int i, int j) {
        return (board[i][j] == SAND && rowInBounds(i+1) && board[i + 1][j] == WATER);
    }

    private boolean waterOnSand(int i, int j) {
        return board[i][j] == WATER && rowInBounds(i+1) && board[i + 1][j] == SAND;
    }

    private boolean waterOnGround(int i, int j) {
        return board[i][j] == WATER && !rowInBounds(i+1);
    }

    private boolean waterOnWater(int i, int j) {
        return board[i][j] == WATER && rowInBounds(i+1) && board[i + 1][j] == WATER;
    }

    private boolean rowInBounds(int row) {return (row >= 0) && (row < board.length);}
    private boolean colInBounds(int col) {return (col >= 0) && (col < board[0].length);}

    private boolean isFallingCellType(int i, int j) {return (board[i][j] == SAND || board[i][j] == WATER);}



    private void fallVertically(DirtyWriter out, int i, int j, int blockId) {
        board[i][j] = 0;
        board[i + 1][j] = blockId;
        out.write(i, j);
        out.write(i + 1, j);
        return;
    }

    private boolean fallDiagonally(DirtyWriter out, int j, int i) {
        int blockId = board[i][j];
        boolean leftOpen = j - 1 >= 0 && board[i + 1][j - 1] == 0;
        boolean rightOpen = j + 1 < board[0].length && board[i + 1][j + 1] == 0;

        if (leftOpen || rightOpen) {
            boolean pickLeft = (leftOpen && rightOpen) ? rand.nextBoolean() : leftOpen;
            int dj = pickLeft ? -1 : +1;   // policy

            if (rand.nextInt(100) < stickingProbability) {
                return false;
            }
            board[i + 1][j + dj] = blockId;
            board[i][j] = 0;
            out.write(i + 1, j + dj);
            out.write(i, j);
            return true;
        }
        return false;
    }

    private boolean slideSideways(DirtyWriter out, int i, int j) {
        int blockId = board[i][j];
        int dj = 1;
        boolean slid = false;
        if ((colInBounds(j+1) && board[i][j+1] == EMPTY) || (colInBounds(j-1) && board[i][j-1] == EMPTY)) {
            if ((colInBounds(j+1) && colInBounds(j-1)) && (board[i][j+1] == EMPTY && board[i][j-1] == EMPTY)) {
                boolean isLeft = rand.nextBoolean();
                dj = isLeft ? -1 : +1;
            } else if (colInBounds(j-1) && board[i][j-1] == EMPTY) {
                dj = -1;
            } else {dj = 1;}
            board[i][j+dj] = blockId;
            board[i][j] = EMPTY;
            out.write(i, j + dj);
            out.write(i, j );
            slid = true;
        }
        return slid;
    }

    private boolean oozeSideways(DirtyWriter out, int i, int j) {
        int blockId = board[i][j];
        int dj = 1;
        boolean oozed = false;
        if ((colInBounds(j - 1) && (board[i][j-1] == EMPTY)) || (colInBounds(j + 1)) && (board[i][j+1] == EMPTY)) {
            if (colInBounds(j - 1) && colInBounds(j + 1) && (board[i][j-1] == EMPTY) && board[i][j+1] == EMPTY) {
                boolean isLeft = rand.nextBoolean();
                dj = isLeft ? -1 : +1;
            } else if (colInBounds(j - 1) && board[i][j-1] == EMPTY) {
                dj = -1;
            } else {dj = 1;}
            board[i][j+dj] = blockId;
            board[i][j] = EMPTY;
            out.write(i,j+ dj);
            out.write(i, j);
            oozed = true;
        }
        return oozed;
    }

    public void step(DirtyWriter buffer) {
        twoTypePhysics(buffer);
    }
}
