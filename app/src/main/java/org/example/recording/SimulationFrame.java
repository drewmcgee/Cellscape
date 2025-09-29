package org.example.recording;

import org.example.domain.SimulationBoard;

import java.io.Serializable;

/**
 * Immutable representation of a single simulation frame.
 * Captures complete board state at a specific point in time.
 */
public class SimulationFrame implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final int[][] boardData;
    private final int rows;
    private final int cols;
    private final long relativeTimestamp;
    
    /**
     * Creates a new simulation frame by deep-copying the board state.
     * 
     * @param board The simulation board to capture
     * @param relativeTimestamp Time relative to recording start (milliseconds)
     */
    public SimulationFrame(SimulationBoard board, long relativeTimestamp) {
        this.rows = board.getRows();
        this.cols = board.getCols();
        this.relativeTimestamp = relativeTimestamp;
        
        // Deep copy board data to ensure immutability
        this.boardData = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                this.boardData[i][j] = board.getParticleId(i, j);
            }
        }
    }
    
    /**
     * Reconstructs a SimulationBoard from this frame's data.
     * 
     * @return A new SimulationBoard with this frame's state
     */
    public SimulationBoard reconstructBoard() {
        int[][] newData = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(boardData[i], 0, newData[i], 0, cols);
        }
        return new SimulationBoard(newData);
    }
    
    // Getters
    public long getRelativeTimestamp() { return relativeTimestamp; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    
    @Override
    public String toString() {
        return String.format("SimulationFrame{timestamp=%dms, size=%dx%d}", 
                           relativeTimestamp, rows, cols);
    }
}
