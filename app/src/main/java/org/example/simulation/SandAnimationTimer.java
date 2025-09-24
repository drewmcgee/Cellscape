package org.example.simulation;

import org.example.domain.SimulationBoard;
import org.example.rendering.View;

import javafx.animation.AnimationTimer;

public class SandAnimationTimer extends AnimationTimer {
    private long last = 0;
    private final SimulationBoard board;
    private final View view;
    private final Policy policy;
    private final DirtyBuffer dirtyBuffer;

    public SandAnimationTimer(SimulationBoard board, View view, Policy policy, DirtyBuffer dirtyBuffer) {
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
            return;
        }
        ;
        if (now - last < 10_000_000) return; // 100ms. don't do anything "inside" an update time step interval.
        last = now;
        // TO-DO replace with the stepAndRender method from Simulation class (and get order of operations right)
        dirtyBuffer.forEachAndClear((r,c) -> {view.renderCell(board, r, c);});
        policy.step(dirtyBuffer);
    }

}
