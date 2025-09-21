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
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.util.Random;

/**
 * SimulationView handles both preview and running states of the simulation.
 * KISS principle - one class, one responsibility, shared everything.
 */
public class SimulationView {
    
    private final Stage stage;
    private final int[][] board;
    private final Rectangle[][] cells;
    
    // UI Components (shared between preview and running)
    private GridPane simulationGrid;
    private ComboBox<PrebuiltScenario> scenarioComboBox;
    private Button actionButton;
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
    private PrebuiltScenario selectedScenario = PrebuiltScenario.PYRAMID;
    
    public SimulationView(Stage stage, int[][] board, Rectangle[][] cells) {
        this.stage = stage;
        this.board = board;
        this.cells = cells;
        
        createUI();
        createSimulationComponents();
        setupEventHandlers();
        updatePreview();
    }
    
    private void createUI() {
        // Main container
        HBox mainContainer = new HBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        
        // Left side: Simulation grid
        VBox leftPanel = new VBox(10);
        leftPanel.setAlignment(Pos.CENTER);
        
        statusLabel = new Label("Preview");
        statusLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        simulationGrid = new GridPane();
        simulationGrid.setHgap(0);
        simulationGrid.setVgap(0);
        simulationGrid.setAlignment(Pos.CENTER);
        
        // Create cells once
        for (int i = 0; i < App.ROWS; i++) {
            for (int j = 0; j < App.COLUMNS; j++) {
                Rectangle cell = CellFactory.createCell();
                
                // Add mouse event handling for custom setup
                final int row = i;
                final int col = j;
                cell.setOnMouseClicked(e -> {
                    if (!isRunning) { // Only allow editing in preview mode
                        toggleCell(row, col);
                    }
                });
                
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
        
        Label customLabel = new Label("Or click cells to create custom setup");
        customLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
        
        actionButton = new Button("Start Simulation");
        actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        actionButton.setMinWidth(150);
        
        rightPanel.getChildren().addAll(scenarioLabel, scenarioComboBox, customLabel, actionButton);
        
        // Add panels to main container
        mainContainer.getChildren().addAll(leftPanel, rightPanel);
        
        // Create scene
        scene = new Scene(mainContainer, 800, 600);
    }
    
    private void createSimulationComponents() {
        dirty = new DirtyBuffer();
        controller = new Controller(board, dirty);
        view = new View(cells);
        policy = new Policy(board, new Random(42), 30);
        
        // Attach controller to cells
        for (int i = 0; i < App.ROWS; i++) {
            for (int j = 0; j < App.COLUMNS; j++) {
                controller.attachInputEventHandling(cells[i][j], i, j);
            }
        }
    }
    
    private void setupEventHandlers() {
        // Scenario selection
        scenarioComboBox.setOnAction(e -> {
            selectedScenario = scenarioComboBox.getValue();
            if (!isRunning) {
                updatePreview();
            }
        });
        
        // Action button (Start/Reset)
        actionButton.setOnAction(e -> {
            if (isRunning) {
                resetToPreview();
            } else {
                startSimulation();
            }
        });
    }
    
    private void toggleCell(int row, int col) {
        if (board[row][col] == 1) {
            board[row][col] = 0;
            cells[row][col].setFill(Color.BLUE);
        } else {
            board[row][col] = 1;
            cells[row][col].setFill(Color.ORANGE);
        }
    }
    
    private void updatePreview() {
        Scenarios.clear(board);
        selectedScenario.apply(board);
        view.render(board);
    }
    
    private void startSimulation() {
        isRunning = true;
        statusLabel.setText("Simulation");
        actionButton.setText("Reset to Preview");
        actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #f44336; -fx-text-fill: white;");
        
        // Start animation
        animationTimer = new SandAnimationTimer(board, view, policy, dirty);
        animationTimer.start();
    }
    
    private void resetToPreview() {
        isRunning = false;
        statusLabel.setText("Preview");
        actionButton.setText("Start Simulation");
        actionButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        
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
    
    public void stop() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
    }
}
