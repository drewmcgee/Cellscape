package org.example.recording;

import org.example.domain.SimulationBoard;
import org.example.scenarios.PrebuiltScenario;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * High-level manager for recording operations.
 * Handles recording sessions, file I/O, and step listener management.
 * Thread-safe and designed for extensibility.
 */
public class RecordingManager {
    
    private static final String DEFAULT_RECORDINGS_DIR = "recordings";
    private static final String RECORDING_EXTENSION = ".rec";
    private static final long DEFAULT_FRAME_INTERVAL_MS = 100;
    
    private final String recordingsDirectory;
    private final List<SimulationStepListener> stepListeners;
    private RecordingSession currentSession;
    
    /**
     * Creates a new RecordingManager with default settings.
     */
    public RecordingManager() {
        this(DEFAULT_RECORDINGS_DIR);
    }
    
    /**
     * Creates a new RecordingManager with custom recordings directory.
     */
    public RecordingManager(String recordingsDirectory) {
        this.recordingsDirectory = recordingsDirectory;
        this.stepListeners = new CopyOnWriteArrayList<>();
        ensureRecordingsDirectoryExists();
    }
    
    // ========== RECORDING SESSION MANAGEMENT ==========
    
    /**
     * Starts a new recording session.
     * 
     * @param name The name for the recording
     * @param initialScenario The scenario that was active when recording started
     * @param initialBoard The current simulation board state
     * @return true if recording started successfully, false if already recording
     */
    public boolean startRecording(String name, PrebuiltScenario initialScenario, 
                                 SimulationBoard initialBoard) {
        return startRecording(name, initialScenario, initialBoard, DEFAULT_FRAME_INTERVAL_MS);
    }
    
    /**
     * Starts a new recording session with custom frame interval.
     */
    public boolean startRecording(String name, PrebuiltScenario initialScenario, 
                                 SimulationBoard initialBoard, long frameIntervalMs) {
        if (isRecording()) {
            return false; // Already recording
        }
        
        currentSession = new RecordingSession(name, initialScenario, initialBoard, frameIntervalMs);
        addStepListener(currentSession);
        
        return true;
    }
    
    /**
     * Stops the current recording session and returns the completed recording.
     */
    public Recording stopRecording() {
        if (currentSession == null) {
            return null;
        }
        
        removeStepListener(currentSession);
        Recording completedRecording = currentSession.stop();
        currentSession = null;
        
        return completedRecording;
    }
    
    /**
     * Checks if a recording session is currently active.
     */
    public boolean isRecording() {
        return currentSession != null && currentSession.isActive();
    }
    
    /**
     * Gets the current recording session (if any).
     */
    public RecordingSession getCurrentSession() {
        return currentSession;
    }
    
    // ========== STEP LISTENER MANAGEMENT ==========
    
    /**
     * Adds a simulation step listener.
     */
    public void addStepListener(SimulationStepListener listener) {
        stepListeners.add(listener);
    }
    
    /**
     * Removes a simulation step listener.
     */
    public void removeStepListener(SimulationStepListener listener) {
        stepListeners.remove(listener);
    }
    
    /**
     * Notifies all listeners of a simulation step.
     * This should be called by the simulation components after each step.
     */
    public void notifySimulationStep(SimulationBoard board, SimulationStepListener.StepType stepType) {
        for (SimulationStepListener listener : stepListeners) {
            listener.onSimulationStep(board, stepType);
        }
    }
    
    // ========== FILE I/O OPERATIONS ==========
    
    /**
     * Saves a recording to a file with auto-generated filename.
     */
    public String saveRecording(Recording recording) {
        String filename = generateFilename(recording);
        return saveRecording(recording, filename) ? filename : null;
    }
    
    /**
     * Saves a recording to a file with specified filename.
     */
    public boolean saveRecording(Recording recording, String filename) {
        try {
            Path filePath = getRecordingPath(filename);
            
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(filePath)))) {
                oos.writeObject(recording);
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Failed to save recording '" + filename + "': " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Loads a recording from a file.
     */
    public Recording loadRecording(String filename) {
        try {
            Path filePath = getRecordingPath(filename);
            
            if (!Files.exists(filePath)) {
                System.err.println("Recording file not found: " + filename);
                return null;
            }
            
            try (ObjectInputStream ois = new ObjectInputStream(
                    new BufferedInputStream(Files.newInputStream(filePath)))) {
                return (Recording) ois.readObject();
            }
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Failed to load recording '" + filename + "': " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Lists all available recording files.
     */
    public List<String> listRecordings() {
        List<String> recordings = new ArrayList<>();
        
        try {
            Path dir = Paths.get(recordingsDirectory);
            if (!Files.exists(dir)) {
                return recordings;
            }
            
            Files.list(dir)
                .filter(path -> path.toString().endsWith(RECORDING_EXTENSION))
                .map(path -> {
                    String filename = path.getFileName().toString();
                    return filename.substring(0, filename.length() - RECORDING_EXTENSION.length());
                })
                .sorted()
                .forEach(recordings::add);
                
        } catch (IOException e) {
            System.err.println("Failed to list recordings: " + e.getMessage());
        }
        
        return recordings;
    }
    
    /**
     * Deletes a recording file.
     */
    public boolean deleteRecording(String filename) {
        try {
            Path filePath = getRecordingPath(filename);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Failed to delete recording '" + filename + "': " + e.getMessage());
            return false;
        }
    }
    
    // ========== PRIVATE HELPER METHODS ==========
    
    private void ensureRecordingsDirectoryExists() {
        try {
            Path dir = Paths.get(recordingsDirectory);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (IOException e) {
            System.err.println("Failed to create recordings directory: " + e.getMessage());
        }
    }
    
    private Path getRecordingPath(String filename) {
        if (!filename.endsWith(RECORDING_EXTENSION)) {
            filename += RECORDING_EXTENSION;
        }
        return Paths.get(recordingsDirectory, filename);
    }
    
    private String generateFilename(Recording recording) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        String timestamp = recording.getCreatedAt().format(formatter);
        String safeName = recording.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
        return String.format("%s_%s", safeName, timestamp);
    }
}
