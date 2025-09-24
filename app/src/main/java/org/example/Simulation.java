package org.example;


import java.util.Random;

class Simulation  {
    private final Policy policy;
    private final DirtyBuffer dirtyBuffer;
    private final SimulationBoard board;

    Simulation(SimulationBoard board) {
        this.board = board;
        this.policy = new Policy(board, new Random(42), 30);
        this.dirtyBuffer = new DirtyBuffer();
    }

    public void step() {
        policy.step(dirtyBuffer);
        dirtyBuffer.forEachAndClear((r,c) -> {/* NOOP */});
    }

    public void stepAndRender(View view) {
        policy.step(dirtyBuffer);
        dirtyBuffer.forEachAndClear((r,c) -> {view.renderCell(board, r, c);});
    }

    public void stepN(int n) {
        for (int i = 0; i < n; i++) {step();}
    }

}
