package org.example.scenarios;

import org.example.domain.SimulationBoard;
import org.example.domain.ParticleType;

/**
 * Scenarios utility class containing static methods for creating different board patterns.
 * Each method applies a specific pattern to the given board array.
 */
public class Scenarios {
    
    /**
     * Clears the entire board (sets all cells to 0)
     */
    public static void clear(int[][] board) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                board[i][j] = 0;
            }
        }
    }
    
    /**
     * Clears the entire board using the domain object.
     * Preferred method - use this for new code.
     */
    public static void clear(SimulationBoard board) {
        board.clear();
    }
    
    /**
     * Creates a pyramid pattern in the center of the board
     * @param board The board to modify
     * @param minWidth Minimum width at the top
     * @param centerCol Center column position
     * @param maxHeight Maximum height of the pyramid
     */
    public static void pyramid(int[][] board, int minWidth, int centerCol, int maxHeight) {
        int rows = board.length;
        int cols = board[0].length;
        
        for (int row = rows - 1; row >= rows - maxHeight && row >= 0; row--) {
            int width = minWidth + (rows - 1 - row) * 2;
            int startCol = centerCol - width / 2;
            int endCol = centerCol + width / 2;
            
            for (int col = startCol; col <= endCol; col++) {
                if (col >= 0 && col < cols) {
                    board[row][col] = 1;
                }
            }
        }
    }
    
    /**
     * Creates a pyramid pattern using the domain object.
     * Preferred method - use this for new code.
     */
    public static void pyramid(SimulationBoard board, int minWidth, int centerCol, int maxHeight) {
        int rows = board.getRows();
        int cols = board.getCols();
        
        for (int row = rows - 1; row >= rows - maxHeight && row >= 0; row--) {
            int width = minWidth + (rows - 1 - row) * 2;
            int startCol = centerCol - width / 2;
            int endCol = centerCol + width / 2;
            
            for (int col = startCol; col <= endCol; col++) {
                if (board.isValid(row, col)) {
                    board.setParticle(row, col, ParticleType.SAND);
                }
            }
        }
    }
    
    /**
     * Creates a tall tower in the center of the board
     * @param board The board to modify
     * @param width Width of the tower
     * @param height Height of the tower
     */
    public static void tower(int[][] board, int width, int height) {
        int rows = board.length;
        int cols = board[0].length;
        int centerCol = cols / 2;
        
        int startCol = centerCol - width / 2;
        int endCol = centerCol + width / 2;
        
        for (int row = rows - 1; row >= rows - height && row >= 0; row--) {
            for (int col = startCol; col <= endCol; col++) {
                if (col >= 0 && col < cols) {
                    board[row][col] = 1;
                }
            }
        }
    }
    
    /**
     * Creates a horizontal wall across the middle of the board
     * @param board The board to modify
     * @param thickness Height of the wall
     */
    public static void wall(int[][] board, int thickness) {
        int rows = board.length;
        int cols = board[0].length;
        int wallRow = rows / 2;
        
        for (int row = wallRow; row < wallRow + thickness && row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                board[row][col] = 1;
            }
        }
    }
    
    /**
     * Creates a diagonal line across the board
     * @param board The board to modify
     * @param width Thickness of the diagonal line
     */
    public static void diagonal(int[][] board, int width) {
        int rows = board.length;
        int cols = board[0].length;
        
        for (int i = 0; i < Math.min(rows, cols); i++) {
            for (int offset = -width/2; offset <= width/2; offset++) {
                int row = i;
                int col = i + offset;
                if (row >= 0 && row < rows && col >= 0 && col < cols) {
                    board[row][col] = 1;
                }
            }
        }
    }
    
    /**
     * Creates random dots scattered across the board
     * @param board The board to modify
     * @param density Fraction of cells to fill (0.0 to 1.0)
     * @param seed Random seed for reproducibility
     */
    public static void sprinkle(int[][] board, double density, long seed) {
        int rows = board.length;
        int cols = board[0].length;
        int numDots = (int) (rows * cols * density);
        
        java.util.Random random = new java.util.Random(seed);
        
        for (int i = 0; i < numDots; i++) {
            int row = random.nextInt(rows);
            int col = random.nextInt(cols);
            board[row][col] = 1;
        }
    }
    
    /**
     * Creates a checkerboard pattern
     * @param board The board to modify
     * @param blockSize Size of each checkerboard block
     */
    public static void checkerboard(int[][] board, int blockSize) {
        int rows = board.length;
        int cols = board[0].length;
        
        for (int i = 0; i < rows; i += blockSize) {
            for (int j = 0; j < cols; j += blockSize) {
                boolean shouldFill = ((i / blockSize) + (j / blockSize)) % 2 == 0;
                
                if (shouldFill) {
                    for (int di = 0; di < blockSize && i + di < rows; di++) {
                        for (int dj = 0; dj < blockSize && j + dj < cols; dj++) {
                            board[i + di][j + dj] = 1;
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Creates a spiral pattern from the center
     * @param board The board to modify
     * @param maxRadius Maximum radius of the spiral
     */
    public static void spiral(int[][] board, int maxRadius) {
        int rows = board.length;
        int cols = board[0].length;
        int centerRow = rows / 2;
        int centerCol = cols / 2;
        
        for (int radius = 0; radius < maxRadius; radius += 2) {
            for (int angle = 0; angle < 360; angle += 10) {
                double radians = Math.toRadians(angle);
                int x = (int) (centerCol + radius * Math.cos(radians));
                int y = (int) (centerRow + radius * Math.sin(radians));
                
                if (x >= 0 && x < cols && y >= 0 && y < rows) {
                    board[y][x] = 1;
                }
            }
        }
    }
    
    // ========== SIMULATIONBOARD METHODS (Preferred for new code) ==========
    
    /**
     * Creates a tower using the domain object.
     */
    public static void tower(SimulationBoard board, int width, int height) {
        int rows = board.getRows();
        int cols = board.getCols();
        int centerCol = cols / 2;
        
        int startCol = centerCol - width / 2;
        int endCol = centerCol + width / 2;
        
        for (int row = rows - 1; row >= rows - height && row >= 0; row--) {
            for (int col = startCol; col <= endCol; col++) {
                if (board.isValid(row, col)) {
                    board.setParticle(row, col, ParticleType.SAND);
                }
            }
        }
    }
    
    /**
     * Creates a wall using the domain object.
     */
    public static void wall(SimulationBoard board, int thickness) {
        int rows = board.getRows();
        int cols = board.getCols();
        int wallRow = rows / 2;
        
        for (int row = wallRow; row < wallRow + thickness && row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (board.isValid(row, col)) {
                    board.setParticle(row, col, ParticleType.SAND);
                }
            }
        }
    }
    
    /**
     * Creates a diagonal using the domain object.
     */
    public static void diagonal(SimulationBoard board, int width) {
        int rows = board.getRows();
        int cols = board.getCols();
        
        for (int i = 0; i < Math.min(rows, cols); i++) {
            for (int offset = -width/2; offset <= width/2; offset++) {
                int row = i;
                int col = i + offset;
                if (board.isValid(row, col)) {
                    board.setParticle(row, col, ParticleType.SAND);
                }
            }
        }
    }
    
    /**
     * Creates sprinkle using the domain object.
     */
    public static void sprinkle(SimulationBoard board, double density, long seed) {
        int rows = board.getRows();
        int cols = board.getCols();
        int numDots = (int) (rows * cols * density);
        
        java.util.Random random = new java.util.Random(seed);
        
        for (int i = 0; i < numDots; i++) {
            int row = random.nextInt(rows);
            int col = random.nextInt(cols);
            board.setParticle(row, col, ParticleType.SAND);
        }
    }
    
    /**
     * Creates checkerboard using the domain object.
     */
    public static void checkerboard(SimulationBoard board, int blockSize) {
        int rows = board.getRows();
        int cols = board.getCols();
        
        for (int i = 0; i < rows; i += blockSize) {
            for (int j = 0; j < cols; j += blockSize) {
                boolean shouldFill = ((i / blockSize) + (j / blockSize)) % 2 == 0;
                
                if (shouldFill) {
                    for (int di = 0; di < blockSize && i + di < rows; di++) {
                        for (int dj = 0; dj < blockSize && j + dj < cols; dj++) {
                            if (board.isValid(i + di, j + dj)) {
                                board.setParticle(i + di, j + dj, ParticleType.SAND);
                            }
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Creates spiral using the domain object.
     */
    public static void spiral(SimulationBoard board, int maxRadius) {
        int rows = board.getRows();
        int cols = board.getCols();
        int centerRow = rows / 2;
        int centerCol = cols / 2;
        
        for (int radius = 0; radius < maxRadius; radius += 2) {
            for (int angle = 0; angle < 360; angle += 10) {
                double radians = Math.toRadians(angle);
                int x = (int) (centerCol + radius * Math.cos(radians));
                int y = (int) (centerRow + radius * Math.sin(radians));
                
                if (board.isValid(y, x)) {
                    board.setParticle(y, x, ParticleType.SAND);
                }
            }
        }
    }
}
