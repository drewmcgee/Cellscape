package org.example.ui;

import org.example.domain.ParticleType;
import org.example.scenarios.PrebuiltScenario;
import org.example.simulation.SimulationManager;
import org.example.simulation.SandAnimationTimer;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

/**
 * SimulationEventHandler is responsible for handling all UI events and coordinating
 * between the UI components and the simulation engine.
 * 
 * Single Responsibility: UI event handling and state coordination
 */
public class SimulationEventHandler {
    
    private final SimulationManager.SimulationComponents simulation;
    private final UIBuilder.UIComponents ui;
    
    // Animation and state
    private SandAnimationTimer animationTimer;
    private boolean isRunning = false;
    private boolean isStarted = false;
    private PrebuiltScenario selectedScenario = PrebuiltScenario.PYRAMID;
    
    public SimulationEventHandler(SimulationManager.SimulationComponents simulation, 
                                UIBuilder.UIComponents ui) {
        this.simulation = simulation;
        this.ui = ui;
    }
    
    /**
     * Sets up all event handlers for the UI components.
     * This method wires up all the button clicks and combo box changes.
     */
    public void setupEventHandlers() {
        setupScenarioSelection();
        setupParticleTypeSelection();
        setupActionButton();
        setupPauseButton();
        setupNextFrameButton();
    }
    
    private void setupScenarioSelection() {
        ui.scenarioComboBox.setOnAction(e -> {
            selectedScenario = ui.scenarioComboBox.getValue();
            if (!isRunning) {
                SimulationManager.updatePreview(simulation, selectedScenario);
            }
        });
    }
    
    private void setupParticleTypeSelection() {
        ui.particleTypeComboBox.setOnAction(e -> {
            ParticleType selectedType = ui.particleTypeComboBox.getValue();
            SimulationManager.setDrawingTool(simulation, selectedType);
        });
    }
    
    private void setupActionButton() {
        ui.actionButton.setOnAction(e -> {
            if (isStarted) {
                resetToPreview();
            } else {
                startSimulation();
            }
        });
    }
    
    private void setupPauseButton() {
        ui.pauseButton.setOnAction(e -> {
            if (isRunning) {
                pauseSimulation();
            } else {
                ui.pauseButton.setText("Pause");
                startSimulation();
            }
        });
    }
    
    private void setupNextFrameButton() {
        ui.nextButton.setOnAction(e -> {
            if (isRunning) {
                pauseSimulation();
            }
            SimulationManager.performStep(simulation);
        });
    }
    
    /**
     * Starts the simulation animation.
     */
    private void startSimulation() {
        isRunning = true;
        isStarted = true;
        
        // Update UI state
        ui.statusLabel.setText("Simulation");
        ui.actionButton.setText("Reset to Preview");
        ui.actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #f44336; -fx-text-fill: white;");
        ui.pauseButton.setText("Pause");
        ui.pauseButton.setVisible(true);
        
        // Start animation
        animationTimer = SimulationManager.createAnimationTimer(simulation);
        animationTimer.start();
    }
    
    /**
     * Pauses the simulation animation.
     */
    private void pauseSimulation() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
        isRunning = false;
        ui.pauseButton.setText("Resume");
    }
    
    /**
     * Resets the simulation back to preview mode.
     */
    private void resetToPreview() {
        isRunning = false;
        isStarted = false;
        
        // Update UI state
        ui.statusLabel.setText("Preview");
        ui.actionButton.setText("Start Simulation");
        ui.actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        ui.pauseButton.setVisible(false);
        
        // Stop animation
        if (animationTimer != null) {
            animationTimer.stop();
        }
        
        // Reset to selected scenario
        SimulationManager.updatePreview(simulation, selectedScenario);
    }
    
    /**
     * Initializes the preview display.
     * Should be called after setting up event handlers.
     */
    public void initializePreview() {
        SimulationManager.updatePreview(simulation, selectedScenario);
    }
    
    // Getters for current state (if needed)
    public boolean isRunning() { return isRunning; }
    public boolean isStarted() { return isStarted; }
    public PrebuiltScenario getSelectedScenario() { return selectedScenario; }
}
