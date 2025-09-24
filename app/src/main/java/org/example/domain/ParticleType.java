package org.example.domain;

/**
 * Enum representing different types of particles that can be drawn.
 * Each type has an ID that corresponds to the board values and a display name.
 */
public enum ParticleType {
    EMPTY(0, "Empty"),
    SAND(1, "Sand"),
    WATER(2, "Water");
    
    private final int id;
    private final String displayName;
    
    ParticleType(int id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }
    
    public int getId() {
        return id;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
    
    /**
     * Get ParticleType from its ID
     */
    public static ParticleType fromId(int id) {
        for (ParticleType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return EMPTY;
    }
}
