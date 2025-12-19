package com.pathfinding.pathfinding3d.core;

import javafx.scene.paint.Color;
import javafx.scene.shape.DrawMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StartGoalInitializer {

    private final Random rnd = new Random();

    public List<Node3D> placeStarts(Node3D[][][] grid, int count) {
        return place(grid, count, true);
    }

    public List<Node3D> placeGoals(Node3D[][][] grid, int count) {
        return place(grid, count, false);
    }

    private List<Node3D> place(Node3D[][][] grid, int count, boolean start) {

        List<Node3D> nodes = new ArrayList<>();
        int size = grid.length;

        while (nodes.size() < count) {
            Node3D node = grid[rnd.nextInt(size)][rnd.nextInt(size)][rnd.nextInt(size)];
            if (node.isObstacle() || node.isStart() || node.isGoal()) continue;
            if (start) {
                node.setStart(true);
                node.setColor(Color.RED);
                node.setDrawMode(DrawMode.FILL);
            } else {
                node.setGoal(true);
                node.setColor(Color.YELLOW);
                node.setDrawMode(DrawMode.FILL);
            }
            nodes.add(node);
        }
        return nodes;
    }
}
