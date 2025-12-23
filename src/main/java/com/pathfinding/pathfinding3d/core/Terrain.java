package com.pathfinding.pathfinding3d.core;

import com.pathfinding.pathfinding3d.enums.TerrainType;
import javafx.scene.paint.Color;
import javafx.scene.shape.DrawMode;

public class Terrain {

    private final TerrainType type;
    private final double baseCost;
    private final Color color;
    private final DrawMode drawMode;

    public Terrain(TerrainType type, double baseCost, Color color, DrawMode drawMode) {
        this.type = type;
        this.baseCost = baseCost;
        this.color = color;
        this.drawMode = drawMode;
    }

    public TerrainType getType() {
        return type;
    }

    public double getBaseCost() {
        return baseCost;
    }

    public Color getColor() {
        return color;
    }

    public DrawMode getDrawMode() {
        return drawMode;
    }

}
