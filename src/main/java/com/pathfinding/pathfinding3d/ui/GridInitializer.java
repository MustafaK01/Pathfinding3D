package com.pathfinding.pathfinding3d.ui;

import com.pathfinding.pathfinding3d.core.Node3D;
import javafx.scene.paint.Color;
import javafx.scene.shape.DrawMode;

import java.util.Random;

public class GridInitializer {

    private final int gridSize;
    private final double cubeSize;
    private final double spacing;
    private final Random rnd = new Random();
    private Node3D[] startAndGoal = new Node3D[2];


    public GridInitializer(int gridSize, double cubeSize, double spacing) {
        this.gridSize = gridSize;
        this.cubeSize = cubeSize;
        this.spacing = spacing;
    }

    public Node3D[][][] createGrid() {
        Node3D[][][] grid = new Node3D[gridSize][gridSize][gridSize];
        double totalEffectiveSize = gridSize * (cubeSize + spacing);
        double offset = totalEffectiveSize / 2.0 - (cubeSize / 2.0);

        for (int x = 0; x < gridSize; x++) {
            for (int y = 0; y < gridSize; y++) {
                for (int z = 0; z < gridSize; z++) {
                    Node3D node = new Node3D(x, y, z, cubeSize);

                    node.setTranslateX(x * (cubeSize + spacing) - offset);
                    node.setTranslateY(y * (cubeSize + spacing) - offset);
                    node.setTranslateZ(z * (cubeSize + spacing) - offset);

                    node.setColor(Color.rgb(180, 220, 255));
                    node.setObstacle(false);
                    node.setStart(false);
                    node.setGoal(false);

                    grid[x][y][z] = node;
                }
            }
        }

        createRandomObstacles(grid);
        return grid;
    }

    private void createRandomObstacles(Node3D[][][] grid) {
        int obstacleCount = (gridSize * gridSize * gridSize) / 2;

        for (int i = 0; i < obstacleCount; i++) {
            int x = rnd.nextInt(gridSize);
            int y = rnd.nextInt(gridSize);
            int z = rnd.nextInt(gridSize);

            Node3D node = grid[x][y][z];

            if (node.isObstacle()) continue;

            node.setDrawMode(DrawMode.FILL);
            node.setColor(Color.BLACK);
            node.setObstacle(true);
        }
    }

    public int getGridSize() {
        return gridSize;
    }
}