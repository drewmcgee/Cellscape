package org.example;

import javafx.animation.AnimationTimer;

class SandAnimationTimer extends AnimationTimer {
    private long last = 0;
    private final int[][] board;
    private final View view;
    private final Policy policy;
    private final DirtyBuffer dirtyBuffer;

    SandAnimationTimer(int[][] board, View view, Policy policy, DirtyBuffer dirtyBuffer) {
        this.board = board;
        this.view = view;
        this.policy = policy;
        this.dirtyBuffer = dirtyBuffer;
    }

    @Override
    public void handle(long now) {
        if (last == 0) {
            last = now;
            view.render(board);
            dirtyBuffer.clear();
            return;
        }
        ;
        if (now - last < 33_000_000) return; // 33ms. don't do anything "inside" an update time step interval.
        last = now;
        view.renderDirtyCells(board, dirtyBuffer.getChangeLog());
        dirtyBuffer.clear();
        policy.step(dirtyBuffer);

    }

}
