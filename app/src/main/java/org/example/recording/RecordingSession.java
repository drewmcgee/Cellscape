package org.example.recording;

import org.example.domain.SimulationBoard;
import org.example.scenarios.PrebuiltScenario;

/**
 * Manages an active recording session.
 * Handles frame capture and recording lifecycle.
 */
public class RecordingSession implements SimulationStepListener {
    
    private final Recording recording;
    private final long startTime;
    private boolean isActive;
    
    /**
     * Creates a new recording session.
     */
    public RecordingSession(String name, PrebuiltScenario initialScenario, 
                           SimulationBoard initialBoard, long frameIntervalMs) {
        this.recording = new Recording(name, initialScenario, 
                                     initialBoard.getRows(), initialBoard.getCols(), 
                                     frameIntervalMs);
        this.startTime = System.currentTimeMillis();
        this.isActive = true;
        
        // Capture initial frame
        captureFrame(initialBoard);
    }
    
    @Override
    public void onSimulationStep(SimulationBoard board, StepType stepType) {
        if (isActive) {
            captureFrame(board);
        }
    }
    
    /**
     * Stops this recording session and returns the completed recording.
     */
    public Recording stop() {
        isActive = false;
        return recording;
    }
    
    /**
     * Checks if this recording session is still active.
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     * Gets the current frame count.
     */
    public int getCurrentFrameCount() {
        return recording.getFrameCount();
    }
    
    /**
     * Gets the current duration in milliseconds.
     */
    public long getCurrentDurationMs() {
        return System.currentTimeMillis() - startTime;
    }
    
    private void captureFrame(SimulationBoard board) {
        long relativeTime = System.currentTimeMillis() - startTime;
        SimulationFrame frame = new SimulationFrame(board, relativeTime);
        recording.addFrame(frame);
    }
}
