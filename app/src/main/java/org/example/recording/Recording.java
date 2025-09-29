package org.example.recording;

import org.example.domain.SimulationBoard;
import org.example.scenarios.PrebuiltScenario;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable recording of a complete simulation session.
 * Contains all frames, metadata, and provides playback capabilities.
 */
public class Recording implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String name;
    private final LocalDateTime createdAt;
    private final PrebuiltScenario initialScenario;
    private final int boardRows;
    private final int boardCols;
    private final List<SimulationFrame> frames;
    private final long frameIntervalMs;
    
    /**
     * Creates a new recording with the specified metadata.
     */
    public Recording(String name, PrebuiltScenario initialScenario, 
                    int boardRows, int boardCols, long frameIntervalMs) {
        this.name = name;
        this.createdAt = LocalDateTime.now();
        this.initialScenario = initialScenario;
        this.boardRows = boardRows;
        this.boardCols = boardCols;
        this.frameIntervalMs = frameIntervalMs;
        this.frames = new ArrayList<>();
    }
    
    /**
     * Adds a frame to this recording.
     * Package-private - only RecordingSession should call this.
     */
    void addFrame(SimulationFrame frame) {
        frames.add(frame);
    }
    
    /**
     * Gets an immutable view of all frames.
     */
    public List<SimulationFrame> getFrames() {
        return Collections.unmodifiableList(frames);
    }
    
    /**
     * Gets the frame at the specified index.
     */
    public SimulationFrame getFrame(int index) {
        if (index < 0 || index >= frames.size()) {
            return null;
        }
        return frames.get(index);
    }
    
    /**
     * Creates a SimulationBoard from the frame at the specified index.
     */
    public SimulationBoard getBoardAtFrame(int frameIndex) {
        SimulationFrame frame = getFrame(frameIndex);
        return frame != null ? frame.reconstructBoard() : null;
    }
    
    // Metadata getters
    public String getName() { return name; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public PrebuiltScenario getInitialScenario() { return initialScenario; }
    public int getBoardRows() { return boardRows; }
    public int getBoardCols() { return boardCols; }
    public long getFrameIntervalMs() { return frameIntervalMs; }
    
    // Computed properties
    public int getFrameCount() { return frames.size(); }
    public long getDurationMs() { return frames.size() * frameIntervalMs; }
    public double getDurationSeconds() { return getDurationMs() / 1000.0; }
    
    /**
     * Gets a display-friendly summary of this recording.
     */
    public String getSummary() {
        return String.format("%s - %d frames, %.1fs (%s)", 
                           name, getFrameCount(), getDurationSeconds(),
                           createdAt.toLocalTime().toString().substring(0, 8));
    }
    
    @Override
    public String toString() {
        return String.format("Recording{name='%s', frames=%d, duration=%.1fs}", 
                           name, getFrameCount(), getDurationSeconds());
    }
}
