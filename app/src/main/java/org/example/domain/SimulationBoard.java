package org.example.domain;

/**
 * Domain object that encapsulates the simulation board state.
 * Wraps the existing int[][] for gradual migration without breaking changes.
 * 
 * Migration Strategy:
 * 1. Wrap existing int[][] - no breaking changes
 * 2. Gradually replace direct array access with domain methods
 * 3. Eventually make the array private
 */
public class SimulationBoard {
    private final int[][] data;  // Changed from 'cells' to 'data' to avoid confusion
    private final int rows;
    private final int cols;
    
    /**
     * Creates a board wrapper around existing int[][] array.
     * This allows gradual migration without breaking existing code.
     */
    public SimulationBoard(int[][] existingBoard) {
        this.data = existingBoard;
        this.rows = existingBoard.length;
        this.cols = existingBoard[0].length;
    }
    
    /**
     * Creates a new empty board with specified dimensions.
     */
    public SimulationBoard(int rows, int cols) {
        this.data = new int[rows][cols];
        this.rows = rows;
        this.cols = cols;
    }
    
    // ========== LEGACY SUPPORT (for gradual migration) ==========
    
    /**
     * @deprecated Use domain methods instead of direct array access.
     * This method exists only for gradual migration - will be removed eventually.
     */
    @Deprecated
    public int[][] getRawBoard() {
        return data;
    }
    
    // ========== DOMAIN METHODS (use these going forward) ==========
    
    /**
     * Gets the particle type at the specified position.
     * @return ParticleType.EMPTY if position is invalid
     */
    public ParticleType getParticle(int row, int col) {
        if (!isValid(row, col)) {
            return ParticleType.EMPTY;
        }
        return ParticleType.fromId(data[row][col]);
    }
    
    /**
     * Sets the particle type at the specified position.
     * Does nothing if position is invalid.
     */
    public void setParticle(int row, int col, ParticleType particle) {
        if (!isValid(row, col)) {
            return;
        }
        data[row][col] = particle.getId();
    }
    
    /**
     * Gets the raw particle ID at the specified position.
     * @return 0 if position is invalid
     */
    public int getParticleId(int row, int col) {
        if (!isValid(row, col)) {
            return 0;
        }
        return data[row][col];
    }
    
    /**
     * Sets the raw particle ID at the specified position.
     * Does nothing if position is invalid.
     */
    public void setParticleId(int row, int col, int particleId) {
        if (!isValid(row, col)) {
            return;
        }
        data[row][col] = particleId;
    }
    
    /**
     * Checks if the specified position is within board boundaries.
     */
    public boolean isValid(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }
    
    /**
     * Checks if the specified position is empty.
     */
    public boolean isEmpty(int row, int col) {
        return getParticle(row, col) == ParticleType.EMPTY;
    }
    
    /**
     * Clears the entire board (sets all positions to EMPTY).
     */
    public void clear() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                data[i][j] = 0;
            }
        }
    }
    
    /**
     * Creates a deep copy of this board.
     */
    public SimulationBoard copy() {
        int[][] newData = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(data[i], 0, newData[i], 0, cols);
        }
        return new SimulationBoard(newData);
    }
    
    // ========== GETTERS ==========
    
    public int getRows() {
        return rows;
    }
    
    public int getCols() {
        return cols;
    }
    
    // ========== UTILITY METHODS ==========
    
    /**
     * Counts total number of particles of a specific type.
     */
    public int countParticles(ParticleType type) {
        int count = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (getParticle(i, j) == type) {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Gets a string representation of the board (useful for debugging).
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("SimulationBoard[").append(rows).append("x").append(cols).append("]:\n");
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                ParticleType particle = getParticle(i, j);
                switch (particle) {
                    case EMPTY -> sb.append(".");
                    case SAND -> sb.append("S");
                    case WATER -> sb.append("W");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
