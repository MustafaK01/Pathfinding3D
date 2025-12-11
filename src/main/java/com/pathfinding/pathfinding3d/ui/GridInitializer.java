package com.pathfinding.pathfinding3d.ui;

import com.pathfinding.pathfinding3d.core.Node3D;
import javafx.scene.paint.Color;
import javafx.scene.shape.DrawMode;

import java.util.Random;

public class GridInitializer {

    private final Node3D[][][] grid;
    private final int gridSize;
    private final Random rnd = new Random();

    public GridInitializer(Node3D[][][] grid, int gridSize) {
        this.grid = grid;
        this.gridSize = gridSize;
    }

    public void setStartAndEndNodes() {
        // red start
        int x1 = rnd.nextInt(gridSize);
        int y1 = rnd.nextInt(gridSize);
        int z1 = rnd.nextInt(gridSize);

        Node3D redNode = grid[x1][y1][z1];
        redNode.setDrawMode(DrawMode.FILL);
        redNode.setColor(Color.RED);

        // yellow goal
        int x2 = rnd.nextInt(gridSize);
        int y2 = rnd.nextInt(gridSize);
        int z2 = rnd.nextInt(gridSize);

        if(x1 == x2 && y1 == y2 && z1 == z2) x2 = (x2 + 1) % gridSize;

        Node3D yellowNode = grid[x2][y2][z2];
        yellowNode.setDrawMode(DrawMode.FILL);
        yellowNode.setColor(Color.YELLOW);
    }
}