package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Policy {
    private final static int stickingProbability = 30;
    public static List<int[]> changeLog = new ArrayList<int[]>();

    public static void gravity(int[][] board, Random rand) {
        // left, right, both, none
        for (int i = App.ROWS - 2; i >= 0; i--) {
            for (int j = 0; j < App.COLUMNS; j++) {
                if (board[i][j] == 0) {
                    continue;
                }
                if (board[i][j] == 1 && board[i + 1][j] == 0) {
                    // simulate falling
                    // you must iterate bottom up.
                    board[i][j] = 0;
                    board[i + 1][j] = 1;
                    changeLog.add(new int[]{i, j});
                    changeLog.add(new int[]{i + 1, j});

                }
                // stacked  block condition, can fall to either diagonal.
                else if (board[i][j] == 1 && board[i + 1][j] == 1) {
                    if (j > 0 && j < App.COLUMNS - 1) {            // bounds
                        boolean leftOpen = board[i + 1][j - 1] == 0;
                        boolean rightOpen = board[i + 1][j + 1] == 0;

                        if (leftOpen || rightOpen) {
                            boolean pickLeft = (leftOpen && rightOpen) ? rand.nextBoolean() : leftOpen;
                            int dj = pickLeft ? -1 : +1;   // policy

                            if (rand.nextInt(100) < stickingProbability) {
                                continue;
                            }
                            board[i + 1][j + dj] = 1;              // single write site
                            board[i][j] = 0;
                            changeLog.add(new int[]{i+ 1, j + dj});
                            changeLog.add(new int[]{i, j});
                        }
                    }
                }
            }
        }

    }

    public static void step(int[][] board, Random rand) {
        // iterate board bottom to top
        gravity(board, rand);
    }
}
