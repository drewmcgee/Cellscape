package org.example.ui;

import org.example.domain.SimulationBoard;
import org.example.scenarios.PrebuiltScenario;
import org.example.simulation.SimulationManager;

import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/**
 * SimulationView is now a clean orchestrator that coordinates between
 * UI creation, simulation management, and event handling.
 * 
 * Single Responsibility: High-level coordination and application lifecycle
 * 
 * Before: 220+ lines of mixed responsibilities (God Class)
 * After: ~30 lines of clean coordination
 */
public class SimulationView {
    
    private final Stage stage;
    private final SimulationBoard board;
    private final Rectangle[][] cells;
    
    // Composed components (no more god class!)
    private final UIBuilder.UIComponents ui;
    private final SimulationManager.SimulationComponents simulation;
    private final SimulationEventHandler eventHandler;
    
    public SimulationView(Stage stage, SimulationBoard board, Rectangle[][] cells) {
        this.stage = stage;
        this.board = board;
        this.cells = cells;
        
        // Create components using dedicated classes
        this.ui = UIBuilder.createUI(cells, PrebuiltScenario.PYRAMID);
        this.simulation = SimulationManager.createSimulationComponents(board, cells);
        this.eventHandler = new SimulationEventHandler(simulation, ui, stage);
        
        // Setup and initialize
        eventHandler.setupEventHandlers();
        eventHandler.initializePreview();
        
        // Add recording UI to the scene
        UIBuilder.addRecordingUI(ui.scene, eventHandler.getRecordingUI().getContainer());
    }
    
    /**
     * Shows the simulation window.
     * This is the only UI-related method left in this class.
     */
    public void show() {
        stage.setTitle("FallingSand - Simulation");
        stage.setScene(ui.scene);
        stage.show();
    }
}