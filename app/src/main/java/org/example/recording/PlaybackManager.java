package org.example.recording;

import org.example.domain.SimulationBoard;
import org.example.rendering.View;

import javafx.animation.AnimationTimer;

/**
 * Manages playback of recorded simulations.
 * Provides full playback control with speed adjustment and seeking.
 */
public class PlaybackManager {
    
    private Recording currentRecording;
    private int currentFrameIndex = 0;
    private boolean isPlaying = false;
    private boolean isPaused = false;
    private PlaybackTimer playbackTimer;
    private View view;
    
    // Playback settings
    private double playbackSpeed = 1.0; // 1.0 = normal speed
    private boolean loopEnabled = false;
    
    /**
     * Creates a new PlaybackManager.
     */
    public PlaybackManager(View view) {
        this.view = view;
    }
    
    // ========== RECORDING MANAGEMENT ==========
    
    /**
     * Loads a recording for playback.
     */
    public boolean loadRecording(Recording recording) {
        if (recording == null || recording.getFrameCount() == 0) {
            return false;
        }
        
        stop(); // Stop any current playback
        
        this.currentRecording = recording;
        this.currentFrameIndex = 0;
        
        // Render the first frame
        renderCurrentFrame();
        
        return true;
    }
    
    /**
     * Unloads the current recording.
     */
    public void unloadRecording() {
        stop();
        this.currentRecording = null;
        this.currentFrameIndex = 0;
    }
    
    // ========== PLAYBACK CONTROL ==========
    
    /**
     * Starts or resumes playback.
     */
    public void play() {
        if (currentRecording == null) {
            return;
        }
        
        if (isPaused) {
            resume();
            return;
        }
        
        if (currentFrameIndex >= currentRecording.getFrameCount()) {
            if (loopEnabled) {
                currentFrameIndex = 0;
            } else {
                return; // End of recording
            }
        }
        
        isPlaying = true;
        isPaused = false;
        
        playbackTimer = new PlaybackTimer();
        playbackTimer.start();
    }
    
    /**
     * Pauses playback.
     */
    public void pause() {
        if (playbackTimer != null) {
            playbackTimer.stop();
        }
        isPlaying = false;
        isPaused = true;
    }
    
    /**
     * Resumes playback from current position.
     */
    public void resume() {
        if (!isPaused || currentRecording == null) {
            return;
        }
        
        isPlaying = true;
        isPaused = false;
        
        playbackTimer = new PlaybackTimer();
        playbackTimer.start();
    }
    
    /**
     * Stops playback and resets to beginning.
     */
    public void stop() {
        if (playbackTimer != null) {
            playbackTimer.stop();
        }
        isPlaying = false;
        isPaused = false;
        currentFrameIndex = 0;
        renderCurrentFrame();
    }
    
    // ========== FRAME NAVIGATION ==========
    
    /**
     * Steps to the next frame.
     */
    public void nextFrame() {
        if (currentRecording == null) {
            return;
        }
        
        if (currentFrameIndex < currentRecording.getFrameCount() - 1) {
            currentFrameIndex++;
        } else if (loopEnabled) {
            currentFrameIndex = 0;
        }
        renderCurrentFrame();
    }
    
    /**
     * Steps to the previous frame.
     */
    public void previousFrame() {
        if (currentRecording == null) {
            return;
        }
        
        if (currentFrameIndex > 0) {
            currentFrameIndex--;
        } else if (loopEnabled) {
            currentFrameIndex = currentRecording.getFrameCount() - 1;
        }
        renderCurrentFrame();
    }
    
    /**
     * Seeks to a specific frame.
     */
    public void seekToFrame(int frameIndex) {
        if (currentRecording == null) {
            return;
        }
        
        if (frameIndex >= 0 && frameIndex < currentRecording.getFrameCount()) {
            currentFrameIndex = frameIndex;
            renderCurrentFrame();
        }
    }
    
    /**
     * Seeks to a specific time position.
     */
    public void seekToTime(long timeMs) {
        if (currentRecording == null) {
            return;
        }
        
        int frameIndex = (int) (timeMs / currentRecording.getFrameIntervalMs());
        seekToFrame(frameIndex);
    }
    
    /**
     * Seeks to a specific progress percentage (0.0 to 1.0).
     */
    public void seekToProgress(double progress) {
        if (currentRecording == null) {
            return;
        }
        
        progress = Math.max(0.0, Math.min(1.0, progress));
        int frameIndex = (int) (progress * (currentRecording.getFrameCount() - 1));
        seekToFrame(frameIndex);
    }
    
    // ========== SETTINGS ==========
    
    /**
     * Sets the playback speed.
     */
    public void setPlaybackSpeed(double speed) {
        this.playbackSpeed = Math.max(0.1, Math.min(10.0, speed));
    }
    
    /**
     * Sets whether playback should loop.
     */
    public void setLoopEnabled(boolean enabled) {
        this.loopEnabled = enabled;
    }
    
    // ========== STATE QUERIES ==========
    
    public boolean hasRecording() { return currentRecording != null; }
    public boolean isPlaying() { return isPlaying; }
    public boolean isPaused() { return isPaused; }
    public Recording getCurrentRecording() { return currentRecording; }
    public int getCurrentFrameIndex() { return currentFrameIndex; }
    public int getTotalFrames() { return currentRecording != null ? currentRecording.getFrameCount() : 0; }
    public double getPlaybackSpeed() { return playbackSpeed; }
    public boolean isLoopEnabled() { return loopEnabled; }
    
    public double getPlaybackProgress() {
        if (currentRecording == null || currentRecording.getFrameCount() <= 1) {
            return 0.0;
        }
        return (double) currentFrameIndex / (currentRecording.getFrameCount() - 1);
    }
    
    public long getCurrentTimeMs() {
        if (currentRecording == null) {
            return 0;
        }
        return currentFrameIndex * currentRecording.getFrameIntervalMs();
    }
    
    public long getTotalDurationMs() {
        return currentRecording != null ? currentRecording.getDurationMs() : 0;
    }
    
    // ========== PRIVATE METHODS ==========
    
    private void renderCurrentFrame() {
        if (currentRecording != null && view != null && 
            currentFrameIndex < currentRecording.getFrameCount()) {
            SimulationBoard board = currentRecording.getBoardAtFrame(currentFrameIndex);
            if (board != null) {
                view.render(board);
            }
        }
    }
    
    /**
     * Animation timer for smooth playback.
     */
    private class PlaybackTimer extends AnimationTimer {
        private long lastUpdate = 0;
        
        @Override
        public void handle(long now) {
            if (lastUpdate == 0) {
                lastUpdate = now;
                return;
            }
            
            // Calculate frame interval based on recording speed and playback speed
            long frameIntervalNs = (long) (currentRecording.getFrameIntervalMs() * 1_000_000 / playbackSpeed);
            
            if (now - lastUpdate >= frameIntervalNs) {
                lastUpdate = now;
                
                if (currentFrameIndex < currentRecording.getFrameCount() - 1) {
                    nextFrame();
                } else {
                    // End of recording
                    if (loopEnabled) {
                        currentFrameIndex = 0;
                        renderCurrentFrame();
                    } else {
                        stop();
                    }
                }
            }
        }
    }
}
