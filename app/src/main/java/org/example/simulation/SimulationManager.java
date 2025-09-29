package org.example.simulation;

import org.example.App;
import org.example.domain.SimulationBoard;
import org.example.domain.ParticleType;
import org.example.input.Controller;
import org.example.rendering.View;
import org.example.recording.RecordingManager;
import org.example.recording.SimulationStepListener;
import org.example.scenarios.Scenarios;
import org.example.scenarios.PrebuiltScenario;

import javafx.scene.shape.Rectangle;
import java.util.Random;

/**
 * SimulationManager is responsible for creating, managing, and coordinating 
 * all simulation-related components (physics, rendering, input handling).
 * 
 * This is one of the most important classes - it's the heart of the simulation engine.
 * 
 * Single Responsibility: Simulation component lifecycle and coordination
 */
public class SimulationManager {
    
    /**
     * Container for all simulation components.
     * This encapsulates the core simulation engine components.
     */
    public static class SimulationComponents {
        public final DirtyBuffer dirty;
        public final View view;
        public final Controller controller;
        public final Policy policy;
        public final SimulationBoard board;
        
        public SimulationComponents(DirtyBuffer dirty, View view, Controller controller, 
                                  Policy policy, SimulationBoard board) {
            this.dirty = dirty;
            this.view = view;
            this.controller = controller;
            this.policy = policy;
            this.board = board;
        }
    }
    
    /**
     * Creates and initializes all simulation components.
     * This is the factory method for the entire simulation engine.
     * 
     * @param board The simulation board
     * @param cells The UI cells for rendering
     * @return Fully configured simulation components
     */
    public static SimulationComponents createSimulationComponents(SimulationBoard board, Rectangle[][] cells) {
        // Create core components
        DirtyBuffer dirty = new DirtyBuffer();
        View view = new View(cells);
        Controller controller = new Controller(board, dirty, view);
        Policy policy = new Policy(board, new Random(42), 30);
        
        // Configure controller with default particle type
        controller.setSelectedParticleType(ParticleType.SAND);
        
        // Attach input event handling to all cells
        attachInputHandling(controller, cells);
        
        return new SimulationComponents(dirty, view, controller, policy, board);
    }
    
    /**
     * Attaches input event handling to all simulation cells.
     * This connects the UI grid to the controller for mouse interaction.
     */
    private static void attachInputHandling(Controller controller, Rectangle[][] cells) {
        for (int i = 0; i < App.ROWS; i++) {
            for (int j = 0; j < App.COLUMNS; j++) {
                controller.attachInputEventHandling(cells[i][j], i, j);
            }
        }
    }
    
    /**
     * Creates an animation timer for running the simulation.
     * 
     * @param components The simulation components
     * @return Configured animation timer
     */
    public static SandAnimationTimer createAnimationTimer(SimulationComponents components) {
        return new SandAnimationTimer(
            components.board, 
            components.view, 
            components.policy, 
            components.dirty
        );
    }
    
    /**
     * Performs a single simulation step (for manual stepping).
     * 
     * @param components The simulation components
     */
    public static void performStep(SimulationComponents components) {
        components.dirty.forEachAndClear((r, c) -> {
            components.view.renderCell(components.board, r, c);
        });
        components.policy.step(components.dirty);
    }
    
    /**
     * Performs a single simulation step with recording notification.
     * 
     * @param components The simulation components
     * @param recordingManager The recording manager to notify (optional)
     */
    public static void performStep(SimulationComponents components, RecordingManager recordingManager) {
        // Perform the standard step
        performStep(components);
        
        // Notify recording system if present
        if (recordingManager != null) {
            recordingManager.notifySimulationStep(components.board, SimulationStepListener.StepType.MANUAL_STEP);
        }
    }
    
    /**
     * Updates the preview display with a scenario.
     * 
     * @param components The simulation components
     * @param scenario The scenario to display
     */
    public static void updatePreview(SimulationComponents components, PrebuiltScenario scenario) {
        Scenarios.clear(components.board);
        scenario.apply(components.board);
        components.view.render(components.board);
    }
    
    /**
     * Updates the drawing tool (particle type) for the controller.
     * 
     * @param components The simulation components
     * @param particleType The new particle type to draw with
     */
    public static void setDrawingTool(SimulationComponents components, ParticleType particleType) {
        components.controller.setSelectedParticleType(particleType);
    }
}
