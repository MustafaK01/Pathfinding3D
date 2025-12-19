package com.pathfinding.pathfinding3d.enums;

public enum Mode {

    STATIC("Static: Standard A*"),
    CHASING("Dynamic: Chasing Target"),
    MULTI_START("Experiment: Multi-Start"),
    MUDDY("Terrain: Muddy (Weighted)"),
    MULTI_GOAL("Experiment: Multi Goal-Start");

    private final String label;

    Mode(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

}
