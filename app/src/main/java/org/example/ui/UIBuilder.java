package org.example.ui;

import javafx.scene.Node;
import org.example.App;
import org.example.domain.ParticleType;
import org.example.scenarios.PrebuiltScenario;
import org.example.rendering.CellFactory;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/**
 * UIBuilder is responsible for creating all visual components of the simulation UI.
 * This class handles layout, styling, and component creation but NOT event handling.
 * 
 * Single Responsibility: Visual component creation and layout
 */
public class UIBuilder {
    
    /**
     * Container for all UI components created by the builder.
     * This makes it easy to pass all components back to the main view.
     */
    public static class UIComponents {
        public final Scene scene;
        public final ComboBox<PrebuiltScenario> scenarioComboBox;
        public final ComboBox<ParticleType> particleTypeComboBox;
        public final Button actionButton;
        public final Button pauseButton;
        public final Button nextButton;
        public final Label statusLabel;
        
        public UIComponents(Scene scene, ComboBox<PrebuiltScenario> scenarioComboBox, 
                          ComboBox<ParticleType> particleTypeComboBox, Button actionButton,
                          Button pauseButton, Button nextButton, Label statusLabel) {
            this.scene = scene;
            this.scenarioComboBox = scenarioComboBox;
            this.particleTypeComboBox = particleTypeComboBox;
            this.actionButton = actionButton;
            this.pauseButton = pauseButton;
            this.nextButton = nextButton;
            this.statusLabel = statusLabel;
        }
    }
    
    /**
     * Creates all UI components and returns them in a container object.
     * 
     * @param cells The grid of Rectangle cells for the simulation display
     * @param selectedScenario The initially selected scenario
     * @return UIComponents container with all created components
     */
    public static UIComponents createUI(Rectangle[][] cells, PrebuiltScenario selectedScenario) {
        // Main container
        HBox mainContainer = new HBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        
        // Left side: Simulation grid
        VBox leftPanel = createSimulationPanel(cells);
        
        // Right side: Controls
        VBox rightPanel = createControlPanel(selectedScenario);
        
        // Add panels to main container
        mainContainer.getChildren().addAll(leftPanel, rightPanel);
        
        // Create scene with more width for recording UI
        Scene scene = new Scene(mainContainer, 1000, 600);
        
        // Extract components from the control panel for return
        Label statusLabel = (Label) leftPanel.getChildren().get(0);
        ComboBox<PrebuiltScenario> scenarioComboBox = findScenarioComboBox(rightPanel);
        ComboBox<ParticleType> particleTypeComboBox = findParticleTypeComboBox(rightPanel);
        Button actionButton = findActionButton(rightPanel);
        Button pauseButton = findPauseButton(rightPanel);
        Button nextButton = findNextButton(rightPanel);
        
        return new UIComponents(scene, scenarioComboBox, particleTypeComboBox, 
                              actionButton, pauseButton, nextButton, statusLabel);
    }
    
    /**
     * Adds a recording UI component to the main container.
     * This is called after the main UI is created to avoid breaking existing component finding.
     */
    public static void addRecordingUI(Scene scene, VBox recordingUIContainer) {
        // Find the main container (HBox) in the scene
        HBox mainContainer = (HBox) scene.getRoot();
        
        // Add the recording UI as the rightmost panel
        mainContainer.getChildren().add(recordingUIContainer);
    }
    
    /**
     * Enables playback mode visuals - changes title and adds red border around grid.
     */
    public static void enablePlaybackMode(Scene scene, String recordingName) {
        HBox mainContainer = (HBox) scene.getRoot();
        VBox leftPanel = (VBox) mainContainer.getChildren().get(0);
        
        // Update title label
        Label statusLabel = (Label) leftPanel.getChildren().get(0);
        statusLabel.setText("🎬 Recording Player");
        statusLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #d32f2f;");
        
        // Add red border around simulation grid
        GridPane simulationGrid = (GridPane) leftPanel.getChildren().get(1);
        simulationGrid.setStyle("-fx-border-color: #d32f2f; -fx-border-width: 3; -fx-border-radius: 5; " +
                              "-fx-background-color: #ffebee; -fx-padding: 5;");
        
        // Add recording name label if not already present
        if (leftPanel.getChildren().size() == 2) {
            Label recordingLabel = new Label("📼 " + recordingName);
            recordingLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #d32f2f; -fx-font-weight: bold;");
            leftPanel.getChildren().add(recordingLabel);
        } else {
            // Update existing recording label
            Label recordingLabel = (Label) leftPanel.getChildren().get(2);
            recordingLabel.setText("📼 " + recordingName);
        }

        // gray out simulation runtime buttons on control panel
        getControlPanel(mainContainer).setVisible(false);




    }

    private static Node getControlPanel(HBox mainContainer) {
        return mainContainer.getChildren().get(1);
    }

    /**
     * Disables playback mode visuals - restores normal preview/simulation appearance.
     */
    public static void disablePlaybackMode(Scene scene, String normalTitle) {
        HBox mainContainer = (HBox) scene.getRoot();
        VBox leftPanel = (VBox) mainContainer.getChildren().get(0);
        
        // Restore title label
        Label statusLabel = (Label) leftPanel.getChildren().get(0);
        statusLabel.setText(normalTitle);
        statusLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Remove red border from simulation grid
        GridPane simulationGrid = (GridPane) leftPanel.getChildren().get(1);
        simulationGrid.setStyle("");
        
        // Remove recording name label if present
        if (leftPanel.getChildren().size() > 2) {
            leftPanel.getChildren().remove(2);
        }

        getControlPanel(mainContainer).setVisible(true);

    }
    
    private static VBox createSimulationPanel(Rectangle[][] cells) {
        VBox leftPanel = new VBox(10);
        leftPanel.setAlignment(Pos.CENTER);
        
        Label statusLabel = new Label("Preview");
        statusLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        GridPane simulationGrid = new GridPane();
        simulationGrid.setHgap(0);
        simulationGrid.setVgap(0);
        simulationGrid.setAlignment(Pos.CENTER);
        
        // Create cells grid
        for (int i = 0; i < App.ROWS; i++) {
            for (int j = 0; j < App.COLUMNS; j++) {
                Rectangle cell = CellFactory.createCell();
                simulationGrid.add(cell, j, i);
                cells[i][j] = cell;
            }
        }
        
        leftPanel.getChildren().addAll(statusLabel, simulationGrid);
        return leftPanel;
    }
    
    private static VBox createControlPanel(PrebuiltScenario selectedScenario) {
        VBox rightPanel = new VBox(20);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setMinWidth(200);
        
        // Scenario selection
        Label scenarioLabel = new Label("Select Scenario:");
        scenarioLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        ComboBox<PrebuiltScenario> scenarioComboBox = new ComboBox<>();
        scenarioComboBox.getItems().addAll(PrebuiltScenario.values());
        scenarioComboBox.setValue(selectedScenario);
        scenarioComboBox.setMinWidth(150);
        
        // Particle type selection
        Label particleLabel = new Label("Drawing Tool:");
        particleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        ComboBox<ParticleType> particleTypeComboBox = new ComboBox<>();
        particleTypeComboBox.getItems().addAll(ParticleType.values());
        particleTypeComboBox.setValue(ParticleType.SAND);
        particleTypeComboBox.setMinWidth(150);
        
        // Instructions
        Label customLabel = new Label("Or click cells to create custom setup");
        customLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
        
        // Action buttons
        Button actionButton = createActionButton();
        Button pauseButton = createPauseButton();
        Button nextButton = createNextButton();
        
        rightPanel.getChildren().addAll(
            scenarioLabel, scenarioComboBox, 
            particleLabel, particleTypeComboBox, 
            customLabel, actionButton, pauseButton, nextButton
        );
        
        return rightPanel;
    }
    
    private static Button createActionButton() {
        Button actionButton = new Button("Start Simulation");
        actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        actionButton.setMinWidth(150);
        return actionButton;
    }
    
    private static Button createPauseButton() {
        Button pauseButton = new Button("Pause");
        pauseButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: rgba(215,92,16,0.97); -fx-text-fill: white;");
        pauseButton.setMinWidth(150);
        pauseButton.setVisible(false);
        return pauseButton;
    }
    
    private static Button createNextButton() {
        Button nextButton = new Button("Next Frame");
        nextButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: rgba(16,185,215,0.97); -fx-text-fill: white;");
        nextButton.setMinWidth(150);
        nextButton.setVisible(true);
        return nextButton;
    }
    
    // Helper methods to find components in the panel (for extraction)
    @SuppressWarnings("unchecked")
    private static ComboBox<PrebuiltScenario> findScenarioComboBox(VBox panel) {
        return (ComboBox<PrebuiltScenario>) panel.getChildren().get(1);
    }
    
    @SuppressWarnings("unchecked")
    private static ComboBox<ParticleType> findParticleTypeComboBox(VBox panel) {
        return (ComboBox<ParticleType>) panel.getChildren().get(3);
    }
    
    private static Button findActionButton(VBox panel) {
        return (Button) panel.getChildren().get(5);
    }
    
    private static Button findPauseButton(VBox panel) {
        return (Button) panel.getChildren().get(6);
    }
    
    private static Button findNextButton(VBox panel) {
        return (Button) panel.getChildren().get(7);
    }
}
