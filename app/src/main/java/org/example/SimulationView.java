package org.example;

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
import javafx.stage.Stage;

import java.util.Random;

/**
 * SimulationView handles both preview and running states of the simulation.
 * KISS principle - one class, one responsibility, shared everything.
 */
public class SimulationView {
    
    private final Stage stage;
    private final SimulationBoard board;
    private final Rectangle[][] cells;

    private ComboBox<PrebuiltScenario> scenarioComboBox;
    private ComboBox<ParticleType> particleTypeComboBox;
    private Button actionButton;
    private Button pauseButton;
    private Button nextButton;
    private Label statusLabel;
    private Scene scene;
    
    // Simulation Components (shared)
    private SandAnimationTimer animationTimer;
    private DirtyBuffer dirty;
    private Controller controller;
    private View view;
    private Policy policy;
    
    // State
    private boolean isRunning = false;
    private boolean isStarted = false;
    private PrebuiltScenario selectedScenario = PrebuiltScenario.PYRAMID;
    
    public SimulationView(Stage stage, SimulationBoard board, Rectangle[][] cells) {
        this.stage = stage;
        this.board = board;
        this.cells = cells;
        
        createUIVisualComponents();
        createSimulationComponents();
        setupUserMenuHandlers();
        updatePreview();
    }
    
    private void createUIVisualComponents() {
        // Main container
        HBox mainContainer = new HBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        
        // Left side: Simulation grid
        VBox leftPanel = new VBox(10);
        leftPanel.setAlignment(Pos.CENTER);
        
        statusLabel = new Label("Preview");
        statusLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // UI Components (shared between preview and running)
        GridPane simulationGrid = new GridPane();
        simulationGrid.setHgap(0);
        simulationGrid.setVgap(0);
        simulationGrid.setAlignment(Pos.CENTER);
        
        // Create cells once
        for (int i = 0; i < App.ROWS; i++) {
            for (int j = 0; j < App.COLUMNS; j++) {
                Rectangle cell = CellFactory.createCell();
                simulationGrid.add(cell, j, i);
                cells[i][j] = cell;
            }
        }
        
        leftPanel.getChildren().addAll(statusLabel, simulationGrid);
        
        // Right side: Controls
        VBox rightPanel = new VBox(20);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setMinWidth(200);
        
        Label scenarioLabel = new Label("Select Scenario:");
        scenarioLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        scenarioComboBox = new ComboBox<>();
        scenarioComboBox.getItems().addAll(PrebuiltScenario.values());
        scenarioComboBox.setValue(selectedScenario);
        scenarioComboBox.setMinWidth(150);
        
        Label particleLabel = new Label("Drawing Tool:");
        particleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        particleTypeComboBox = new ComboBox<>();
        particleTypeComboBox.getItems().addAll(ParticleType.values());
        particleTypeComboBox.setValue(ParticleType.SAND);
        particleTypeComboBox.setMinWidth(150);
        
        Label customLabel = new Label("Or click cells to create custom setup");
        customLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
        
        actionButton = new Button("Start Simulation");
        actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        actionButton.setMinWidth(150);

        pauseButton = new Button("Pause");
        pauseButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: rgba(215,92,16,0.97); -fx-text-fill: white;");
        pauseButton.setMinWidth(150);
        pauseButton.setVisible(false);


        nextButton = new Button("Next Frame");
        nextButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: rgba(16,185,215,0.97); -fx-text-fill: white;");
        nextButton.setMinWidth(150);
        nextButton.setVisible(true);
        
        rightPanel.getChildren().addAll(scenarioLabel, scenarioComboBox, particleLabel, particleTypeComboBox, customLabel, actionButton, pauseButton, nextButton);
        
        // Add panels to main container
        mainContainer.getChildren().addAll(leftPanel, rightPanel);
        
        // Create scene
        scene = new Scene(mainContainer, 800, 600);
    }
    
    private void createSimulationComponents() {
        dirty = new DirtyBuffer();
        view = new View(cells);
        controller = new Controller(board, dirty, view);
        controller.setSelectedParticleType(ParticleType.SAND); // Set default
        policy = new Policy(board, new Random(42), 30);
        
        // Attach controller to cells
        for (int i = 0; i < App.ROWS; i++) {
            for (int j = 0; j < App.COLUMNS; j++) {
                controller.attachInputEventHandling(cells[i][j], i, j);
            }
        }
    }
    
    private void setupUserMenuHandlers() {
        // Scenario selection
        scenarioComboBox.setOnAction(e -> {
            selectedScenario = scenarioComboBox.getValue();
            if (!isRunning) {
                updatePreview();
            }
        });
        
        // Particle type selection
        particleTypeComboBox.setOnAction(e -> {
            ParticleType selectedType = particleTypeComboBox.getValue();
            controller.setSelectedParticleType(selectedType);
        });
        
        // Action button (Start/Reset)
        actionButton.setOnAction(e -> {
            if (isStarted) {
                resetToPreview();
            } else {
                startSimulation();
            }
        });

        // Pause Button
        pauseButton.setOnAction(e -> {
            if (isRunning) {pauseSimulation();}
            else {pauseButton.setText("Pause"); startSimulation();}
        });

        // Next Step Button
        nextButton.setOnAction(e -> {
            if (isRunning) {
                pauseSimulation();
            }
            // TO-DO replace with the stepAndRender method from Simulation class
            dirty.forEachAndClear((r,c) -> {view.renderCell(board, r, c);});
            policy.step(dirty);
        });


    }

    private void pauseSimulation() {
        animationTimer.stop();
        isRunning = false;
        pauseButton.setText("Resume");


    }

    private void updatePreview() {
        Scenarios.clear(board);
        selectedScenario.apply(board);  // Now uses SimulationBoard version
        view.render(board);
    }
    
    private void startSimulation() {
        isRunning = true;
        isStarted = true;
        statusLabel.setText("Simulation");
        actionButton.setText("Reset to Preview");
        actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #f44336; -fx-text-fill: white;");

        pauseButton.setText("Pause");
        pauseButton.setVisible(true);
        
        // Start animation
        animationTimer = new SandAnimationTimer(board, view, policy, dirty);
        animationTimer.start();
    }
    
    private void resetToPreview() {
        isRunning = false;
        isStarted = false;
        statusLabel.setText("Preview");
        actionButton.setText("Start Simulation");
        actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #4CAF50; -fx-text-fill: white;");

        pauseButton.setVisible(false);
        
        // Stop animation
        if (animationTimer != null) {
            animationTimer.stop();
        }
        
        // Reset to selected scenario
        updatePreview();
    }
    
    public void show() {
        stage.setTitle("FallingSand - Simulation");
        stage.setScene(scene);
        stage.show();
    }
}
