package org.example.recording;

import org.example.domain.SimulationBoard;

/**
 * Observer interface for simulation step events.
 * Allows decoupled components to listen for simulation state changes.
 */
public interface SimulationStepListener {
    
    /**
     * Called after each simulation step is completed.
     * 
     * @param board The current state of the simulation board
     * @param stepType The type of step that was performed
     */
    void onSimulationStep(SimulationBoard board, StepType stepType);
    
    /**
     * Types of simulation steps that can occur.
     */
    enum StepType {
        ANIMATION_STEP,    // Step from animation timer
        MANUAL_STEP        // Step from "Next Frame" button
    }
}
