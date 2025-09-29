package org.example.recording;

import org.example.scenarios.PrebuiltScenario;
import org.example.simulation.SimulationManager;
import org.example.ui.SimulationEventHandler;
import org.example.ui.UIBuilder;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.Optional;

/**
 * Robust, self-contained UI component for recording functionality.
 * Designed to be added to existing UI without breaking component indexing.
 */
public class RecordingUI {
    
    private final RecordingManager recordingManager;
    private final PlaybackManager playbackManager;
    private final SimulationManager.SimulationComponents simulation;
    private final Stage parentStage;
    private final SimulationEventHandler simHandler;

    // Callback to stop running simulation
    private Runnable stopSimulationCallback;
    private Runnable resetToPreviewCallback;
    
    // UI Components
    private final VBox container;
    private final Button recordButton;
    private final Button stopRecordingButton;
    private final Button loadRecordingButton;
    private final Button playPauseButton;
    private final Button restartPlaybackButton;
    private final Button exitPlaybackButton;
    private final Label statusLabel;
    private final ProgressBar playbackProgress;
    
    // State
    private PrebuiltScenario currentScenario = PrebuiltScenario.PYRAMID;
    
    /**
     * Creates a new recording UI component.
     */
    public RecordingUI(SimulationManager.SimulationComponents simulation, Stage parentStage, SimulationEventHandler simHandler) {
        this.simulation = simulation;
        this.parentStage = parentStage;
        this.simHandler = simHandler;

        this.recordingManager = new RecordingManager();
        this.playbackManager = new PlaybackManager(simulation.view);
        
        // Create UI components
        this.recordButton = createRecordButton();
        this.stopRecordingButton = createStopRecordingButton();
        this.loadRecordingButton = createLoadRecordingButton();
        this.playPauseButton = createPlayPauseButton();
        this.restartPlaybackButton = createRestartPlaybackButton();
        this.exitPlaybackButton = createExitPlaybackButton();
        this.statusLabel = createStatusLabel();
        this.playbackProgress = createProgressBar();
        
        // Create container
        this.container = createContainer();
        
        // Setup event handlers
        setupEventHandlers();
        
        // Initialize state
        updateUI();
    }
    
    /**
     * Gets the UI container to be added to the parent layout.
     */
    public VBox getContainer() {
        return container;
    }
    
    /**
     * Gets the recording manager for integration with simulation components.
     */
    public RecordingManager getRecordingManager() {
        return recordingManager;
    }
    
    /**
     * Sets the current scenario (for recording metadata).
     */
    public void setCurrentScenario(PrebuiltScenario scenario) {
        this.currentScenario = scenario;
    }
    
    /**
     * Sets a callback to stop any running simulation.
     * This is called before loading recordings to prevent conflicts.
     */
    public void setStopSimulationCallback(Runnable callback) {
        this.stopSimulationCallback = callback;
    }

    public void setResetToPreviewCallback(Runnable callback) {
        this.resetToPreviewCallback = callback;
    }
    
    /**
     * Manually exit playback mode and return to normal simulation view.
     */
    public void exitPlaybackMode() {
        if (playbackManager.hasRecording()) {
            playbackManager.unloadRecording();
            Scene scene = parentStage.getScene();
            if (scene != null) {
                UIBuilder.disablePlaybackMode(scene, "Preview");
            }
            if (resetToPreviewCallback != null) {resetToPreviewCallback.run();}
            updateUI();
            showStatus("Returned to normal simulation mode");
        }
    }

    // ========== UI CREATION ==========
    
    private VBox createContainer() {
        VBox container = new VBox(10);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(10));
        container.setStyle("-fx-border-color: #ccc; -fx-border-width: 1; -fx-border-radius: 5;");
        
        // Recording section
        Label recordingTitle = new Label("Recording");
        recordingTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        HBox recordingButtons = new HBox(5);
        recordingButtons.setAlignment(Pos.CENTER);
        recordingButtons.getChildren().addAll(recordButton, stopRecordingButton);
        
        // Playback section
        Label playbackTitle = new Label("Playback");
        playbackTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        HBox playbackButtons = new HBox(5);
        playbackButtons.setAlignment(Pos.CENTER);
        playbackButtons.getChildren().addAll(loadRecordingButton, playPauseButton, restartPlaybackButton);
        
        // Exit playback button (separate row for clarity)
        VBox exitContainer = new VBox(5);
        exitContainer.setAlignment(Pos.CENTER);
        exitContainer.getChildren().add(exitPlaybackButton);
        
        // Add all components
        container.getChildren().addAll(
            recordingTitle, recordingButtons, statusLabel,
            new Separator(),
            playbackTitle, playbackButtons, playbackProgress, exitContainer
        );
        
        return container;
    }
    
    private Button createRecordButton() {
        Button button = new Button("Record");
        button.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 12px;");
        button.setMinWidth(80);
        return button;
    }
    
    private Button createStopRecordingButton() {
        Button button = new Button("Stop");
        button.setStyle("-fx-background-color: #666; -fx-text-fill: white; -fx-font-size: 12px;");
        button.setMinWidth(80);
        button.setVisible(false);
        return button;
    }
    
    private Button createLoadRecordingButton() {
        Button button = new Button("Load");
        button.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 12px;");
        button.setMinWidth(60);
        return button;
    }
    
    private Button createPlayPauseButton() {
        Button button = new Button("Play");
        button.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 12px;");
        button.setMinWidth(60);
        button.setDisable(true);
        return button;
    }
    
    private Button createRestartPlaybackButton() {
        Button button = new Button("Restart");
        button.setStyle("-fx-background-color: #666; -fx-text-fill: white; -fx-font-size: 12px;");
        button.setMinWidth(60);
        button.setDisable(true);
        return button;
    }
    
    private Button createExitPlaybackButton() {
        Button button = new Button("Exit Playback Mode");
        button.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-font-size: 10px;");
        button.setMinWidth(120);
        button.setVisible(false);
        return button;
    }
    
    private Label createStatusLabel() {
        Label label = new Label("Ready");
        label.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
        return label;
    }
    
    private ProgressBar createProgressBar() {
        ProgressBar bar = new ProgressBar(0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setVisible(false);
        return bar;
    }
    
    // ========== EVENT HANDLERS ==========
    
    private void setupEventHandlers() {
        recordButton.setOnAction(e -> startRecording());
        stopRecordingButton.setOnAction(e -> stopRecording());
        loadRecordingButton.setOnAction(e -> loadRecording());
        playPauseButton.setOnAction(e -> togglePlayback());
        restartPlaybackButton.setOnAction(e -> restartPlayback());
        exitPlaybackButton.setOnAction(e -> exitPlaybackMode());
        
        // Progress bar click-to-seek
        playbackProgress.setOnMouseClicked(e -> {
            if (playbackManager.hasRecording()) {
                double progress = e.getX() / playbackProgress.getWidth();
                playbackManager.seekToProgress(progress);
                updatePlaybackProgress();
            }
        });
    }
    
    private void startRecording() {
        TextInputDialog dialog = new TextInputDialog("Simulation_" + System.currentTimeMillis());
        dialog.setTitle("Start Recording");
        dialog.setHeaderText("Enter recording name:");
        dialog.setContentText("Name:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String name = result.get().trim();
            
            if (recordingManager.startRecording(name, currentScenario, simulation.board)) {
                updateUI();
                showStatus("Recording started: " + name);
            } else {
                showAlert("Recording Error", "Failed to start recording. Already recording?");
            }
        }
    }
    
    private void stopRecording() {
        Recording recording = recordingManager.stopRecording();
        if (recording != null) {
            String filename = recordingManager.saveRecording(recording);
            if (filename != null) {
                updateUI();
                showStatus(String.format("Saved: %s (%d frames, %.1fs)", 
                         filename, recording.getFrameCount(), recording.getDurationSeconds()));
            } else {
                showAlert("Save Error", "Failed to save recording to file.");
            }
        }
    }
    
    private void loadRecording() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Recording");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Recording Files", "*.rec")
        );
        
        // Set initial directory
        File recordingsDir = new File("recordings");
        if (recordingsDir.exists()) {
            fileChooser.setInitialDirectory(recordingsDir);
        }
        
        File selectedFile = fileChooser.showOpenDialog(parentStage);
        if (selectedFile != null) {
            System.out.println("DEBUG: Selected file: " + selectedFile.getAbsolutePath());
            System.out.println("DEBUG: File name: " + selectedFile.getName());
            Recording recording = recordingManager.loadRecording(selectedFile.getName());
            if (recording != null) {
                // Stop any running simulation before loading recording
                if (stopSimulationCallback != null) {
                    stopSimulationCallback.run();
                }
                
                boolean loadSuccess = playbackManager.loadRecording(recording);
                System.out.println("DEBUG: Recording loaded: " + recording.getName() + ", frames: " + recording.getFrameCount() + ", load success: " + loadSuccess);
                System.out.println("DEBUG: PlaybackManager hasRecording: " + playbackManager.hasRecording());
                
                // Enable playback mode visuals
                Scene scene = parentStage.getScene();
                if (scene != null) {
                    UIBuilder.enablePlaybackMode(scene, recording.getName());
                } else {
                    System.out.println("DEBUG: Scene is null, cannot enable playback mode visuals yet");
                }
                
                updateUI();
                showStatus("Loaded: " + recording.getSummary());
            } else {
                showAlert("Load Error", "Failed to load recording from file.");
            }
        }
    }
    
    private void togglePlayback() {
        if (!playbackManager.hasRecording()) {
            return;
        }
        
        if (playbackManager.isPlaying()) {
            playbackManager.pause();
        } else {
            playbackManager.play();
        }
        updateUI();
        updatePlaybackProgress();
    }
    
    private void restartPlayback() {
        playbackManager.stop();
        flipPlayPauseButtonOnPlayingStatus();
        updatePlaybackProgress();
    }
    
    // ========== UI UPDATES ==========
    
    private void updateUI() {
        // Recording state
        boolean isRecording = recordingManager.isRecording();
        recordButton.setVisible(!isRecording);
        stopRecordingButton.setVisible(isRecording);
        
        // Playback state
        boolean hasRecording = playbackManager.hasRecording();
        System.out.println("DEBUG: updateUI() - hasRecording: " + hasRecording);
        playPauseButton.setDisable(!hasRecording);
        restartPlaybackButton.setDisable(!hasRecording);
        playbackProgress.setVisible(hasRecording);
        exitPlaybackButton.setVisible(hasRecording);
        
        if (hasRecording) {
            flipPlayPauseButtonOnPlayingStatus();
        }
        
        // Status
        if (isRecording) {
            int frameCount = recordingManager.getCurrentSession().getCurrentFrameCount();
            long duration = recordingManager.getCurrentSession().getCurrentDurationMs();
            showStatus(String.format("Recording... %d frames (%.1fs)", frameCount, duration / 1000.0));
        } else if (hasRecording && playbackManager.isPlaying()) {
            showStatus("Playing: " + playbackManager.getCurrentRecording().getName());
        } else if (hasRecording) {
            showStatus("Loaded: " + playbackManager.getCurrentRecording().getName());
        } else {
            showStatus("Ready");
        }
    }

    private void flipPlayPauseButtonOnPlayingStatus() {
        playPauseButton.setText(playbackManager.isPlaying() ? "Pause" : "Play");
    }

    private void updatePlaybackProgress() {
        if (playbackManager.hasRecording()) {
            playbackProgress.setProgress(playbackManager.getPlaybackProgress());
        }
    }
    
    private void showStatus(String message) {
        statusLabel.setText(message);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
