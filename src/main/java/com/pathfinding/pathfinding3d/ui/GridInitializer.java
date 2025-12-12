package com.pathfinding.pathfinding3d.ui;

import com.pathfinding.pathfinding3d.core.Node3D;
import javafx.scene.paint.Color;
import javafx.scene.shape.DrawMode;

import java.util.Arrays;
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

    public Node3D[][][] createAndInitializeGrid() {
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

                    grid[x][y][z] = node;
                }
            }
        }
        setStartAndEndNodes(grid);
//        createRandomObstacles(grid);
        return grid;
    }

    private void setStartAndEndNodes(Node3D[][][] grid) {
        // red start
        int x1 = 0;//rnd.nextInt(gridSize);
        int y1 = 1;//rnd.nextInt(gridSize);
        int z1 = 2;//rnd.nextInt(gridSize);

        Node3D startNode = grid[x1][y1][z1];
        startNode.setDrawMode(DrawMode.FILL);
        startNode.setColor(Color.RED);
        startNode.setStart(true);
        startNode.setChecked(true);
        // yellow goal
        int x2 = grid.length-1;//rnd.nextInt(gridSize);
        int y2 = grid.length-2;//rnd.nextInt(gridSize);
        int z2 = grid.length-3;//rnd.nextInt(gridSize);

        if(x1 == x2 && y1 == y2 && z1 == z2) x2 = (x2 + 1) % gridSize;

        Node3D goalNode = grid[x2][y2][z2];
        goalNode.setDrawMode(DrawMode.FILL);
        goalNode.setColor(Color.YELLOW);
        goalNode.setGoal(true);
        goalNode.setChecked(true);
        startAndGoal[0] = startNode;
        startAndGoal[1] = goalNode;
    }

    public Node3D[] createRandomObstacles(Node3D[][][] grid){
        int len = (int) (Math.pow(grid.length,3)/2);
        Node3D[] node3DArr = new Node3D[len];
        for (int i = 0; i < len; i++) {
            int x1 = rnd.nextInt(gridSize);
            int y1 = rnd.nextInt(gridSize);
            int z1 = rnd.nextInt(gridSize);
            while ((x1 == startAndGoal[0].x && y1 == startAndGoal[0].y && z1 == startAndGoal[0].z)
                    || (x1 == startAndGoal[1].x && y1 == startAndGoal[1].y && z1 == startAndGoal[1].z)) {
                x1 = rnd.nextInt(gridSize);
                y1 = rnd.nextInt(gridSize);
                z1 = rnd.nextInt(gridSize);
            }
            Node3D obstacleNode = grid[x1][y1][z1];
            obstacleNode.setDrawMode(DrawMode.FILL);
            obstacleNode.setColor(Color.BLACK);
            obstacleNode.setOpen(false);//!(open && checked)
            node3DArr[i] = obstacleNode;
        }
        System.out.println(Arrays.toString(node3DArr));
        return node3DArr;

    }

    public Node3D[] getStartAndGoal() {
        return startAndGoal;
    }

    public int getGridSize() {
        return gridSize;
    }
}