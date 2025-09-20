package org.example;

import javafx.animation.AnimationTimer;
import javafx.scene.shape.Rectangle;

import java.util.Random;

class SandAnimationTimer extends AnimationTimer {
    private long last = 0;
    private final Rectangle[][] cells;
    private final int[][] board;
    private final Random rand;

    SandAnimationTimer(Rectangle[][] cells, int[][] board) {
        this.cells = cells;
        this.board = board;
        this.rand = new Random(42);
    }

    @Override
    public void handle(long now) {
        if (last == 0) {
            last = now;
            View.render(board, cells);
            return;
        }
        ;
        if (now - last < 33_000_000) return; // 33ms. don't do anything "inside" an update time step interval.
        last = now;
        //View.render(board, cells);
        View.renderChangedCells(board, cells, Policy.changeLog);
        Policy.step(board, rand);

    }

}
