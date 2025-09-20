package org.example;

import java.util.Random;

public class Policy {
    private final int stickingProbability;
    private final int[][] board;
    private final Random rand;

    Policy(int[][] board, Random rand, int stickingProbability) {this.board = board; this.rand = rand; this.stickingProbability = stickingProbability;}

    private void gravity(DirtyWriter out) {
        // left, right, both, none
        for (int i = board.length - 2; i >= 0; i--) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j] == 0) {
                    continue;
                }
                if (board[i][j] == 1 && board[i + 1][j] == 0) {
                    // simulate falling
                    // you must iterate bottom up.
                    board[i][j] = 0;
                    board[i + 1][j] = 1;
                    out.write(i,j);
                    out.write(i + 1,j);


                }
                // stacked  block condition, can fall to either diagonal.
                else if (board[i][j] == 1 && board[i + 1][j] == 1) {
                    boolean leftOpen = j - 1 >= 0 && board[i + 1][j - 1] == 0;
                    boolean rightOpen = j + 1 < board[0].length && board[i + 1][j + 1] == 0;

                    if (leftOpen || rightOpen) {
                        boolean pickLeft = (leftOpen && rightOpen) ? rand.nextBoolean() : leftOpen;
                        int dj = pickLeft ? -1 : +1;   // policy

                        if (rand.nextInt(100) < stickingProbability) {
                            continue;
                        }
                        board[i + 1][j + dj] = 1;              // single write site
                        board[i][j] = 0;
                        out.write(i + 1, j + dj);
                        out.write(i,j);
                    }
                }
            }
        }
    }

    public void step(DirtyWriter buffer) {
        // iterate board bottom to top
        gravity(buffer);
    }
}
